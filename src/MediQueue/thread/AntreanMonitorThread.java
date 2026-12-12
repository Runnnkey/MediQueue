package MediQueue.thread;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import MediQueue.dao.PasienDAO;
import MediQueue.model.Pasien;

/**
 * Thread latar belakang yang memantau antrean secara berkala.
 *
 * Tugasnya:
 * 1. Setiap 5 detik mengambil data antrean terbaru dari database.
 * 2. Menghitung mundur sisa waktu pasien yang berstatus "PULANG SEBENTAR".
 * 3. Memberi peringatan satu kali saat sisa waktu tinggal <= 10 menit.
 * 4. Menandai pasien menjadi "TERLEWAT" jika batas toleransinya habis.
 * 5. Meminta UI (lewat callback) untuk memperbarui tabel.
 *
 * Catatan desain:
 * - Sisa waktu disimpan dalam satuan DETIK di memori agar tidak ada pembulatan
 *   yang membuat hitung mundur meleset (bug lama: turun 1 menit tiap 5 detik).
 * - Database tetap menyimpan menit (kolom sisa_menit) memakai pembulatan ke atas,
 *   jadi angka di tabel baru turun setelah benar-benar lewat satu menit.
 * - UI tidak boleh diubah langsung dari thread ini; callback onPeringatan dan
 *   onRefreshUI sudah membungkus perubahannya dengan SwingUtilities.invokeLater.
 */
public class AntreanMonitorThread extends Thread {

    /** Interval pemeriksaan berkala (milidetik). */
    private static final int INTERVAL_MS = 5000;

    /** Peringatan muncul saat sisa waktu <= 10 menit. */
    private static final int AMBANG_PERINGATAN_MENIT = 10;

    /** Jeda tambahan agar tidak spam error saat database bermasalah. */
    private static final int JEDA_SETELAH_ERROR_MS = 15000;

    /** volatile supaya perubahan flag langsung terlihat oleh thread. */
    private volatile boolean aktif = true;

    private final PasienDAO pasienDAO;
    private final Consumer<String> onPeringatan;
    private final Runnable onRefreshUI;

    /** Sisa waktu tiap pasien dalam detik; kunci = id antrean. */
    private final Map<String, Integer> sisaDetikPerPasien = new HashMap<>();

    /** Pasien yang sudah pernah diberi peringatan (agar tidak berulang tiap 5 detik). */
    private final Set<String> sudahDiperingatkan = new HashSet<>();

    /** Untuk menghitung waktu berjalan tanpa kehilangan pecahan detik. */
    private long waktuCekTerakhir = System.nanoTime();
    private long sisaNanos = 0;

    public AntreanMonitorThread(PasienDAO pasienDAO,
                                Consumer<String> onPeringatan,
                                Runnable onRefreshUI) {
        super("AntreanMonitorThread");
        this.pasienDAO = pasienDAO;
        this.onPeringatan = onPeringatan;
        this.onRefreshUI = onRefreshUI;
        // Thread daemon: tidak menahan aplikasi tetap hidup saat ditutup.
        setDaemon(true);
    }

    @Override
    public void run() {
        while (aktif) {
            if (!tidur(INTERVAL_MS)) {
                break; // dihentikan saat sedang tidur
            }
            try {
                periksaAntrean();
            } catch (Exception e) {
                // Jangan biarkan thread mati diam-diam karena satu error.
                onPeringatan.accept("Gagal sinkronisasi data antrean: " + e.getMessage());
                if (!tidur(JEDA_SETELAH_ERROR_MS)) {
                    break;
                }
            }
        }
    }

    /** Satu siklus pemeriksaan antrean. */
    private void periksaAntrean() throws SQLException {
        List<Pasien> daftar = pasienDAO.getAllPasien();
        int detikBerlalu = hitungDetikBerlalu();
        boolean adaPerubahan = false;
        Set<String> idSedangIzin = new HashSet<>();

        for (Pasien p : daftar) {
            String id = p.getIdAntrean();

            if (!"PULANG SEBENTAR".equals(p.getStatus())) {
                sisaDetikPerPasien.remove(id);
                sudahDiperingatkan.remove(id);
                continue;
            }

            idSedangIzin.add(id);

            // Pertama kali terlihat: mulai dari sisa menit yang tersimpan di database.
            if (!sisaDetikPerPasien.containsKey(id)) {
                sisaDetikPerPasien.put(id, p.getSisaWaktuDetik());
                continue;
            }

            // Simpan nilai lama (dari database) sebelum model diubah.
            int sisaMenitLama = p.getSisaWaktuDetik() / 60;

            int sisaDetik = Math.max(0, sisaDetikPerPasien.get(id) - detikBerlalu);
            sisaDetikPerPasien.put(id, sisaDetik);
            p.setSisaWaktuDetik(sisaDetik);

            if (sisaDetik <= 0) {
                // Waktu toleransi habis -> otomatis TERLEWAT.
                pasienDAO.updateEstimasi(id, p.getEstimasiJamPanggil(), 0);
                pasienDAO.updateStatusPasien(id, "TERLEWAT", p.getPenaltiNomor(), p.getWaktuIzinMulai());
                sisaDetikPerPasien.remove(id);
                sudahDiperingatkan.remove(id);
                onPeringatan.accept(p.getNama() + " (" + p.getNomorAntrean()
                        + ") melewati batas toleransi dan otomatis ditandai TERLEWAT.");
                adaPerubahan = true;
                continue;
            }

            // Tampilkan dalam menit, dibulatkan ke atas supaya baru turun tiap 60 detik.
            int sisaMenitBaru = (int) Math.ceil(sisaDetik / 60.0);
            if (sisaMenitBaru != sisaMenitLama) {
                pasienDAO.updateEstimasi(id, p.getEstimasiJamPanggil(), sisaMenitBaru);
                adaPerubahan = true;
            }

            if (sisaDetik <= AMBANG_PERINGATAN_MENIT * 60 && sudahDiperingatkan.add(id)) {
                onPeringatan.accept(p.buatPesanPeringatan(sisaMenitBaru, p.getDokterJamSelesai()));
            }
        }

        // Bersihkan data pasien yang sudah dihapus dari database.
        sisaDetikPerPasien.keySet().retainAll(idSedangIzin);
        sudahDiperingatkan.retainAll(idSedangIzin);

        if (adaPerubahan) {
            onRefreshUI.run();
        }
    }

    /**
     * Menghitung detik yang benar-benar berlalu sejak siklus sebelumnya,
     * menyimpan sisa pecahan nanodetik agar hitung mundur tidak melambat.
     */
    private int hitungDetikBerlalu() {
        long sekarang = System.nanoTime();
        long selisih = sekarang - waktuCekTerakhir + sisaNanos;
        waktuCekTerakhir = sekarang;
        long detik = selisih / 1_000_000_000L;
        sisaNanos = selisih % 1_000_000_000L;
        return (int) Math.max(0, detik);
    }

    /** Tidur selama ms. Mengembalikan false bila thread dihentikan. */
    private boolean tidur(int ms) {
        try {
            Thread.sleep(ms);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /** Menghentikan thread dengan aman (dipanggil saat aplikasi ditutup). */
    public void hentikanThread() {
        this.aktif = false;
        this.interrupt();
    }
}

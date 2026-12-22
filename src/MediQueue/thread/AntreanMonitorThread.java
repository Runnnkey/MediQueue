package MediQueue.thread;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import MediQueue.dao.PasienDAO;
import MediQueue.model.Pasien;

/**
 * Thread latar belakang yang memantau antrean secara berkala.
 *
 * Tugasnya:
 * 1. Setiap 2 detik mengambil data antrean terbaru dari database.
 * 2. Menghitung sisa toleransi pasien "PULANG SEBENTAR" dari
 *    waktu_izin_mulai + batas_toleransi_menit (bukan dari sisa_menit estimasi).
 * 3. Memberi peringatan satu kali saat sisa waktu tinggal <= 1 menit.
 * 4. Menandai pasien menjadi "TERLEWAT" dan sisa_menit = 0 jika toleransi habis.
 * 5. Meminta UI (lewat callback) untuk memperbarui tabel.
 *
 * Catatan: perhitungan berbasis waktu absolut (waktu_izin_mulai), jadi aman
 * walau aplikasi ditutup/dibuka ulang dan tidak butuh state di memori.
 */
public class AntreanMonitorThread extends Thread {

    /** Interval pemeriksaan berkala (milidetik). */
    private static final int INTERVAL_MS = 2000;

    /** Peringatan muncul saat sisa waktu <= 1 menit. */
    private static final int AMBANG_PERINGATAN_MENIT = 1;

    /** Jeda tambahan agar tidak spam error saat database bermasalah. */
    private static final int JEDA_SETELAH_ERROR_MS = 15000;

    /** volatile supaya perubahan flag langsung terlihat oleh thread. */
    private volatile boolean aktif = true;

    private final PasienDAO pasienDAO;
    private final Consumer<String> onPeringatan;
    private final Runnable onRefreshUI;

    /** Pasien yang sudah pernah diberi peringatan (agar tidak berulang tiap 2 detik). */
    private final Set<String> sudahDiperingatkan = new HashSet<>();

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
        boolean adaPerubahan = false;
        Set<String> idSedangIzin = new HashSet<>();
        LocalTime sekarang = LocalTime.now();

        for (Pasien p : daftar) {
            String id = p.getIdAntrean();

            if (!"PULANG SEBENTAR".equals(p.getStatus())) {
                sudahDiperingatkan.remove(id);
                continue;
            }

            idSedangIzin.add(id);

            int sisaDetik = hitungSisaIzinDetik(p, sekarang);
            int sisaMenitBaru = (int) Math.ceil(Math.max(0, sisaDetik) / 60.0);
            int sisaMenitLama = p.getSisaWaktuDetik() / 60;

            if (sisaDetik <= 0) {
                // Toleransi habis -> otomatis TERLEWAT, sisa waktu 0.
                // Pasien tetap bisa dikembalikan lewat tombol "Sudah Kembali" dengan penalti.
                pasienDAO.updateStatusPasien(id, "TERLEWAT", p.isKenaPenalti(), p.getWaktuIzinMulai(), 0);
                onPeringatan.accept(p.getNama() + " (" + p.getNomorAntrean()
                        + ") melewati batas toleransi dan otomatis ditandai TERLEWAT.");
                sudahDiperingatkan.remove(id);
                adaPerubahan = true;
                continue;
            }

            if (sisaMenitBaru != sisaMenitLama) {
                pasienDAO.updateEstimasi(id, p.getEstimasiJamPanggil(), sisaMenitBaru);
                adaPerubahan = true;
            }

            if (sisaMenitBaru <= AMBANG_PERINGATAN_MENIT && sudahDiperingatkan.add(id)) {
                onPeringatan.accept(p.buatPesanPeringatan(sisaMenitBaru, p.getDokterJamSelesai()));
            }
        }

        sudahDiperingatkan.retainAll(idSedangIzin);

        if (adaPerubahan) {
            onRefreshUI.run();
        }
    }

    /** Sisa detik toleransi pasien PULANG SEBENTAR berdasarkan waktu izin. */
    private int hitungSisaIzinDetik(Pasien p, LocalTime sekarang) {
        String mulaiStr = p.getWaktuIzinMulai();
        if (mulaiStr == null) {
            return p.getBatasToleransiMenit() * 60;
        }
        try {
            LocalTime mulai = LocalTime.parse(mulaiStr);
            long berlalu = Duration.between(mulai, sekarang).getSeconds();
            if (berlalu < 0) {
                // Melewati tengah malam: anggap belum berjalan.
                berlalu = 0;
            }
            return (int) (p.getBatasToleransiMenit() * 60L - berlalu);
        } catch (Exception e) {
            return p.getBatasToleransiMenit() * 60;
        }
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

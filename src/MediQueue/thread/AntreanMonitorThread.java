package MediQueue.thread;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

import MediQueue.dao.PasienDAO;
import MediQueue.model.Pasien;

public class AntreanMonitorThread extends Thread {
    private volatile boolean aktif = true;
    private final PasienDAO pasienDAO;
    private final Consumer<String> onPeringatan;
    private final Runnable onRefreshUI;

    public AntreanMonitorThread(PasienDAO pasienDAO, Consumer<String> onPeringatan, Runnable onRefreshUI) {
        this.pasienDAO = pasienDAO;
        this.onPeringatan = onPeringatan;
        this.onRefreshUI = onRefreshUI;
    }

    @Override
    public void run() {
        while (aktif) {
            try {
                Thread.sleep(5000); // Interval cek berkala
                List<Pasien> daftar = pasienDAO.getAllPasien();

                for (Pasien p : daftar) {
                    if ("PULANG SEBENTAR".equals(p.getStatus())) {
                        int sisaDetikBaru = Math.max(0, p.getSisaWaktuDetik() - 5);
                        int sisaMenitBaru = sisaDetikBaru / 60;
                        p.setSisaWaktuDetik(sisaDetikBaru);

                        pasienDAO.updateEstimasi(p.getIdAntrean(), p.getEstimasiJamPanggil(), sisaMenitBaru);

                        if (sisaMenitBaru <= 10) {
                            String pesan = p.buatPesanPeringatan(sisaMenitBaru, p.getDokterJamSelesai());
                            onPeringatan.accept(pesan);
                        }
                    }
                }
                onRefreshUI.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (SQLException e) {
                onPeringatan.accept("Gagal sinkronisasi data antrean: " + e.getMessage());
            }
        }
    }

    public void hentikanThread() {
        this.aktif = false;
        this.interrupt();
    }
}
package MediQueue.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import MediQueue.model.Pasien;

public class PerhitunganAntrean {

    // Hitung ulang estimasi jam panggil pasien p berdasarkan pasien lain di depannya
    public static void hitungEstimasi(Pasien p, List<Pasien> semua) {
        int jumlahDiDepan = 0;
        for (Pasien q : semua) {
            boolean aktif = q.getStatus().equals("MENUNGGU")
                    || q.getStatus().equals("DIPANGGIL")
                    || q.getStatus().equals("PULANG SEBENTAR");
            boolean sebelum = q.getWaktuDaftar().compareTo(p.getWaktuDaftar()) <= 0;
            boolean sama = q.getDokterNama().equals(p.getDokterNama());
            if (aktif && sebelum && sama && !q.getIdAntrean().equals(p.getIdAntrean())) {
                jumlahDiDepan = jumlahDiDepan + 1;
            }
        }
        int menit = p.hitungEstimasiMenit(jumlahDiDepan);
        LocalTime jam = LocalTime.now().plusMinutes(menit);
        p.setSisaWaktuDetik(menit * 60);
        p.setEstimasiJamPanggil(jam.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
}

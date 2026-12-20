package MediQueue.model;

import java.time.LocalTime;

public class Dokter {
    private String nama;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;

    public Dokter(String nama, LocalTime jamMulai, LocalTime jamSelesai) {
        this.nama = nama;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public String getNama() { return nama; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }

    // true jika dokter sedang praktik pada waktu tersebut
    public boolean tersediaPada(LocalTime waktu) {
        return !waktu.isBefore(jamMulai) && waktu.isBefore(jamSelesai);
    }

    // teks yang tampil di dropdown, contoh: dr. Budi, Sp.PD (08:00 - 12:00)
    @Override
    public String toString() {
        return nama + " (" + jamMulai + " - " + jamSelesai + ")";
    }
}

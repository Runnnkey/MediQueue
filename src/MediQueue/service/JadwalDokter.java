package MediQueue.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import MediQueue.model.Dokter;

public class JadwalDokter {

    // Jadwal praktik semua dokter. Ubah / tambah dokter di sini.
    private static final List<Dokter> SEMUA_DOKTER = new ArrayList<>();

    static {
        SEMUA_DOKTER.add(new Dokter("dr. Budi, Sp.PD", LocalTime.of(8, 0), LocalTime.of(12, 0)));
        SEMUA_DOKTER.add(new Dokter("dr. Ani Lestari, Sp.A", LocalTime.of(8, 0), LocalTime.of(15, 0)));
        SEMUA_DOKTER.add(new Dokter("dr. Citra Dewi, Sp.OG", LocalTime.of(12, 0), LocalTime.of(18, 0)));
        SEMUA_DOKTER.add(new Dokter("dr. Dedi Kurniawan, Sp.JP", LocalTime.of(14, 0), LocalTime.of(20, 0)));
        SEMUA_DOKTER.add(new Dokter("dr. Eka Putri, Sp.M", LocalTime.of(17, 0), LocalTime.of(22, 0)));
    }

    // dokter yang sedang praktik pada waktu tertentu
    public static List<Dokter> getDokterTersedia(LocalTime waktu) {
        List<Dokter> hasil = new ArrayList<>();
        for (Dokter d : SEMUA_DOKTER) {
            if (d.tersediaPada(waktu)) {
                hasil.add(d);
            }
        }
        return hasil;
    }
}

package MediQueue.service;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import MediQueue.model.Pasien;
import MediQueue.model.PasienPrioritas;

/**
 * Pusat aturan urutan antrean dan estimasi waktu panggil.
 *
 * Aturan urutan (satu sumber untuk panggilBerikutnya dan hitungEstimasi):
 * 1. Pasien dengan penalti selalu diletakkan paling belakang.
 * 2. Pasien Prioritas didahulukan dari Reguler/BPJS.
 * 3. Aging: pasien non-prioritas yang sudah menunggu >= 5 menit naik setara
 *    prioritas, supaya pasien biasa tidak tertahan terus.
 * 4. Di dalam tingkat yang sama, urut berdasarkan waktu daftar lalu id.
 */
public class PerhitunganAntrean {

    public static final int MENIT_AGING = 5;

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Urutan alami pasien aktif (MENUNGGU / PULANG SEBENTAR) untuk satu dokter. */
    private static List<Pasien> urutAlami(List<Pasien> semua, String dokter) {
        List<Pasien> list = new ArrayList<>();
        for (Pasien q : semua) {
            if (q.getDokterNama().equals(dokter)
                    && (q.getStatus().equals("MENUNGGU") || q.getStatus().equals("PULANG SEBENTAR"))) {
                list.add(q);
            }
        }
        list.sort(Comparator.comparing(Pasien::getWaktuDaftar)
                .thenComparing(Pasien::getIdAntrean));
        return list;
    }

    private static long menitMenunggu(Pasien p, LocalTime sekarang) {
        try {
            LocalTime daftar = LocalTime.parse(p.getWaktuDaftar());
            return Math.max(0, Duration.between(daftar, sekarang).toMinutes());
        } catch (Exception e) {
            return 0;
        }
    }

    private static int tingkatEfektif(Pasien p, LocalTime sekarang) {
        boolean prioritas = p instanceof PasienPrioritas;
        boolean sudahLama = menitMenunggu(p, sekarang) >= MENIT_AGING;
        return (prioritas || sudahLama) ? 0 : 1;
    }

    /**
     * Urutan pasien MENUNGGU yang siap dipanggil untuk satu dokter.
     * Prioritas, aging, dan penalti sudah diperhitungkan di sini.
     */
    public static List<Pasien> urutkanMenunggu(List<Pasien> semua, String dokter) {
        LocalTime sekarang = LocalTime.now();
        List<Pasien> alami = urutAlami(semua, dokter);
        List<Pasien> urut = new ArrayList<>();
        for (Pasien p : alami) {
            if (p.getStatus().equals("MENUNGGU")) {
                urut.add(p);
            }
        }

        urut.sort((a, b) -> {
            boolean pa = a.isKenaPenalti();
            boolean pb = b.isKenaPenalti();
            if (pa != pb) {
                return pa ? 1 : -1; // pasien berpenalti selalu paling belakang
            }
            if (!pa) {
                int ta = tingkatEfektif(a, sekarang);
                int tb = tingkatEfektif(b, sekarang);
                if (ta != tb) {
                    return Integer.compare(ta, tb);
                }
            }
            int banding = a.getWaktuDaftar().compareTo(b.getWaktuDaftar());
            if (banding != 0) {
                return banding;
            }
            return a.getIdAntrean().compareTo(b.getIdAntrean());
        });
        return urut;
    }

    /** Pasien MENUNGGU berikutnya lintas semua dokter. */
    public static Pasien pilihBerikutnya(List<Pasien> semua) {
        LocalTime sekarang = LocalTime.now();
        List<Pasien> kandidat = new ArrayList<>();
        List<String> dokterDicek = new ArrayList<>();
        for (Pasien p : semua) {
            if (!p.getStatus().equals("MENUNGGU")) {
                continue;
            }
            if (dokterDicek.contains(p.getDokterNama())) {
                continue;
            }
            dokterDicek.add(p.getDokterNama());
            List<Pasien> urut = urutkanMenunggu(semua, p.getDokterNama());
            if (!urut.isEmpty()) {
                kandidat.add(urut.get(0));
            }
        }
        if (kandidat.isEmpty()) {
            return null;
        }
        kandidat.sort((a, b) -> {
            boolean pa = a.isKenaPenalti();
            boolean pb = b.isKenaPenalti();
            if (pa != pb) {
                return pa ? 1 : -1;
            }
            if (!pa) {
                int ta = tingkatEfektif(a, sekarang);
                int tb = tingkatEfektif(b, sekarang);
                if (ta != tb) {
                    return Integer.compare(ta, tb);
                }
            }
            int banding = a.getWaktuDaftar().compareTo(b.getWaktuDaftar());
            if (banding != 0) {
                return banding;
            }
            return a.getIdAntrean().compareTo(b.getIdAntrean());
        });
        return kandidat.get(0);
    }

    /**
     * Hitung ulang estimasi jam panggil pasien p memakai urutan yang sama
     * dengan proses pemanggilan.
     */
    public static void hitungEstimasi(Pasien p, List<Pasien> semua) {
        LocalTime sekarang = LocalTime.now();

        if (p.getStatus().equals("DIPANGGIL")) {
            // Sedang dilayani: tidak punya sisa tunggu.
            p.setSisaWaktuDetik(0);
            p.setEstimasiJamPanggil(sekarang.format(FORMAT_JAM));
            return;
        }
        if (!p.getStatus().equals("MENUNGGU")) {
            // PULANG SEBENTAR / TERLEWAT / SELESAI tidak memakai estimasi tunggu.
            return;
        }

        LocalTime mulai = sekarang;
        try {
            LocalTime jamMulai = LocalTime.parse(p.getDokterJamMulai());
            if (mulai.isBefore(jamMulai)) {
                mulai = jamMulai;
            }
        } catch (Exception e) {
            // biarkan pakai jam sekarang
        }

        int diDepan = 0;
        for (Pasien q : semua) {
            if (!q.getIdAntrean().equals(p.getIdAntrean())
                    && q.getDokterNama().equals(p.getDokterNama())
                    && q.getStatus().equals("DIPANGGIL")) {
                diDepan++;
            }
        }

        List<Pasien> gabungan = new ArrayList<>(semua);
        boolean ada = false;
        for (Pasien q : gabungan) {
            if (q.getIdAntrean().equals(p.getIdAntrean())) {
                ada = true;
                break;
            }
        }
        if (!ada) {
            gabungan.add(p);
        }

        List<Pasien> urut = urutkanMenunggu(gabungan, p.getDokterNama());
        for (Pasien q : urut) {
            if (q.getIdAntrean().equals(p.getIdAntrean())) {
                break;
            }
            diDepan++;
        }

        int menit = p.hitungEstimasiMenit(diDepan);
        LocalTime jam = mulai.plusMinutes(menit);

        // Kalau estimasi melewati jam selesai praktik, GUI memberi tanda.
        p.setSisaWaktuDetik(menit * 60);
        p.setEstimasiJamPanggil(jam.format(FORMAT_JAM));
    }
}

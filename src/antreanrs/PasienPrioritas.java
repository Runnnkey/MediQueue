package antreanrs;

public class PasienPrioritas extends Pasien {
    public PasienPrioritas(String idAntrean, String nama, String nik, String nomorAntrean,
                           String waktuDaftar, String status, String estimasiJamPanggil,
                           int sisaWaktuDetik, int penaltiNomor, String waktuIzinMulai,
                           int batasToleransiMenit, String dokterNama,
                           String dokterJamMulai, String dokterJamSelesai) {
        super(idAntrean, nama, nik, nomorAntrean, "Pasien Prioritas", waktuDaftar, status,
              estimasiJamPanggil, sisaWaktuDetik, penaltiNomor, waktuIzinMulai,
              batasToleransiMenit, dokterNama, dokterJamMulai, dokterJamSelesai);
    }

    @Override
    public int hitungEstimasiMenit(int jumlahPasienDiDepan) {
        // TODO: Sesuaikan durasi layanan pasien prioritas (lansia/darurat/ibu hamil)
        return Math.max(5, jumlahPasienDiDepan * 7);
    }

    @Override
    public int hitungPenaltiAntreUlang() {
        // TODO: Prioritas tetap didahulukan jika kembali tepat waktu
        return Math.max(0, getPenaltiNomor());
    }

    @Override
    public String buatPesanPeringatan(int sisaMenit, String dokterJamSelesai) {
        return "PRIORITAS - " + getNama() + " (" + getNomorAntrean() + ") - estimasi dipanggil "
               + sisaMenit + " menit lagi (batas praktik " + dokterJamSelesai + ").";
    }
}
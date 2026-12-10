package antreanrs;

public class PasienReguler extends Pasien {
    public PasienReguler(String idAntrean, String nama, String nik, String nomorAntrean,
                         String waktuDaftar, String status, String estimasiJamPanggil,
                         int sisaWaktuDetik, int penaltiNomor, String waktuIzinMulai,
                         int batasToleransiMenit, String dokterNama,
                         String dokterJamMulai, String dokterJamSelesai) {
        super(idAntrean, nama, nik, nomorAntrean, "Pasien Reguler", waktuDaftar, status,
              estimasiJamPanggil, sisaWaktuDetik, penaltiNomor, waktuIzinMulai,
              batasToleransiMenit, dokterNama, dokterJamMulai, dokterJamSelesai);
    }

    @Override
    public int hitungEstimasiMenit(int jumlahPasienDiDepan) {
        // TODO: Sesuaikan durasi rata-rata per pasien reguler
        return jumlahPasienDiDepan * 10;
    }

    @Override
    public int hitungPenaltiAntreUlang() {
        // TODO: Sesuaikan aturan penalti nomor saat pulang sebentar / kembali
        return getPenaltiNomor() + 2;
    }

    @Override
    public String buatPesanPeringatan(int sisaMenit, String dokterJamSelesai) {
        return "Pasien Reguler " + getNama() + " (" + getNomorAntrean() + ") - perkiraan panggil "
               + sisaMenit + " menit lagi (praktik dokter s.d. " + dokterJamSelesai + ").";
    }
}
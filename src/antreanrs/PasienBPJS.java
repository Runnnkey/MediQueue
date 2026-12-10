package antreanrs;

public class PasienBPJS extends Pasien {
    public PasienBPJS(String idAntrean, String nama, String nik, String nomorAntrean,
                      String waktuDaftar, String status, String estimasiJamPanggil,
                      int sisaWaktuDetik, int penaltiNomor, String waktuIzinMulai,
                      int batasToleransiMenit, String dokterNama,
                      String dokterJamMulai, String dokterJamSelesai) {
        super(idAntrean, nama, nik, nomorAntrean, "Pasien BPJS", waktuDaftar, status,
              estimasiJamPanggil, sisaWaktuDetik, penaltiNomor, waktuIzinMulai,
              batasToleransiMenit, dokterNama, dokterJamMulai, dokterJamSelesai);
    }

    @Override
    public int hitungEstimasiMenit(int jumlahPasienDiDepan) {
        // TODO: Sesuaikan durasi rata-rata pasien BPJS
        return jumlahPasienDiDepan * 12;
    }

    @Override
    public int hitungPenaltiAntreUlang() {
        // TODO: Sesuaikan aturan penalti antre ulang pasien BPJS
        return getPenaltiNomor() + 2;
    }

    @Override
    public String buatPesanPeringatan(int sisaMenit, String dokterJamSelesai) {
        return "Pasien BPJS " + getNama() + " (" + getNomorAntrean() + ") - harap kembali ke poli dalam "
               + sisaMenit + " menit (dokter selesai " + dokterJamSelesai + ").";
    }
}
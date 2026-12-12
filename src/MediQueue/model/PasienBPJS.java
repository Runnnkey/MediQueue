package MediQueue.model;

public class PasienBPJS extends Pasien {
    public PasienBPJS(String idAntrean, String nama, String nik, String nomorAntrean,
                      String waktuDaftar, String status, String estimasiJamPanggil,
                      int sisaWaktuDetik, int penaltiNomor, String waktuIzinMulai,
                      int batasToleransiMenit, int durasiMenitPerPasien,
                      int penaltiTetapTerlambat, String dokterNama,
                      String dokterJamMulai, String dokterJamSelesai) {
        super(idAntrean, nama, nik, nomorAntrean, "Pasien BPJS", waktuDaftar, status,
              estimasiJamPanggil, sisaWaktuDetik, penaltiNomor, waktuIzinMulai,
              batasToleransiMenit, durasiMenitPerPasien, penaltiTetapTerlambat,
              dokterNama, dokterJamMulai, dokterJamSelesai);
    }

    public int hitungPenaltiAntreUlang(int menitTerlambat) {
        if (menitTerlambat <= 0) {
            return getPenaltiNomor();
        }
        return getPenaltiNomor() + Math.max(0, getPenaltiTetapTerlambat());
    }

    @Override
    public int hitungPenaltiAntreUlang() {
        return hitungPenaltiAntreUlang(0);
    }

    public int hitungEstimasiMenit(int jumlahPasienDiDepan, int penaltiAktif) {
        int posisiEfektif = Math.max(0, jumlahPasienDiDepan + penaltiAktif);
        int durasiEfektif = Math.max(1, getDurasiMenitPerPasien());
        return posisiEfektif * durasiEfektif;
    }

    @Override
    public int hitungEstimasiMenit(int jumlahPasienDiDepan) {
        return hitungEstimasiMenit(jumlahPasienDiDepan, getPenaltiNomor());
    }

    @Override
    public String buatPesanPeringatan(int sisaMenit, String dokterJamSelesai) {
        String infoPenalti = getPenaltiNomor() > 0 ? " | Penalti: +" + getPenaltiNomor() : "";
        return "[BPJS] " + getNama() + " (" + getNomorAntrean() + ") - estimasi panggil "
               + sisaMenit + " menit lagi (toleransi " + getBatasToleransiMenit()
               + " mnt, dokter s.d. " + dokterJamSelesai + ")" + infoPenalti;
    }
}
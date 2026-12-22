package MediQueue.model;

public class PasienPrioritas extends Pasien {
    public PasienPrioritas(String idAntrean, String nama, String nik, String nomorAntrean,
                           String waktuDaftar, String status, String estimasiJamPanggil,
                           int sisaWaktuDetik, boolean kenaPenalti, String waktuIzinMulai,
                           int batasToleransiMenit, int durasiMenitPerPasien,
                           String dokterNama, String dokterJamMulai, String dokterJamSelesai) {
        super(idAntrean, nama, nik, nomorAntrean, "Pasien Prioritas", waktuDaftar, status,
              estimasiJamPanggil, sisaWaktuDetik, kenaPenalti, waktuIzinMulai,
              batasToleransiMenit, durasiMenitPerPasien,
              dokterNama, dokterJamMulai, dokterJamSelesai);
    }

    public int hitungEstimasiMenit(int jumlahPasienDiDepan) {
        int posisiEfektif = Math.max(0, jumlahPasienDiDepan);
        int durasiEfektif = Math.max(1, getDurasiMenitPerPasien());
        return posisiEfektif * durasiEfektif;
    }

    @Override
    public String buatPesanPeringatan(int sisaMenit, String dokterJamSelesai) {
        String infoPenalti = isKenaPenalti() ? " | Penalti: Ya" : "";
        return "[PRIORITAS] " + getNama() + " (" + getNomorAntrean() + ") - estimasi panggil "
               + sisaMenit + " menit lagi (toleransi " + getBatasToleransiMenit()
               + " mnt, batas praktik " + dokterJamSelesai + ")" + infoPenalti;
    }
}

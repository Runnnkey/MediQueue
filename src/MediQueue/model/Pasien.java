package MediQueue.model;

import MediQueue.interfaces.AturanAntrean;
import MediQueue.interfaces.NotifikasiPasien;

public abstract class Pasien implements AturanAntrean, NotifikasiPasien {
    private String idAntrean;
    private String nama;
    private String nik;
    private String nomorAntrean;
    private String jenisPasien;
    private String waktuDaftar;
    private String status; // "DIPANGGIL", "MENUNGGU", "PULANG SEBENTAR", "TERLEWAT"
    private String estimasiJamPanggil;
    private int sisaWaktuDetik;
    private int penaltiNomor;
    private String waktuIzinMulai;
    private int batasToleransiMenit;
    private int durasiMenitPerPasien;
    private int penaltiTetapTerlambat;
    private String dokterNama;
    private String dokterJamMulai;
    private String dokterJamSelesai;

    public Pasien(String idAntrean, String nama, String nik, String nomorAntrean,
                  String jenisPasien, String waktuDaftar, String status,
                  String estimasiJamPanggil, int sisaWaktuDetik, int penaltiNomor,
                  String waktuIzinMulai, int batasToleransiMenit,
                  int durasiMenitPerPasien, int penaltiTetapTerlambat,
                  String dokterNama, String dokterJamMulai, String dokterJamSelesai) {
        this.idAntrean = idAntrean;
        this.nama = nama;
        this.nik = nik;
        this.nomorAntrean = nomorAntrean;
        this.jenisPasien = jenisPasien;
        this.waktuDaftar = waktuDaftar;
        this.status = status;
        this.estimasiJamPanggil = estimasiJamPanggil;
        this.sisaWaktuDetik = sisaWaktuDetik;
        this.penaltiNomor = penaltiNomor;
        this.waktuIzinMulai = waktuIzinMulai;
        this.batasToleransiMenit = batasToleransiMenit;
        this.durasiMenitPerPasien = durasiMenitPerPasien;
        this.penaltiTetapTerlambat = penaltiTetapTerlambat;
        this.dokterNama = dokterNama;
        this.dokterJamMulai = dokterJamMulai;
        this.dokterJamSelesai = dokterJamSelesai;
    }

    // --- Getter & Setter ---
    public String getIdAntrean() { return idAntrean; }
    public void setIdAntrean(String idAntrean) { this.idAntrean = idAntrean; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(String nomorAntrean) { this.nomorAntrean = nomorAntrean; }

    public String getJenisPasien() { return jenisPasien; }
    public void setJenisPasien(String jenisPasien) { this.jenisPasien = jenisPasien; }

    public String getWaktuDaftar() { return waktuDaftar; }
    public void setWaktuDaftar(String waktuDaftar) { this.waktuDaftar = waktuDaftar; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEstimasiJamPanggil() { return estimasiJamPanggil; }
    public void setEstimasiJamPanggil(String estimasiJamPanggil) { this.estimasiJamPanggil = estimasiJamPanggil; }

    public int getSisaWaktuDetik() { return sisaWaktuDetik; }
    public void setSisaWaktuDetik(int sisaWaktuDetik) { this.sisaWaktuDetik = sisaWaktuDetik; }

    public int getPenaltiNomor() { return penaltiNomor; }
    public void setPenaltiNomor(int penaltiNomor) { this.penaltiNomor = penaltiNomor; }

    public String getWaktuIzinMulai() { return waktuIzinMulai; }
    public void setWaktuIzinMulai(String waktuIzinMulai) { this.waktuIzinMulai = waktuIzinMulai; }

    public int getBatasToleransiMenit() { return batasToleransiMenit; }
    public void setBatasToleransiMenit(int batasToleransiMenit) { this.batasToleransiMenit = batasToleransiMenit; }

    public int getDurasiMenitPerPasien() { return durasiMenitPerPasien; }
    public void setDurasiMenitPerPasien(int durasiMenitPerPasien) { this.durasiMenitPerPasien = durasiMenitPerPasien; }

    public int getPenaltiTetapTerlambat() { return penaltiTetapTerlambat; }
    public void setPenaltiTetapTerlambat(int penaltiTetapTerlambat) { this.penaltiTetapTerlambat = penaltiTetapTerlambat; }

    public String getDokterNama() { return dokterNama; }
    public void setDokterNama(String dokterNama) { this.dokterNama = dokterNama; }

    public String getDokterJamMulai() { return dokterJamMulai; }
    public void setDokterJamMulai(String dokterJamMulai) { this.dokterJamMulai = dokterJamMulai; }

    public String getDokterJamSelesai() { return dokterJamSelesai; }
    public void setDokterJamSelesai(String dokterJamSelesai) { this.dokterJamSelesai = dokterJamSelesai; }
}
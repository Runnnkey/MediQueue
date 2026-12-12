package MediQueue.interfaces;

public interface AturanAntrean {
    int hitungEstimasiMenit(int jumlahPasienDiDepan);
    int hitungPenaltiAntreUlang();
    int hitungPenaltiAntreUlang(int menitTerlambat);
}

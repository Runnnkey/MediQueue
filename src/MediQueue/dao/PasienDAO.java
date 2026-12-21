package MediQueue.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import MediQueue.database.DatabaseConnection;
import MediQueue.model.Pasien;
import MediQueue.model.PasienBPJS;
import MediQueue.model.PasienPrioritas;
import MediQueue.model.PasienReguler;

public class PasienDAO {

    public void tambahPasien(Pasien p) throws SQLException {
        String sql = "INSERT INTO pasien_antrian (id_antrean, nama, nik, nomor_antrean, jenis_pasien, " +
                     "waktu_daftar, status, estimasi_jam_panggil, sisa_menit, penalti_nomor, " +
                     "waktu_izin_mulai, batas_toleransi_menit, durasi_menit_per_pasien, " +
                     "penalti_tetap_terlambat, dokter_nama, dokter_jam_mulai, dokter_jam_selesai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdAntrean());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNik());
            ps.setString(4, p.getNomorAntrean());
            ps.setString(5, p.getJenisPasien());
            ps.setString(6, p.getWaktuDaftar());
            ps.setString(7, p.getStatus());
            ps.setString(8, p.getEstimasiJamPanggil());
            ps.setInt(9, p.getSisaWaktuDetik() / 60);
            ps.setInt(10, p.getPenaltiNomor());
            ps.setString(11, p.getWaktuIzinMulai());
            ps.setInt(12, p.getBatasToleransiMenit());
            ps.setInt(13, p.getDurasiMenitPerPasien());
            ps.setInt(14, p.getPenaltiTetapTerlambat());
            ps.setString(15, p.getDokterNama());
            ps.setString(16, p.getDokterJamMulai());
            ps.setString(17, p.getDokterJamSelesai());
            ps.executeUpdate();
        }
    }

    public List<Pasien> getAllPasien() throws SQLException {
        List<Pasien> list = new ArrayList<>();
        String sql = "SELECT * FROM pasien_antrian";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id_antrean");
                String nama = rs.getString("nama");
                String nik = rs.getString("nik");
                String noAntrean = rs.getString("nomor_antrean");
                String jenis = rs.getString("jenis_pasien");
                String daftar = rs.getString("waktu_daftar");
                String status = rs.getString("status");
                String estimasi = rs.getString("estimasi_jam_panggil");
                int sisaMenit = rs.getInt("sisa_menit");
                int penalti = rs.getInt("penalti_nomor");
                String izinMulai = rs.getString("waktu_izin_mulai");

                int batasToleransi = getIntOrDefault(rs, "batas_toleransi_menit", 30);
                int durasiPerPasien = getIntOrDefault(rs, "durasi_menit_per_pasien", 10);
                int penaltiTetap = getIntOrDefault(rs, "penalti_tetap_terlambat", 2);

                String drNama = rs.getString("dokter_nama");
                String drMulai = rs.getString("dokter_jam_mulai");
                String drSelesai = rs.getString("dokter_jam_selesai");

                Pasien p;
                if ("Pasien Reguler".equals(jenis)) {
                    p = new PasienReguler(id, nama, nik, noAntrean, daftar, status, estimasi,
                            sisaMenit * 60, penalti, izinMulai, batasToleransi,
                            durasiPerPasien, penaltiTetap, drNama, drMulai, drSelesai);
                } else if ("Pasien BPJS".equals(jenis)) {
                    p = new PasienBPJS(id, nama, nik, noAntrean, daftar, status, estimasi,
                            sisaMenit * 60, penalti, izinMulai, batasToleransi,
                            durasiPerPasien, penaltiTetap, drNama, drMulai, drSelesai);
                } else {
                    p = new PasienPrioritas(id, nama, nik, noAntrean, daftar, status, estimasi,
                            sisaMenit * 60, penalti, izinMulai, batasToleransi,
                            durasiPerPasien, penaltiTetap, drNama, drMulai, drSelesai);
                }
                list.add(p);
            }
        }
        // Pengurutan: DIPANGGIL -> MENUNGGU -> PULANG SEBENTAR -> TERLEWAT
        list.sort(Comparator.comparing((Pasien p) -> getUrutanStatus(p.getStatus()))
                .thenComparing(Pasien::getNomorAntrean));
        return list;
    }

    private int getIntOrDefault(ResultSet rs, String columnLabel, int defaultValue) {
        try {
            int val = rs.getInt(columnLabel);
            return rs.wasNull() ? defaultValue : val;
        } catch (SQLException e) {
            return defaultValue;
        }
    }

    private int getUrutanStatus(String status) {
        if ("DIPANGGIL".equals(status)) return 1;
        if ("MENUNGGU".equals(status)) return 2;
        if ("PULANG SEBENTAR".equals(status)) return 3;
        if ("TERLEWAT".equals(status)) return 4;
        return 5;
    }

    public void updateStatusPasien(String idAntrean, String statusBaru, int penalti,
                                   String izinMulai, int sisaMenit) throws SQLException {
        String sql = "UPDATE pasien_antrian SET status=?, penalti_nomor=?, waktu_izin_mulai=?, sisa_menit=? WHERE id_antrean=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, penalti);
            ps.setString(3, izinMulai);
            ps.setInt(4, sisaMenit);
            ps.setString(5, idAntrean);
            ps.executeUpdate();
        }
    }

    public void updatePengaturanAntrean(String idAntrean, int batasToleransiMenit,
                                        int durasiMenitPerPasien, int penaltiTetapTerlambat) throws SQLException {
        String sql = "UPDATE pasien_antrian SET batas_toleransi_menit=?, durasi_menit_per_pasien=?, " +
                     "penalti_tetap_terlambat=? WHERE id_antrean=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batasToleransiMenit);
            ps.setInt(2, durasiMenitPerPasien);
            ps.setInt(3, penaltiTetapTerlambat);
            ps.setString(4, idAntrean);
            ps.executeUpdate();
        }
    }

    public void updateEstimasi(String idAntrean, String estimasi, int sisaMenit) throws SQLException {
        String sql = "UPDATE pasien_antrian SET estimasi_jam_panggil=?, sisa_menit=? WHERE id_antrean=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estimasi);
            ps.setInt(2, sisaMenit);
            ps.setString(3, idAntrean);
            ps.executeUpdate();
        }
    }

    public void hapusPasien(String idAntrean) throws SQLException {
        String sql = "DELETE FROM pasien_antrian WHERE id_antrean=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idAntrean);
            ps.executeUpdate();
        }
    }
}
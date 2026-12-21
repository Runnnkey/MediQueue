CREATE DATABASE IF NOT EXISTS antrian_rs_db;
USE antrian_rs_db;

CREATE TABLE IF NOT EXISTS pasien_antrian (
    id_antrean VARCHAR(15) PRIMARY KEY,
    nama VARCHAR(60) NOT NULL,
    nik VARCHAR(20) NOT NULL,
    nomor_antrean VARCHAR(10) NOT NULL,
    jenis_pasien VARCHAR(25) NOT NULL,
    waktu_daftar VARCHAR(10) NOT NULL,
    status VARCHAR(25) NOT NULL, -- MENUNGGU, PULANG SEBENTAR, DIPANGGIL, TERLEWAT, SELESAI
    estimasi_jam_panggil VARCHAR(10) NOT NULL,
    sisa_menit INT NOT NULL, -- arti tergantung status: MENUNGGU = estimasi tunggu, PULANG SEBENTAR = sisa izin, lainnya 0
    penalti_nomor INT DEFAULT 0,
    waktu_izin_mulai VARCHAR(10) DEFAULT NULL,
    batas_toleransi_menit INT DEFAULT 2,
    durasi_menit_per_pasien INT DEFAULT 2,
    penalti_tetap_terlambat INT DEFAULT 2,
    dokter_nama VARCHAR(50) NOT NULL,
    dokter_jam_mulai VARCHAR(10) NOT NULL,
    dokter_jam_selesai VARCHAR(10) NOT NULL
);

INSERT INTO pasien_antrian
(id_antrean, nama, nik, nomor_antrean, jenis_pasien, waktu_daftar, status,
 estimasi_jam_panggil, sisa_menit, penalti_nomor, waktu_izin_mulai,
 batas_toleransi_menit, durasi_menit_per_pasien, penalti_tetap_terlambat,
 dokter_nama, dokter_jam_mulai, dokter_jam_selesai)
VALUES
('P-001', 'Ahmad Ridwan', '3578010203040001', 'REG-001', 'Pasien Reguler', '08:10:00', 'MENUNGGU', '08:22:00', 4, 0, NULL, 2, 2, 2, 'dr. Budi, Sp.PD', '08:00:00', '12:00:00'),
('P-002', 'Siti Rahma', '3578010203040002', 'BPJS-001', 'Pasien BPJS', '08:12:00', 'PULANG SEBENTAR', '08:37:00', 2, 0, '08:15:00', 2, 2, 2, 'dr. Budi, Sp.PD', '08:00:00', '12:00:00'),
('P-003', 'H. Sastro', '3578010203040003', 'PRIO-001', 'Pasien Prioritas', '08:14:00', 'DIPANGGIL', '08:15:00', 0, 0, NULL, 2, 2, 2, 'dr. Budi, Sp.PD', '08:00:00', '12:00:00');

package MediQueue.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import MediQueue.model.Pasien;
import MediQueue.service.PerhitunganAntrean;

import java.awt.*;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HalamanRs extends JPanel {

    private BorderLayout layoutUtama;
    private GridLayout layoutAtas;
    private GridLayout layoutBawah;
    private FlowLayout layoutTombol;

    private JPanel panelAtas;
    private JPanel panelBawah;
    private JPanel panelTombol;

    private ImageIcon iconLogo;
    private ImageIcon iconWarning;

    private JLabel labelLogo;
    private JLabel labelJudul;
    private JLabel labelNotifikasi;

    private DefaultTableModel tableModel;
    private JTable tabel;
    private JScrollPane scrollTabel;

    private JButton tombolTambah;
    private JButton tombolPulang;
    private JButton tombolKembali;
    private JButton tombolPanggil;
    private JButton tombolSelesai;
    private JButton tombolTerlewat;
    private JButton tombolHapus;

    private DateTimeFormatter formatJam;
    private List<Pasien> daftarPasien;

    private MainFrame frame;

    public HalamanRs(MainFrame frame) {
        this.frame = frame;

        layoutUtama = new BorderLayout(0, 8);
        layoutAtas = new GridLayout(2, 1, 0, 4);
        layoutBawah = new GridLayout(2, 1, 0, 4);
        layoutTombol = new FlowLayout(FlowLayout.CENTER, 8, 8);

        panelAtas = new JPanel();
        panelBawah = new JPanel();
        panelTombol = new JPanel();

        iconLogo = new ImageIcon("src/assets/logo_mediqueue.png");
        iconWarning = new ImageIcon("src/assets/warning.png");

        labelLogo = new JLabel(iconLogo);
        labelJudul = new JLabel("Daftar Antrean Pasien", SwingConstants.CENTER);
        labelNotifikasi = new JLabel("Sistem siap memantau antrean dan estimasi jam panggil.", SwingConstants.CENTER);

        String[] kolom = {
            "ID", "No. Antrean", "Nama", "NIK", "Jenis", "Status",
            "Est. Jam Panggil", "Sisa Tunggu (mnt)", "Sisa Izin (mnt)",
            "Penalti", "Dokter", "Selesai"
        };
        tableModel = new DefaultTableModel(kolom, 0);
        tabel = new JTable(tableModel);
        scrollTabel = new JScrollPane(tabel);

        tombolTambah = new JButton("Tambah Pasien");
        tombolPulang = new JButton("Pulang Sebentar");
        tombolKembali = new JButton("Sudah Kembali");
        tombolPanggil = new JButton("Panggil Berikutnya");
        tombolSelesai = new JButton("Selesai");
        tombolTerlewat = new JButton("Terlewat");
        tombolHapus = new JButton("Hapus");

        formatJam = DateTimeFormatter.ofPattern("HH:mm:ss");

        // atur tampilan
        setBackground(Theme.PUTIH);
        setBorder(BorderFactory.createLineBorder(Theme.PUTIH, 8));
        panelAtas.setBackground(Theme.PUTIH);
        panelBawah.setBackground(Theme.PUTIH);
        panelTombol.setBackground(Theme.PUTIH);

        labelLogo.setHorizontalAlignment(SwingConstants.CENTER);
        labelJudul.setFont(Theme.JUDUL);
        labelJudul.setForeground(Theme.BIRU);

        labelNotifikasi.setOpaque(true);
        labelNotifikasi.setFont(Theme.NORMAL);
        labelNotifikasi.setBackground(Theme.KUNING);
        labelNotifikasi.setForeground(Theme.HITAM);

        tabel.setFont(Theme.NORMAL);
        tabel.setForeground(Theme.HITAM);
        tabel.setRowHeight(24);
        tabel.setFillsViewportHeight(true);
        tabel.setDefaultEditor(Object.class, null);
        tabel.getTableHeader().setFont(Theme.TOMBOL);
        tabel.getTableHeader().setBackground(Theme.BIRU);
        tabel.getTableHeader().setForeground(Theme.PUTIH);
        scrollTabel.setBorder(BorderFactory.createLineBorder(Theme.BIRU, 1));

        // lebar kolom tabel
        int[] lebar = {45, 80, 105, 125, 95, 115, 105, 95, 85, 55, 115, 60};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        tombolTambah.setFont(Theme.TOMBOL);
        tombolTambah.setBackground(Theme.KUNING);
        tombolTambah.setForeground(Theme.HITAM);

        tombolPulang.setFont(Theme.TOMBOL);
        tombolPulang.setBackground(Theme.BIRU);
        tombolPulang.setForeground(Theme.PUTIH);

        tombolKembali.setFont(Theme.TOMBOL);
        tombolKembali.setBackground(Theme.BIRU);
        tombolKembali.setForeground(Theme.PUTIH);

        tombolPanggil.setFont(Theme.TOMBOL);
        tombolPanggil.setBackground(Theme.BIRU);
        tombolPanggil.setForeground(Theme.PUTIH);

        tombolSelesai.setFont(Theme.TOMBOL);
        tombolSelesai.setBackground(Theme.BIRU);
        tombolSelesai.setForeground(Theme.PUTIH);

        tombolTerlewat.setFont(Theme.TOMBOL);
        tombolTerlewat.setBackground(Theme.PUTIH);
        tombolTerlewat.setForeground(Theme.BIRU);

        tombolHapus.setFont(Theme.TOMBOL);
        tombolHapus.setBackground(Theme.PUTIH);
        tombolHapus.setForeground(Theme.BIRU);

        // aksi tombol
        tombolTambah.addActionListener(e -> frame.bukaDaftar());
        tombolPulang.addActionListener(e -> pulangSebentar());
        tombolKembali.addActionListener(e -> sudahKembali());
        tombolPanggil.addActionListener(e -> panggilBerikutnya());
        tombolSelesai.addActionListener(e -> ubahStatus("DIPANGGIL", "SELESAI"));
        tombolTerlewat.addActionListener(e -> ubahStatus("DIPANGGIL", "TERLEWAT"));
        tombolHapus.addActionListener(e -> hapusPasien());

        // tombol aktif/nonaktif mengikuti status baris terpilih
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        // susun panel atas
        panelAtas.setLayout(layoutAtas);
        panelAtas.add(labelLogo);
        panelAtas.add(labelJudul);

        // susun panel tombol
        panelTombol.setLayout(layoutTombol);
        panelTombol.add(tombolTambah);
        panelTombol.add(tombolPulang);
        panelTombol.add(tombolKembali);
        panelTombol.add(tombolPanggil);
        panelTombol.add(tombolSelesai);
        panelTombol.add(tombolTerlewat);
        panelTombol.add(tombolHapus);

        // susun panel bawah
        panelBawah.setLayout(layoutBawah);
        panelBawah.add(panelTombol);
        panelBawah.add(labelNotifikasi);

        // susun halaman
        setLayout(layoutUtama);
        add(panelAtas, BorderLayout.NORTH);
        add(scrollTabel, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        perbaruiTombol();
    }

    // READ: ambil data dari database lalu tampilkan di tabel
    public void muatDataTabel() {
        SwingUtilities.invokeLater(() -> {
            try {
                String idTerpilih = null;
                Pasien terpilih = pasienTerpilihTanpaPesan();
                if (terpilih != null) {
                    idTerpilih = terpilih.getIdAntrean();
                }
                daftarPasien = frame.getPasienDAO().getAllPasien();
                tableModel.setRowCount(0);
                for (Pasien p : daftarPasien) {
                    tableModel.addRow(new Object[]{
                        p.getIdAntrean(),
                        p.getNomorAntrean(),
                        p.getNama(),
                        p.getNik(),
                        p.getJenisPasien(),
                        p.getStatus(),
                        p.getEstimasiJamPanggil(),
                        teksSisaTunggu(p),
                        teksSisaIzin(p),
                        p.getPenaltiNomor(),
                        p.getDokterNama(),
                        p.getDokterJamSelesai()
                    });
                }
                // pilih kembali pasien yang tadi terpilih
                for (int i = 0; i < daftarPasien.size(); i++) {
                    if (daftarPasien.get(i).getIdAntrean().equals(idTerpilih)) {
                        tabel.setRowSelectionInterval(i, i);
                    }
                }
                perbaruiTombol();
            } catch (SQLException e) {
                tampilkanNotifikasi("Error memuat tabel: " + e.getMessage());
            }
        });
    }

    private String teksSisaTunggu(Pasien p) {
        if (p.getStatus().equals("MENUNGGU")) {
            return String.valueOf(p.getSisaWaktuDetik() / 60);
        }
        if (p.getStatus().equals("DIPANGGIL")) {
            return "0";
        }
        return "-";
    }

    private String teksSisaIzin(Pasien p) {
        if (!p.getStatus().equals("PULANG SEBENTAR")) {
            return "-";
        }
        if (p.getWaktuIzinMulai() == null) {
            return String.valueOf(p.getBatasToleransiMenit());
        }
        try {
            LocalTime mulai = LocalTime.parse(p.getWaktuIzinMulai());
            long berlalu = Math.max(0, Duration.between(mulai, LocalTime.now()).getSeconds());
            long sisaDetik = Math.max(0, p.getBatasToleransiMenit() * 60L - berlalu);
            return String.valueOf((int) Math.ceil(sisaDetik / 60.0));
        } catch (Exception e) {
            return String.valueOf(p.getBatasToleransiMenit());
        }
    }

    public void tampilkanNotifikasi(String pesan) {
        SwingUtilities.invokeLater(() -> labelNotifikasi.setText(pesan));
    }

    private void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "MediQueue",
                JOptionPane.PLAIN_MESSAGE, iconWarning);
    }

    private void perbaruiTombol() {
        Pasien p = pasienTerpilihTanpaPesan();
        boolean ada = p != null;
        String status = ada ? p.getStatus() : "";
        tombolPulang.setEnabled(ada && status.equals("MENUNGGU"));
        tombolKembali.setEnabled(ada && status.equals("PULANG SEBENTAR"));
        tombolSelesai.setEnabled(ada && status.equals("DIPANGGIL"));
        tombolTerlewat.setEnabled(ada && status.equals("DIPANGGIL"));
        tombolHapus.setEnabled(ada);
        tombolPanggil.setEnabled(true);
    }

    private Pasien pasienTerpilihTanpaPesan() {
        int barisView = tabel.getSelectedRow();
        if (barisView < 0 || daftarPasien == null) {
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(barisView);
        if (barisModel >= tableModel.getRowCount()) {
            return null;
        }
        String id = String.valueOf(tableModel.getValueAt(barisModel, 0));
        for (Pasien p : daftarPasien) {
            if (p.getIdAntrean().equals(id)) {
                return p;
            }
        }
        return null;
    }

    // ambil pasien dari baris yang dipilih di tabel
    private Pasien pasienTerpilih() {
        Pasien p = pasienTerpilihTanpaPesan();
        if (p == null) {
            tampilkanPesan("Pilih salah satu pasien di tabel terlebih dahulu.");
        }
        return p;
    }

    // UPDATE: pasien MENUNGGU izin pulang sebentar
    private void pulangSebentar() {
        Pasien p = pasienTerpilih();
        if (p == null) {
            return;
        }
        if (!p.getStatus().equals("MENUNGGU")) {
            tampilkanPesan("Hanya pasien berstatus MENUNGGU yang bisa pulang sebentar.");
            return;
        }
        try {
            String izinMulai = LocalTime.now().format(formatJam);
            // sisa_menit saat PULANG SEBENTAR = sisa toleransi izin (bukan estimasi antrean).
            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), "PULANG SEBENTAR",
                    p.getPenaltiNomor(), izinMulai, p.getBatasToleransiMenit());
            tampilkanNotifikasi(p.getNama() + " pulang sebentar sejak " + izinMulai
                    + " (toleransi " + p.getBatasToleransiMenit() + " menit).");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal mengubah status: " + e.getMessage());
        }
    }

    // UPDATE: pasien kembali, kena penalti kalau melewati batas toleransi
    private void sudahKembali() {
        Pasien p = pasienTerpilih();
        if (p == null) {
            return;
        }
        if (!p.getStatus().equals("PULANG SEBENTAR")) {
            tampilkanPesan("Hanya pasien berstatus PULANG SEBENTAR yang bisa kembali.");
            return;
        }
        try {
            int menitIzin = 0;
            if (p.getWaktuIzinMulai() != null) {
                try {
                    LocalTime mulai = LocalTime.parse(p.getWaktuIzinMulai());
                    menitIzin = (int) Math.max(0, Duration.between(mulai, LocalTime.now()).toMinutes());
                } catch (Exception e) {
                    menitIzin = 0;
                }
            }
            int menitTerlambat = Math.max(0, menitIzin - p.getBatasToleransiMenit());
            int penaltiBaru = p.hitungPenaltiAntreUlang(menitTerlambat);

            p.setStatus("MENUNGGU");
            p.setPenaltiNomor(penaltiBaru);
            PerhitunganAntrean.hitungEstimasi(p, daftarPasien);

            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), "MENUNGGU",
                    penaltiBaru, null, p.getSisaWaktuDetik() / 60);
            frame.getPasienDAO().updateEstimasi(p.getIdAntrean(), p.getEstimasiJamPanggil(),
                    p.getSisaWaktuDetik() / 60);
            perbaruiEstimasiDokter(p.getDokterNama());

            if (menitTerlambat > 0) {
                tampilkanNotifikasi(p.getNama() + " terlambat " + menitTerlambat
                        + " menit, penalti menjadi " + penaltiBaru + " nomor.");
            } else {
                tampilkanNotifikasi(p.getNama() + " kembali tepat waktu, tanpa penalti.");
            }
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal mengubah status: " + e.getMessage());
        }
    }

    // UPDATE: petugas memanggil pasien MENUNGGU berikutnya
    // (Prioritas lebih dulu, aging, dan penalti diatur di PerhitunganAntrean)
    private void panggilBerikutnya() {
        Pasien berikut = PerhitunganAntrean.pilihBerikutnya(daftarPasien);
        if (berikut == null) {
            tampilkanPesan("Tidak ada pasien yang sedang menunggu.");
            return;
        }
        for (Pasien p : daftarPasien) {
            if (p.getStatus().equals("DIPANGGIL") && p.getDokterNama().equals(berikut.getDokterNama())) {
                tampilkanPesan("Selesaikan dulu pasien yang sedang dipanggil: " + p.getNama() + ".");
                return;
            }
        }
        try {
            // Saat dipanggil: sisa tunggu = 0, estimasi jam panggil = jam pemanggilan aktual.
            frame.getPasienDAO().updateStatusPasien(berikut.getIdAntrean(), "DIPANGGIL",
                    berikut.getPenaltiNomor(), null, 0);
            frame.getPasienDAO().updateEstimasi(berikut.getIdAntrean(),
                    LocalTime.now().format(formatJam), 0);
            perbaruiEstimasiDokter(berikut.getDokterNama());
            tampilkanNotifikasi("Memanggil " + berikut.getNomorAntrean() + " - " + berikut.getNama()
                    + " ke " + berikut.getDokterNama() + ".");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal memanggil pasien: " + e.getMessage());
        }
    }

    /** Hitung ulang estimasi semua pasien MENUNGGU untuk satu dokter di database. */
    private void perbaruiEstimasiDokter(String dokter) throws SQLException {
        List<Pasien> terbaru = frame.getPasienDAO().getAllPasien();
        for (Pasien p : terbaru) {
            if (p.getDokterNama().equals(dokter) && p.getStatus().equals("MENUNGGU")) {
                PerhitunganAntrean.hitungEstimasi(p, terbaru);
                frame.getPasienDAO().updateEstimasi(p.getIdAntrean(),
                        p.getEstimasiJamPanggil(), p.getSisaWaktuDetik() / 60);
            }
        }
    }

    // UPDATE: tandai pasien SELESAI atau TERLEWAT
    private void ubahStatus(String statusSyarat, String statusBaru) {
        Pasien p = pasienTerpilih();
        if (p == null) {
            return;
        }
        if (!p.getStatus().equals(statusSyarat)) {
            tampilkanPesan("Aksi ini hanya untuk pasien berstatus " + statusSyarat + ".");
            return;
        }
        try {
            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), statusBaru,
                    p.getPenaltiNomor(), null, 0);
            perbaruiEstimasiDokter(p.getDokterNama());
            tampilkanNotifikasi(p.getNama() + " ditandai " + statusBaru + ".");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal mengubah status: " + e.getMessage());
        }
    }

    // DELETE: hapus pasien setelah konfirmasi
    private void hapusPasien() {
        Pasien p = pasienTerpilih();
        if (p == null) {
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Hapus antrean " + p.getNomorAntrean() + " atas nama " + p.getNama() + "?",
                "MediQueue", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, iconWarning);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            frame.getPasienDAO().hapusPasien(p.getIdAntrean());
            perbaruiEstimasiDokter(p.getDokterNama());
            tampilkanNotifikasi("Antrean " + p.getNomorAntrean() + " dihapus.");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal menghapus pasien: " + e.getMessage());
        }
    }
}

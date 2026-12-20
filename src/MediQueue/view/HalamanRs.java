package MediQueue.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import MediQueue.model.Pasien;
import MediQueue.model.PasienPrioritas;
import MediQueue.service.PerhitunganAntrean;

import java.awt.*;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HalamanRs extends JPanel {

    private BorderLayout layoutUtama;
    private GridLayout layoutAtas;
    private GridLayout layoutBawah;
    private FlowLayout layoutTombol;

    private JPanel panelHeader;
    private JPanel panelJam;
    private JPanel panelJamWrapper;
    private JPanel panelPenyeimbang;
    private JPanel panelAtas;
    private JPanel panelBawah;
    private JPanel panelTombol;

    private ImageIcon iconLogo;
    private ImageIcon iconWarning;

    private JLabel labelLogo;
    private JLabel labelJudul;
    private JLabel labelJam;
    private JLabel labelTanggal;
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
    private DateTimeFormatter formatJamLayar;
    private DateTimeFormatter formatTanggal;
    private Timer timerJam;
    private List<Pasien> daftarPasien;

    private MainFrame frame;

    public HalamanRs(MainFrame frame) {
        this.frame = frame;

        layoutUtama = new BorderLayout(0, 8);
        layoutAtas = new GridLayout(2, 1, 0, 4);
        layoutBawah = new GridLayout(2, 1, 0, 4);
        layoutTombol = new FlowLayout(FlowLayout.CENTER, 8, 8);

        panelHeader = new JPanel();
        panelJam = new JPanel();
        panelJamWrapper = new JPanel();
        panelPenyeimbang = new JPanel();
        panelAtas = new JPanel();
        panelBawah = new JPanel();
        panelTombol = new JPanel();

        iconLogo = new ImageIcon("src/assets/logo_mediqueue.png");
        iconWarning = new ImageIcon("src/assets/warning.png");

        labelLogo = new JLabel(iconLogo);
        labelJudul = new JLabel("Daftar Antrean Pasien", SwingConstants.CENTER);
        labelJam = new JLabel("", SwingConstants.RIGHT);
        labelTanggal = new JLabel("", SwingConstants.RIGHT);
        labelNotifikasi = new JLabel("Sistem siap memantau antrean dan estimasi jam panggil.", SwingConstants.CENTER);

        String[] kolom = {
            "ID", "No. Antrean", "Nama", "NIK", "Jenis",
            "Status", "Est. Jam Panggil", "Sisa (Menit)", "Penalti", "Dokter", "Selesai"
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
        formatJamLayar = DateTimeFormatter.ofPattern("HH:mm:ss");
        formatTanggal = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.forLanguageTag("id-ID"));

        // atur tampilan
        setBackground(Theme.PUTIH);
        setBorder(BorderFactory.createLineBorder(Theme.PUTIH, 8));
        panelHeader.setBackground(Theme.PUTIH);
        panelJam.setBackground(Theme.PUTIH);
        panelJamWrapper.setBackground(Theme.PUTIH);
        panelPenyeimbang.setBackground(Theme.PUTIH);
        panelAtas.setBackground(Theme.PUTIH);
        panelBawah.setBackground(Theme.PUTIH);
        panelTombol.setBackground(Theme.PUTIH);

        labelLogo.setHorizontalAlignment(SwingConstants.CENTER);
        labelJudul.setFont(Theme.JUDUL);
        labelJudul.setForeground(Theme.BIRU);

        labelJam.setFont(new Font("Arial", Font.BOLD, 18));
        labelJam.setForeground(Theme.BIRU);
        labelTanggal.setFont(Theme.NORMAL);
        labelTanggal.setForeground(Theme.HITAM);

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
        int[] lebar = {45, 80, 110, 130, 100, 125, 115, 90, 55, 120, 65};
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

        // susun header: judul di tengah, jam di pojok kanan atas
        panelJam.setLayout(new GridLayout(2, 1, 0, 0));
        panelJam.add(labelJam);
        panelJam.add(labelTanggal);

        panelJamWrapper.setLayout(new BorderLayout());
        panelJamWrapper.setPreferredSize(new Dimension(200, 10));
        panelJamWrapper.add(panelJam, BorderLayout.NORTH);
        panelPenyeimbang.setPreferredSize(new Dimension(200, 10));

        panelHeader.setLayout(new BorderLayout());
        panelHeader.add(panelPenyeimbang, BorderLayout.WEST);
        panelHeader.add(panelAtas, BorderLayout.CENTER);
        panelHeader.add(panelJamWrapper, BorderLayout.EAST);

        // susun panel bawah
        panelBawah.setLayout(layoutBawah);
        panelBawah.add(panelTombol);
        panelBawah.add(labelNotifikasi);

        // susun halaman
        setLayout(layoutUtama);
        add(panelHeader, BorderLayout.NORTH);
        add(scrollTabel, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // jam berjalan, diperbarui tiap 1 detik
        perbaruiJam();
        timerJam = new Timer(1000, e -> perbaruiJam());
        timerJam.start();
    }

    private void perbaruiJam() {
        LocalDateTime sekarang = LocalDateTime.now();
        labelJam.setText(sekarang.format(formatJamLayar));
        labelTanggal.setText(sekarang.format(formatTanggal));
    }

    // READ: ambil data dari database lalu tampilkan di tabel
    public void muatDataTabel() {
        SwingUtilities.invokeLater(() -> {
            try {
                String idTerpilih = null;
                if (tabel.getSelectedRow() >= 0) {
                    idTerpilih = daftarPasien.get(tabel.getSelectedRow()).getIdAntrean();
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
                        p.getSisaWaktuDetik() / 60,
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
            } catch (SQLException e) {
                tampilkanNotifikasi("Error memuat tabel: " + e.getMessage());
            }
        });
    }

    public void tampilkanNotifikasi(String pesan) {
        SwingUtilities.invokeLater(() -> labelNotifikasi.setText(pesan));
    }

    private void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "MediQueue",
                JOptionPane.PLAIN_MESSAGE, iconWarning);
    }

    // ambil pasien dari baris yang dipilih di tabel
    private Pasien pasienTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            tampilkanPesan("Pilih salah satu pasien di tabel terlebih dahulu.");
            return null;
        }
        return daftarPasien.get(baris);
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
            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), "PULANG SEBENTAR",
                    p.getPenaltiNomor(), izinMulai);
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
                menitIzin = (int) Duration.between(LocalTime.parse(p.getWaktuIzinMulai()), LocalTime.now()).toMinutes();
            }
            int menitTerlambat = Math.max(0, menitIzin - p.getBatasToleransiMenit());
            int penaltiBaru = p.hitungPenaltiAntreUlang(menitTerlambat);

            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), "MENUNGGU", penaltiBaru, null);

            p.setPenaltiNomor(penaltiBaru);
            PerhitunganAntrean.hitungEstimasi(p, daftarPasien);
            frame.getPasienDAO().updateEstimasi(p.getIdAntrean(), p.getEstimasiJamPanggil(),
                    p.getSisaWaktuDetik() / 60);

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

    // UPDATE: petugas memanggil pasien MENUNGGU berikutnya (Prioritas lebih dulu)
    private void panggilBerikutnya() {
        Pasien berikut = null;
        for (Pasien p : daftarPasien) {
            if (!p.getStatus().equals("MENUNGGU")) {
                continue;
            }
            boolean prioritas = p instanceof PasienPrioritas;
            if (berikut == null
                    || (prioritas && !(berikut instanceof PasienPrioritas))
                    || (prioritas == (berikut instanceof PasienPrioritas)
                        && p.getWaktuDaftar().compareTo(berikut.getWaktuDaftar()) < 0)) {
                berikut = p;
            }
        }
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
            frame.getPasienDAO().updateStatusPasien(berikut.getIdAntrean(), "DIPANGGIL",
                    berikut.getPenaltiNomor(), null);
            tampilkanNotifikasi("Memanggil " + berikut.getNomorAntrean() + " - " + berikut.getNama()
                    + " ke " + berikut.getDokterNama() + ".");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal memanggil pasien: " + e.getMessage());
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
            frame.getPasienDAO().updateStatusPasien(p.getIdAntrean(), statusBaru, p.getPenaltiNomor(), null);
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
            tampilkanNotifikasi("Antrean " + p.getNomorAntrean() + " dihapus.");
            muatDataTabel();
        } catch (SQLException e) {
            tampilkanNotifikasi("Gagal menghapus pasien: " + e.getMessage());
        }
    }
}

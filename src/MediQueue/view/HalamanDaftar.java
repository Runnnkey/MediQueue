package MediQueue.view;

import javax.swing.*;

import MediQueue.model.Pasien;
import MediQueue.model.PasienBPJS;
import MediQueue.model.PasienPrioritas;
import MediQueue.model.PasienReguler;
import MediQueue.service.PerhitunganAntrean;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HalamanDaftar extends JPanel {

    private GridLayout layoutUtama;
    private GridLayout layoutJudul;
    private GridLayout layoutTengah;
    private GridLayout layoutForm;
    private FlowLayout layoutTombol;

    private JPanel panelJudul;
    private JPanel panelKiri;
    private JPanel panelTengah;
    private JPanel panelKanan;
    private JPanel panelForm;
    private JPanel panelTombol;

    private ImageIcon iconLogo;
    private ImageIcon iconSukses;
    private ImageIcon iconWarning;

    private JLabel labelLogo;
    private JLabel labelJudul;
    private JLabel labelNama;
    private JLabel labelNik;
    private JLabel labelJenis;
    private JLabel labelDokter;
    private JLabel labelJamMulai;
    private JLabel labelJamSelesai;

    private JTextField fieldNama;
    private JTextField fieldNik;
    private JComboBox<String> comboJenis;
    private JTextField fieldDokter;
    private JTextField fieldJamMulai;
    private JTextField fieldJamSelesai;

    private JButton tombolKembali;
    private JButton tombolSimpan;

    private DateTimeFormatter formatJam;

    private MainFrame frame;

    public HalamanDaftar(MainFrame frame) {
        this.frame = frame;

        layoutUtama = new GridLayout(3, 1, 0, 8);
        layoutJudul = new GridLayout(2, 1, 0, 4);
        layoutTengah = new GridLayout(1, 3, 0, 0);
        layoutForm = new GridLayout(6, 2, 8, 8);
        layoutTombol = new FlowLayout(FlowLayout.CENTER, 12, 8);

        panelJudul = new JPanel();
        panelKiri = new JPanel();
        panelTengah = new JPanel();
        panelKanan = new JPanel();
        panelForm = new JPanel();
        panelTombol = new JPanel();

        iconLogo = new ImageIcon("src/assets/logo_mediqueue.png");
        iconSukses = new ImageIcon("src/assets/check.png");
        iconWarning = new ImageIcon("src/assets/warning.png");

        labelLogo = new JLabel(iconLogo);
        labelJudul = new JLabel("Pendaftaran Pasien", SwingConstants.CENTER);
        labelNama = new JLabel("Nama Pasien:");
        labelNik = new JLabel("NIK (16 digit):");
        labelJenis = new JLabel("Jenis Pasien:");
        labelDokter = new JLabel("Dokter:");
        labelJamMulai = new JLabel("Jam Mulai (HH:mm):");
        labelJamSelesai = new JLabel("Jam Selesai (HH:mm):");

        fieldNama = new JTextField();
        fieldNik = new JTextField();
        comboJenis = new JComboBox<String>(new String[]{"Pasien Reguler", "Pasien BPJS", "Pasien Prioritas"});
        fieldDokter = new JTextField();
        fieldJamMulai = new JTextField();
        fieldJamSelesai = new JTextField();

        tombolKembali = new JButton("Kembali");
        tombolSimpan = new JButton("Simpan");

        formatJam = DateTimeFormatter.ofPattern("HH:mm:ss");

        // atur tampilan
        setBackground(Theme.PUTIH);
        panelJudul.setBackground(Theme.PUTIH);
        panelKiri.setBackground(Theme.PUTIH);
        panelTengah.setBackground(Theme.PUTIH);
        panelKanan.setBackground(Theme.PUTIH);
        panelForm.setBackground(Theme.PUTIH);
        panelTombol.setBackground(Theme.PUTIH);

        labelLogo.setHorizontalAlignment(SwingConstants.CENTER);
        labelJudul.setFont(Theme.JUDUL);
        labelJudul.setForeground(Theme.BIRU);

        labelNama.setFont(Theme.SUBJUDUL);
        labelNama.setForeground(Theme.HITAM);
        labelNik.setFont(Theme.SUBJUDUL);
        labelNik.setForeground(Theme.HITAM);
        labelJenis.setFont(Theme.SUBJUDUL);
        labelJenis.setForeground(Theme.HITAM);
        labelDokter.setFont(Theme.SUBJUDUL);
        labelDokter.setForeground(Theme.HITAM);
        labelJamMulai.setFont(Theme.SUBJUDUL);
        labelJamMulai.setForeground(Theme.HITAM);
        labelJamSelesai.setFont(Theme.SUBJUDUL);
        labelJamSelesai.setForeground(Theme.HITAM);

        fieldNama.setFont(Theme.NORMAL);
        fieldNik.setFont(Theme.NORMAL);
        comboJenis.setFont(Theme.NORMAL);
        comboJenis.setBackground(Theme.PUTIH);
        fieldDokter.setFont(Theme.NORMAL);
        fieldJamMulai.setFont(Theme.NORMAL);
        fieldJamSelesai.setFont(Theme.NORMAL);

        tombolKembali.setFont(Theme.TOMBOL);
        tombolKembali.setBackground(Theme.PUTIH);
        tombolKembali.setForeground(Theme.BIRU);

        tombolSimpan.setFont(Theme.TOMBOL);
        tombolSimpan.setBackground(Theme.KUNING);
        tombolSimpan.setForeground(Theme.HITAM);

        // aksi tombol
        tombolKembali.addActionListener(e -> frame.bukaAntrean());
        tombolSimpan.addActionListener(e -> simpanPasien());

        // susun panel judul
        panelJudul.setLayout(layoutJudul);
        panelJudul.add(labelLogo);
        panelJudul.add(labelJudul);

        // susun panel form
        panelForm.setLayout(layoutForm);
        panelForm.add(labelNama);
        panelForm.add(fieldNama);
        panelForm.add(labelNik);
        panelForm.add(fieldNik);
        panelForm.add(labelJenis);
        panelForm.add(comboJenis);
        panelForm.add(labelDokter);
        panelForm.add(fieldDokter);
        panelForm.add(labelJamMulai);
        panelForm.add(fieldJamMulai);
        panelForm.add(labelJamSelesai);
        panelForm.add(fieldJamSelesai);

        panelTengah.setLayout(layoutTengah);
        panelTengah.add(panelKiri);
        panelTengah.add(panelForm);
        panelTengah.add(panelKanan);

        // susun panel tombol
        panelTombol.setLayout(layoutTombol);
        panelTombol.add(tombolKembali);
        panelTombol.add(tombolSimpan);

        // susun halaman
        setLayout(layoutUtama);
        add(panelJudul);
        add(panelTengah);
        add(panelTombol);

        resetForm();
    }

    // CREATE: validasi input lalu simpan pasien baru lewat DAO
    private void simpanPasien() {
        String nama = fieldNama.getText().trim();
        String nik = fieldNik.getText().trim();
        String jenis = (String) comboJenis.getSelectedItem();
        String dokter = fieldDokter.getText().trim();
        String jamMulai = fieldJamMulai.getText().trim();
        String jamSelesai = fieldJamSelesai.getText().trim();

        if (nama.isEmpty() || dokter.isEmpty()) {
            tampilkanPesan("Nama pasien dan dokter wajib diisi.");
            return;
        }
        if (!nik.matches("\\d{16}")) {
            tampilkanPesan("NIK harus berupa 16 digit angka.");
            return;
        }
        String polaJam = "([01]\\d|2[0-3]):[0-5]\\d";
        if (!jamMulai.matches(polaJam) || !jamSelesai.matches(polaJam)) {
            tampilkanPesan("Jam praktik harus berformat HH:mm, contoh 08:00.");
            return;
        }
        if (jamSelesai.compareTo(jamMulai) <= 0) {
            tampilkanPesan("Jam selesai harus setelah jam mulai.");
            return;
        }

        try {
            List<Pasien> semua = frame.getPasienDAO().getAllPasien();

            for (Pasien p : semua) {
                if (p.getNik().equals(nik) && !p.getStatus().equals("SELESAI")) {
                    tampilkanPesan("NIK ini masih punya antrean aktif: " + p.getNomorAntrean() + ".");
                    return;
                }
            }

            String id = buatKode(semua, "P");
            String waktuDaftar = LocalTime.now().format(formatJam);
            Pasien baru;
            // batas toleransi 30 menit, durasi 10 menit/pasien, penalti terlambat 2 nomor
            if (jenis.equals("Pasien BPJS")) {
                baru = new PasienBPJS(id, nama, nik, buatKode(semua, "BPJS"), waktuDaftar, "MENUNGGU",
                        waktuDaftar, 0, 0, null, 30, 10, 2, dokter, jamMulai + ":00", jamSelesai + ":00");
            } else if (jenis.equals("Pasien Prioritas")) {
                baru = new PasienPrioritas(id, nama, nik, buatKode(semua, "PRIO"), waktuDaftar, "MENUNGGU",
                        waktuDaftar, 0, 0, null, 30, 10, 2, dokter, jamMulai + ":00", jamSelesai + ":00");
            } else {
                baru = new PasienReguler(id, nama, nik, buatKode(semua, "REG"), waktuDaftar, "MENUNGGU",
                        waktuDaftar, 0, 0, null, 30, 10, 2, dokter, jamMulai + ":00", jamSelesai + ":00");
            }

            PerhitunganAntrean.hitungEstimasi(baru, semua);
            frame.getPasienDAO().tambahPasien(baru);

            JOptionPane.showMessageDialog(this,
                    "Pasien berhasil didaftarkan.\nNomor antrean: " + baru.getNomorAntrean()
                    + "\nEstimasi dipanggil pukul " + baru.getEstimasiJamPanggil(),
                    "MediQueue", JOptionPane.PLAIN_MESSAGE, iconSukses);
            frame.bukaAntrean();
        } catch (SQLException e) {
            tampilkanPesan("Gagal menyimpan pasien: " + e.getMessage());
        }
    }

    // kode berikutnya, contoh: buatKode(semua, "REG") -> REG-002
    private String buatKode(List<Pasien> semua, String awalan) {
        int terbesar = 0;
        for (Pasien p : semua) {
            String[] kode = {p.getIdAntrean(), p.getNomorAntrean()};
            for (String k : kode) {
                if (k.startsWith(awalan + "-")) {
                    terbesar = Math.max(terbesar, Integer.parseInt(k.substring(awalan.length() + 1)));
                }
            }
        }
        return awalan + "-" + String.format("%03d", terbesar + 1);
    }

    private void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "MediQueue",
                JOptionPane.PLAIN_MESSAGE, iconWarning);
    }

    public void resetForm() {
        fieldNama.setText("");
        fieldNik.setText("");
        comboJenis.setSelectedIndex(0);
        fieldDokter.setText("dr. Budi, Sp.PD");
        fieldJamMulai.setText("08:00");
        fieldJamSelesai.setText("12:00");
    }
}

package antreanrs;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final PasienDAO pasienDAO = new PasienDAO();
    private DefaultTableModel tableModel;
    private JLabel lblNotifikasi;
    private AntreanMonitorThread monitorThread;

    public MainFrame() {
        setTitle("Sistem Manajemen Antrean Rumah Sakit");
        setSize(950, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        muatDataTabel();
        mulaiThread();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        lblNotifikasi = new JLabel("Sistem siap memantau antrean dan estimasi jam panggil.", SwingConstants.CENTER);
        lblNotifikasi.setOpaque(true);
        lblNotifikasi.setBackground(new Color(225, 240, 255));
        lblNotifikasi.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(lblNotifikasi, BorderLayout.NORTH);

        String[] kolom = {
            "ID", "No. Antrean", "Nama", "NIK", "Jenis",
            "Status", "Est. Jam Panggil", "Sisa (Menit)", "Penalti", "Dokter", "Selesai"
        };
        tableModel = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(tableModel);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // TODO: Tambahkan panel form pendaftaran, tombol PULANG SEBENTAR / KEMBALI, dan kontrol petugas
    }

    public void muatDataTabel() {
        SwingUtilities.invokeLater(() -> {
            try {
                List<Pasien> daftar = pasienDAO.getAllPasien();
                tableModel.setRowCount(0);
                for (Pasien p : daftar) {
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
            } catch (SQLException e) {
                tampilkanNotifikasi("Error memuat tabel: " + e.getMessage());
            }
        });
    }

    public void tampilkanNotifikasi(String pesan) {
        SwingUtilities.invokeLater(() -> {
            lblNotifikasi.setText(pesan);
            lblNotifikasi.setBackground(new Color(255, 238, 204));
        });
    }

    private void mulaiThread() {
        monitorThread = new AntreanMonitorThread(pasienDAO, this::tampilkanNotifikasi, this::muatDataTabel);
        monitorThread.start();
    }

    @Override
    public void dispose() {
        if (monitorThread != null) {
            monitorThread.hentikanThread();
        }
        super.dispose();
    }
}
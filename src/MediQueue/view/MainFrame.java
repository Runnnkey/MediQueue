package MediQueue.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

import MediQueue.dao.PasienDAO;
import MediQueue.thread.AntreanMonitorThread;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelUtama;
    private HalamanRs halamanRs;
    private HalamanDaftar halamanDaftar;
    private AntreanMonitorThread monitorThread;
    private PasienDAO pasienDAO;
    private Timer timerJam;
    private JLabel labelJam;
    private JLabel labelTanggal;

    public MainFrame() {
        this(new PasienDAO());
    }

    public MainFrame(PasienDAO pasienDAO) {
        this.pasienDAO = pasienDAO;

        cardLayout = new CardLayout();
        panelUtama = new JPanel();
        panelUtama.setLayout(cardLayout);

        halamanRs = new HalamanRs(this);
        halamanDaftar = new HalamanDaftar(this);

        panelUtama.add(halamanRs, "antrean");
        panelUtama.add(halamanDaftar, "daftar");

        setTitle("MediQueue");
        setSize(1100, 620);
        setResizable(false);
        // Tutup lewat listener supaya thread monitor & timer dihentikan lebih dulu.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Theme.PUTIH);
        akar.add(buatHeader(), BorderLayout.NORTH);
        akar.add(panelUtama, BorderLayout.CENTER);
        setContentPane(akar);

        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (monitorThread != null) {
                    monitorThread.hentikanThread();
                }
                if (timerJam != null) {
                    timerJam.stop();
                }
                dispose();
                System.exit(0);
            }
        });

        halamanRs.muatDataTabel();
        monitorThread = new AntreanMonitorThread(pasienDAO, this::tampilkanNotifikasi, this::muatDataTabel);
        monitorThread.start();
    }

    // Header bersama: identitas aplikasi di kiri, jam di pojok kanan atas.
    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PUTIH);
        header.setBorder(BorderFactory.createEmptyBorder(8, 14, 4, 14));

        JLabel judul = new JLabel("MediQueue");
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setForeground(Theme.BIRU);

        JLabel sub = new JLabel("Sistem Antrean Pasien Rumah Sakit");
        sub.setFont(Theme.NORMAL);
        sub.setForeground(Theme.HITAM);

        JPanel kiri = new JPanel(new GridLayout(2, 1));
        kiri.setOpaque(false);
        kiri.add(judul);
        kiri.add(sub);

        labelJam = new JLabel("", SwingConstants.RIGHT);
        labelJam.setFont(new Font("Arial", Font.BOLD, 18));
        labelJam.setForeground(Theme.BIRU);
        labelTanggal = new JLabel("", SwingConstants.RIGHT);
        labelTanggal.setFont(Theme.NORMAL);
        labelTanggal.setForeground(Theme.HITAM);

        JPanel kanan = new JPanel(new GridLayout(2, 1));
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(240, 44));
        kanan.add(labelJam);
        kanan.add(labelTanggal);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);

        perbaruiJam();
        timerJam = new Timer(1000, e -> perbaruiJam());
        timerJam.start();
        return header;
    }

    private void perbaruiJam() {
        LocalDateTime sekarang = LocalDateTime.now();
        DateTimeFormatter jam = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter tanggal = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy",
                Locale.forLanguageTag("id-ID"));
        labelJam.setText(sekarang.format(jam));
        labelTanggal.setText(sekarang.format(tanggal));
    }

    public PasienDAO getPasienDAO() {
        return pasienDAO;
    }

    public void bukaAntrean() {
        halamanRs.muatDataTabel();
        cardLayout.show(panelUtama, "antrean");
    }

    public void bukaDaftar() {
        halamanDaftar.resetForm();
        cardLayout.show(panelUtama, "daftar");
    }

    // dipakai AntreanMonitorThread
    public void muatDataTabel() {
        halamanRs.muatDataTabel();
    }

    public void tampilkanNotifikasi(String pesan) {
        halamanRs.tampilkanNotifikasi(pesan);
    }

    @Override
    public void dispose() {
        if (monitorThread != null) {
            monitorThread.hentikanThread();
        }
        if (timerJam != null) {
            timerJam.stop();
        }
        super.dispose();
    }
}

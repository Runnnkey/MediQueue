package MediQueue.view;

import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
        setSize(1050, 560);
        setResizable(false);
        // Tutup lewat listener supaya thread monitor dihentikan lebih dulu.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        add(panelUtama);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (monitorThread != null) {
                    monitorThread.hentikanThread();
                }
                dispose();
                System.exit(0);
            }
        });

        halamanRs.muatDataTabel();
        monitorThread = new AntreanMonitorThread(pasienDAO, this::tampilkanNotifikasi, this::muatDataTabel);
        monitorThread.start();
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
        super.dispose();
    }
}

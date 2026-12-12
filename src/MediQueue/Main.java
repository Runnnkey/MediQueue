package MediQueue;

import javax.swing.SwingUtilities;

import MediQueue.view.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
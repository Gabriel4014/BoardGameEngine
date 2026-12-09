package ui;

import javax.swing.SwingUtilities;

public class MainGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BoardGameFrame frame = new BoardGameFrame();
            frame.setVisible(true);
        });
    }
}
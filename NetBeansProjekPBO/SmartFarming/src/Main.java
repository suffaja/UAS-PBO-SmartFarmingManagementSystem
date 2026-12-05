import service.FarmService;
import ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Gunakan Look and Feel sistem operasi
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            FarmService svc = new FarmService("data/pertanian.dat");
            new LoginFrame(svc).setVisible(true);
        });
    }
}

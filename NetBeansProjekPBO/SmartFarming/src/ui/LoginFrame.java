package ui;

import service.FarmService;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private FarmService farmService;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblStatus;

    public LoginFrame(FarmService farmService) {
        this.farmService = farmService;
        setTitle("Smart Farming Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 260);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        // Panel utama dengan padding
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(new Color(34, 85, 34));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Judul
        JLabel lblJudul = new JLabel("🌾 Smart Farming System", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblJudul.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblJudul, gbc);

        JLabel lblSub = new JLabel("Sistem Manajemen Pertanian Cerdas", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(180, 220, 180));
        gbc.gridy = 1;
        panel.add(lblSub, gbc);

        // Username
        gbc.gridy = 2; gbc.gridwidth = 1;
        JLabel lblU = new JLabel("Username:");
        lblU.setForeground(Color.WHITE);
        panel.add(lblU, gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField("petani", 15);
        panel.add(txtUsername, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblP = new JLabel("Password:");
        lblP.setForeground(Color.WHITE);
        panel.add(lblP, gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        txtPassword.setText("1234");
        panel.add(txtPassword, gbc);

        // Tombol Masuk
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton btnMasuk = new JButton("Masuk");
        btnMasuk.setBackground(new Color(76, 153, 0));
        btnMasuk.setForeground(Color.BLACK);
        btnMasuk.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnMasuk.setFocusPainted(false);
        panel.add(btnMasuk, gbc);

        // Label status
        gbc.gridy = 5;
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setForeground(new Color(255, 200, 100));
        panel.add(lblStatus, gbc);

        add(panel);

        // Info login default
        JLabel hint = new JLabel("Default: petani / 1234", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        hint.setForeground(new Color(180, 220, 180));
        gbc.gridy = 6;
        panel.add(hint, gbc);

        // Action
        btnMasuk.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
    }

    private void doLogin() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());
        if (farmService.login(u, p)) {
            dispose();
            new MainFrame(farmService).setVisible(true);
        } else {
            lblStatus.setText("Username atau password salah!");
        }
    }
}

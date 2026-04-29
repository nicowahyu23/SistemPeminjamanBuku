package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.User;
import com.nicowahyu.perpustakaan.service.AuthService;
import com.nicowahyu.perpustakaan.service.KatalogService;
import com.nicowahyu.perpustakaan.service.KeranjangService;
import com.nicowahyu.perpustakaan.service.PeminjamanService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

/**
 * Form login awal aplikasi.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final KatalogService katalogService;
    private final KeranjangService keranjangService;
    private final PeminjamanService peminjamanService;

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame(AuthService authService,
                      KatalogService katalogService,
                      KeranjangService keranjangService,
                      PeminjamanService peminjamanService) {
        super("Login - Sistem Peminjaman Buku");
        this.authService = authService;
        this.katalogService = katalogService;
        this.keranjangService = keranjangService;
        this.peminjamanService = peminjamanService;
        buildUI();
    }

    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(420, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header biru sederhana mirip header sidebar di mockup
        JPanel header = new JPanel();
        header.setBackground(new Color(0x2D7DD2));
        header.setPreferredSize(new Dimension(0, 80));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Sistem Peminjaman Buku");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Silakan login untuk melanjutkan");
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(javax.swing.Box.createVerticalGlue());
        header.add(title);
        header.add(javax.swing.Box.createVerticalStrut(4));
        header.add(subtitle);
        header.add(javax.swing.Box.createVerticalGlue());
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0x28A745));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(e -> doLogin());

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(loginBtn, gbc);

        gbc.gridy = 3;
        JLabel hint = new JLabel(
            "<html><body style='color:#777;font-size:10px;'>"
            + "Akun: <b>admin</b>/admin123, <b>member</b>/member123, <b>nico</b>/nico123"
            + "</body></html>");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(hint, gbc);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(loginBtn);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Username dan password wajib diisi",
                "Login gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Optional<User> user = authService.login(username, password);
        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Username atau password salah",
                "Login gagal", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        dispose();
        MainFrame main = new MainFrame(user.get(),
            katalogService, keranjangService, peminjamanService,
            () -> new LoginFrame(authService, katalogService,
                keranjangService, peminjamanService).setVisible(true));
        main.setVisible(true);
    }
}

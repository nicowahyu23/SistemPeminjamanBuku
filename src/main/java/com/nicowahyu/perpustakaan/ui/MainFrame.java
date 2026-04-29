package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.Role;
import com.nicowahyu.perpustakaan.model.User;
import com.nicowahyu.perpustakaan.service.KatalogService;
import com.nicowahyu.perpustakaan.service.KeranjangService;
import com.nicowahyu.perpustakaan.service.PeminjamanService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Window utama setelah user login. Memuat top bar dengan info user dan
 * tombol logout, plus tab-tab fungsi sesuai role.
 */
public class MainFrame extends JFrame {
    private final User user;
    private final Runnable onLogout;
    private final KeranjangBadgeLabel cartBadge;
    private final KeranjangPanel keranjangPanel;

    public MainFrame(User user,
                     KatalogService katalogService,
                     KeranjangService keranjangService,
                     PeminjamanService peminjamanService,
                     Runnable onLogout) {
        super("Sistem Peminjaman Buku — " + user.getNamaLengkap());
        this.user = user;
        this.onLogout = onLogout;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1100, 640);
        setLocationRelativeTo(null);

        cartBadge = new KeranjangBadgeLabel();
        keranjangPanel = new KeranjangPanel(user, keranjangService,
            peminjamanService, cartBadge::refresh);

        KatalogPanel katalogPanel = new KatalogPanel(katalogService,
            keranjangService.getKeranjang(user), cartBadge::refresh);

        // Riwayat untuk member: refresh katalog ketika kembalikan buku.
        RiwayatPanel riwayatPanel = new RiwayatPanel(user, peminjamanService,
            katalogPanel::reload);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog Buku", katalogPanel);
        tabs.addTab("Keranjang Booking", keranjangPanel);
        tabs.addTab("Riwayat Peminjaman", riwayatPanel);

        RiwayatPanel adminRiwayatPanel = null;
        if (user.getRole() == Role.ADMIN) {
            tabs.addTab("Kelola Buku (Admin)",
                new AdminBukuPanel(katalogService, katalogPanel::reload));
            adminRiwayatPanel = new RiwayatPanel(null, peminjamanService,
                katalogPanel::reload);
            tabs.addTab("Semua Riwayat (Admin)", adminRiwayatPanel);
        }
        final RiwayatPanel adminRiwayatRef = adminRiwayatPanel;

        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected == keranjangPanel) {
                keranjangPanel.reload();
            } else if (selected == riwayatPanel) {
                riwayatPanel.reload();
            } else if (selected == adminRiwayatRef && adminRiwayatRef != null) {
                adminRiwayatRef.reload();
            } else if (selected == katalogPanel) {
                katalogPanel.reload();
            }
        });

        cartBadge.setKeranjang(keranjangService.getKeranjang(user));
        cartBadge.refresh();

        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xF1F3F5));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        JLabel home = navItem("Home", true);
        left.add(home);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(cartBadge);
        right.add(Box.createHorizontalStrut(20));
        JLabel info = new JLabel(user.getNamaLengkap() + " · " + user.getRole());
        info.setForeground(new Color(0x495057));
        right.add(info);
        right.add(Box.createHorizontalStrut(12));
        JButton logout = new JButton("Logout");
        logout.setFocusPainted(false);
        logout.addActionListener(e -> {
            dispose();
            if (onLogout != null) onLogout.run();
        });
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JLabel navItem(String text, boolean active) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 13f));
        l.setForeground(active ? new Color(0x212529) : new Color(0x6C757D));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }

    /**
     * Label "Cart [n]" di top bar yang membaca jumlah item dari keranjang user.
     */
    static class KeranjangBadgeLabel extends JLabel {
        private com.nicowahyu.perpustakaan.model.Keranjang keranjang;

        KeranjangBadgeLabel() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(new Color(0x2D7DD2));
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setPreferredSize(new Dimension(110, 26));
        }

        void setKeranjang(com.nicowahyu.perpustakaan.model.Keranjang keranjang) {
            this.keranjang = keranjang;
        }

        void refresh() {
            int count = keranjang == null ? 0 : keranjang.jumlahItem();
            setText("\uD83D\uDED2 Cart  " + count);
        }
    }
}

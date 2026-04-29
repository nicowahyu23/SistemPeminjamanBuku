package com.nicowahyu.perpustakaan;

import com.nicowahyu.perpustakaan.service.AuthService;
import com.nicowahyu.perpustakaan.service.KatalogService;
import com.nicowahyu.perpustakaan.service.KeranjangService;
import com.nicowahyu.perpustakaan.service.PeminjamanService;
import com.nicowahyu.perpustakaan.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point aplikasi Sistem Peminjaman Buku.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default L&F
        }

        AuthService authService = new AuthService();
        KatalogService katalogService = new KatalogService();
        KeranjangService keranjangService = new KeranjangService();
        PeminjamanService peminjamanService = new PeminjamanService();

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(authService,
                katalogService, keranjangService, peminjamanService);
            login.setVisible(true);
        });
    }
}

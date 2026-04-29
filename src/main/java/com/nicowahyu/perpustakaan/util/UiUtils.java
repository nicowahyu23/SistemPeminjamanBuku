package com.nicowahyu.perpustakaan.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Font;

/**
 * Helper styling Swing supaya tampil konsisten lintas Look &amp; Feel.
 *
 * <p>Beberapa L&amp;F native (mis. Windows) mengabaikan {@code setBackground}
 * pada {@link JButton}, sehingga tombol berwarna tetap kelihatan abu pucat dan
 * teksnya hampir tak terbaca. Method di sini memaksa pakai
 * {@link BasicButtonUI} agar warna BG dan FG benar-benar di-render.
 */
public final class UiUtils {
    private UiUtils() {}

    /** Ubah {@link JButton} jadi tombol "primary" berwarna {@code bg} dengan teks putih bold. */
    public static void primaryButton(JButton b, Color bg) {
        b.setUI(new BasicButtonUI());
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
    }
}

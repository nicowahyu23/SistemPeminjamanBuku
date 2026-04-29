package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.Buku;
import com.nicowahyu.perpustakaan.service.KatalogService;
import com.nicowahyu.perpustakaan.util.RupiahFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel admin untuk CRUD buku di katalog.
 */
public class AdminBukuPanel extends JPanel {
    private final KatalogService katalogService;
    private final Runnable onChanged;
    private final BukuTableModel model = new BukuTableModel();
    private final JTable table = new JTable(model);

    public AdminBukuPanel(KatalogService katalogService, Runnable onChanged) {
        this.katalogService = katalogService;
        this.onChanged = onChanged;

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("\uD83D\uDD27  Kelola Buku (Admin)");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.getTableHeader().setFont(
            table.getTableHeader().getFont().deriveFont(Font.BOLD));
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(right);
        table.getColumnModel().getColumn(6).setCellRenderer(right);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = btn("+ Tambah Buku", new Color(0x28A745));
        addBtn.addActionListener(e -> tambah());
        JButton editBtn = btn("Edit", new Color(0x2D7DD2));
        editBtn.addActionListener(e -> edit());
        JButton hapusBtn = btn("Hapus", new Color(0xDC3545));
        hapusBtn.addActionListener(e -> hapus());
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(hapusBtn);
        add(actions, BorderLayout.SOUTH);

        reload();
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void reload() {
        model.setData(katalogService.semua());
        if (onChanged != null) onChanged.run();
    }

    private void tambah() {
        BukuForm f = new BukuForm(null);
        int ok = JOptionPane.showConfirmDialog(this, f.panel,
            "Tambah Buku", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            BukuInput input = f.read();
            katalogService.tambah(input.judul, input.penulis, input.penerbit,
                input.tahun, input.stok, input.biaya);
            reload();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Input tidak valid", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void edit() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        Buku b = model.getRow(r);
        BukuForm f = new BukuForm(b);
        int ok = JOptionPane.showConfirmDialog(this, f.panel,
            "Edit Buku — " + b.getId(), JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            BukuInput input = f.read();
            b.setJudul(input.judul);
            b.setPenulis(input.penulis);
            b.setPenerbit(input.penerbit);
            b.setTahun(input.tahun);
            b.setStok(input.stok);
            b.setBiayaPerHari(input.biaya);
            reload();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Input tidak valid", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        Buku b = model.getRow(r);
        int ok = JOptionPane.showConfirmDialog(this,
            "Hapus buku '" + b.getJudul() + "'?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            katalogService.hapus(b);
            reload();
        }
    }

    /* ===================== Form & model ===================== */

    private static class BukuInput {
        String judul, penulis, penerbit;
        int tahun, stok;
        long biaya;
    }

    private static class BukuForm {
        final JPanel panel;
        final JTextField judul = new JTextField();
        final JTextField penulis = new JTextField();
        final JTextField penerbit = new JTextField();
        final JTextField tahun = new JTextField();
        final JTextField stok = new JTextField();
        final JTextField biaya = new JTextField();

        BukuForm(Buku source) {
            panel = new JPanel(new GridLayout(0, 2, 6, 6));
            panel.add(new JLabel("Judul:"));     panel.add(judul);
            panel.add(new JLabel("Penulis:"));   panel.add(penulis);
            panel.add(new JLabel("Penerbit:"));  panel.add(penerbit);
            panel.add(new JLabel("Tahun:"));     panel.add(tahun);
            panel.add(new JLabel("Stok:"));      panel.add(stok);
            panel.add(new JLabel("Biaya/Hari:"));panel.add(biaya);
            if (source != null) {
                judul.setText(source.getJudul());
                penulis.setText(source.getPenulis());
                penerbit.setText(source.getPenerbit());
                tahun.setText(String.valueOf(source.getTahun()));
                stok.setText(String.valueOf(source.getStok()));
                biaya.setText(String.valueOf(source.getBiayaPerHari()));
            } else {
                tahun.setText(String.valueOf(java.time.Year.now().getValue()));
                stok.setText("1");
                biaya.setText("1500");
            }
        }

        BukuInput read() {
            BukuInput i = new BukuInput();
            i.judul = judul.getText().trim();
            i.penulis = penulis.getText().trim();
            i.penerbit = penerbit.getText().trim();
            if (i.judul.isEmpty() || i.penulis.isEmpty() || i.penerbit.isEmpty()) {
                throw new IllegalArgumentException("Judul, penulis, penerbit wajib diisi");
            }
            try {
                i.tahun = Integer.parseInt(tahun.getText().trim());
                i.stok = Integer.parseInt(stok.getText().trim());
                i.biaya = Long.parseLong(biaya.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Tahun, stok, biaya harus angka");
            }
            if (i.stok < 0 || i.biaya < 0) {
                throw new IllegalArgumentException("Stok dan biaya tidak boleh negatif");
            }
            return i;
        }
    }

    private static class BukuTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Judul", "Penulis", "Penerbit",
            "Tahun", "Stok", "Biaya/Hari"};
        private List<Buku> data = new ArrayList<>();

        void setData(List<Buku> d) {
            this.data = new ArrayList<>(d);
            fireTableDataChanged();
        }
        Buku getRow(int i) { return data.get(i); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Object getValueAt(int r, int c) {
            Buku b = data.get(r);
            switch (c) {
                case 0: return b.getId();
                case 1: return b.getJudul();
                case 2: return b.getPenulis();
                case 3: return b.getPenerbit();
                case 4: return b.getTahun();
                case 5: return b.getStok();
                case 6: return RupiahFormatter.format(b.getBiayaPerHari());
                default: return "";
            }
        }
    }
}

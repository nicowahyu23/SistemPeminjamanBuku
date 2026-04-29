package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.Buku;
import com.nicowahyu.perpustakaan.model.Keranjang;
import com.nicowahyu.perpustakaan.service.KatalogService;
import com.nicowahyu.perpustakaan.util.RupiahFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JLabel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Panel "Home / Katalog" untuk browse buku dan menambahkannya ke keranjang.
 */
public class KatalogPanel extends JPanel {
    private final KatalogService katalogService;
    private final Keranjang keranjang;
    private final Runnable onKeranjangChanged;
    private final BukuTableModel model = new BukuTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<BukuTableModel> sorter = new TableRowSorter<>(model);

    public KatalogPanel(KatalogService katalogService, Keranjang keranjang,
                        Runnable onKeranjangChanged) {
        this.katalogService = katalogService;
        this.keranjang = keranjang;
        this.onKeranjangChanged = onKeranjangChanged;

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildToolbar() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel title = new JLabel("\uD83D\uDCDA  Katalog Buku");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        p.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.add(new JLabel("Search:"));
        JTextField search = new JTextField(20);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = search.getText().trim();
                if (q.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(javax.swing.RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(q)));
                }
            }
        });
        right.add(search);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(28);
        table.setRowSorter(sorter);
        table.getTableHeader().setFont(
            table.getTableHeader().getFont().deriveFont(Font.BOLD));

        DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
        rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(rightRender);
        table.getColumnModel().getColumn(6).setCellRenderer(rightRender);

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        return new JScrollPane(table);
    }

    private JPanel buildBottom() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("Tambah ke Keranjang");
        add.setBackground(new Color(0x2D7DD2));
        add.setForeground(Color.WHITE);
        add.setFocusPainted(false);
        add.addActionListener(e -> tambahKeKeranjang());
        p.add(add);
        return p;
    }

    private void tambahKeKeranjang() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Pilih buku dulu di tabel.",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Buku buku = model.getRow(table.convertRowIndexToModel(row));
        if (buku.getStok() < 1) {
            JOptionPane.showMessageDialog(this,
                "Stok buku '" + buku.getJudul() + "' habis.",
                "Tidak bisa ditambahkan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (keranjang.berisi(buku)) {
            JOptionPane.showMessageDialog(this,
                "Buku '" + buku.getJudul() + "' sudah ada di keranjang.",
                "Sudah di Keranjang", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String input = JOptionPane.showInputDialog(this,
            "Masa pinjam (hari, 1 - 30) untuk \"" + buku.getJudul() + "\":",
            "1");
        if (input == null) {
            return;
        }
        int hari;
        try {
            hari = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Masa pinjam harus berupa angka.",
                "Input tidak valid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (hari < 1 || hari > 30) {
            JOptionPane.showMessageDialog(this,
                "Masa pinjam harus antara 1 sampai 30 hari.",
                "Input tidak valid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        keranjang.tambah(buku, hari);
        if (onKeranjangChanged != null) {
            onKeranjangChanged.run();
        }
        JOptionPane.showMessageDialog(this,
            "Buku ditambahkan ke keranjang.\nMasa pinjam: " + hari + " hari\n"
                + "Biaya: " + RupiahFormatter.format(buku.getBiayaPerHari() * (long) hari),
            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public void reload() {
        model.setData(katalogService.semua());
    }

    private static class BukuTableModel extends AbstractTableModel {
        private final String[] cols = {
            "ID", "Judul Buku", "Penulis", "Penerbit", "Tahun", "Stok", "Biaya/Hari"
        };
        private List<Buku> data = new ArrayList<>();

        void setData(List<Buku> d) {
            this.data = new ArrayList<>(d);
            fireTableDataChanged();
        }

        Buku getRow(int row) {
            return data.get(row);
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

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

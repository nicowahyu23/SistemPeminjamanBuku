package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.ItemKeranjang;
import com.nicowahyu.perpustakaan.model.Keranjang;
import com.nicowahyu.perpustakaan.model.Peminjaman;
import com.nicowahyu.perpustakaan.model.User;
import com.nicowahyu.perpustakaan.service.KeranjangService;
import com.nicowahyu.perpustakaan.service.NotaService;
import com.nicowahyu.perpustakaan.service.PeminjamanService;
import com.nicowahyu.perpustakaan.util.RupiahFormatter;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.EventObject;

/**
 * Panel keranjang booking. Layout meniru screenshot referensi:
 * sidebar kiri ringkas (No, Judul Buku) + tabel utama (No, Judul, Masa Pinjam,
 * Biaya Denda, Aksi) + tombol Pinjam Sekarang & Kosongkan Keranjang.
 */
public class KeranjangPanel extends JPanel {
    private final User user;
    private final KeranjangService keranjangService;
    private final PeminjamanService peminjamanService;
    private final Runnable onKeranjangChanged;
    private final NotaService notaService = new NotaService();

    private final KeranjangTableModel mainModel = new KeranjangTableModel();
    private final SidebarTableModel sideModel = new SidebarTableModel();
    private final JTable mainTable = new JTable(mainModel);
    private final JTable sideTable = new JTable(sideModel);

    private final JLabel totalLabel = new JLabel(" ");

    public KeranjangPanel(User user, KeranjangService keranjangService,
                          PeminjamanService peminjamanService,
                          Runnable onKeranjangChanged) {
        this.user = user;
        this.keranjangService = keranjangService;
        this.peminjamanService = peminjamanService;
        this.onKeranjangChanged = onKeranjangChanged;

        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);

        reload();
    }

    private JPanel buildSidebar() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setPreferredSize(new Dimension(280, 0));
        wrap.setBorder(BorderFactory.createLineBorder(new Color(0xDEE2E6)));

        JLabel head = new JLabel("\uD83D\uDED2  Keranjang Booking",
            SwingConstants.CENTER);
        head.setOpaque(true);
        head.setBackground(new Color(0x2D7DD2));
        head.setForeground(Color.WHITE);
        head.setFont(head.getFont().deriveFont(Font.BOLD, 14f));
        head.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        wrap.add(head, BorderLayout.NORTH);

        sideTable.setRowHeight(40);
        sideTable.setShowGrid(true);
        sideTable.setGridColor(new Color(0xE9ECEF));
        sideTable.getColumnModel().getColumn(0).setMaxWidth(40);
        sideTable.getTableHeader().setFont(
            sideTable.getTableHeader().getFont().deriveFont(Font.BOLD));
        DefaultTableCellRenderer wrapRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setText("<html><body style='width:200px'>" + escape(String.valueOf(v))
                    + "</body></html>");
                return l;
            }
        };
        sideTable.getColumnModel().getColumn(1).setCellRenderer(wrapRenderer);

        wrap.add(new JScrollPane(sideTable), BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildMain() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createLineBorder(new Color(0xDEE2E6)));

        JLabel head = new JLabel("\uD83D\uDED2  Keranjang Booking");
        head.setOpaque(true);
        head.setBackground(new Color(0xF8F9FA));
        head.setFont(head.getFont().deriveFont(Font.BOLD, 14f));
        head.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        wrap.add(head, BorderLayout.NORTH);

        mainTable.setRowHeight(36);
        mainTable.setShowGrid(true);
        mainTable.setGridColor(new Color(0xE9ECEF));
        mainTable.getTableHeader().setFont(
            mainTable.getTableHeader().getFont().deriveFont(Font.BOLD));
        mainTable.getColumnModel().getColumn(0).setMaxWidth(50);
        mainTable.getColumnModel().getColumn(1).setPreferredWidth(360);
        mainTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        mainTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        mainTable.getColumnModel().getColumn(4).setMaxWidth(70);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        mainTable.getColumnModel().getColumn(2).setCellRenderer(center);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        mainTable.getColumnModel().getColumn(3).setCellRenderer(right);

        DeleteButtonColumn delete = new DeleteButtonColumn();
        mainTable.getColumnModel().getColumn(4).setCellRenderer(delete);
        mainTable.getColumnModel().getColumn(4).setCellEditor(delete);

        wrap.add(new JScrollPane(mainTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));
        footer.add(totalLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton pinjam = new JButton("Pinjam Sekarang");
        pinjam.setBackground(new Color(0x28A745));
        pinjam.setForeground(Color.WHITE);
        pinjam.setFocusPainted(false);
        pinjam.addActionListener(e -> doCheckout());

        JButton kosong = new JButton("Kosongkan Keranjang");
        kosong.setBackground(new Color(0xDC3545));
        kosong.setForeground(Color.WHITE);
        kosong.setFocusPainted(false);
        kosong.addActionListener(e -> doKosongkan());

        actions.add(pinjam);
        actions.add(kosong);
        footer.add(actions, BorderLayout.EAST);

        wrap.add(footer, BorderLayout.SOUTH);
        return wrap;
    }

    public void reload() {
        Keranjang k = keranjangService.getKeranjang(user);
        mainModel.setKeranjang(k);
        sideModel.setKeranjang(k);
        totalLabel.setText("Total Biaya: " + RupiahFormatter.format(k.totalBiaya()));
        if (onKeranjangChanged != null) {
            onKeranjangChanged.run();
        }
    }

    private void doKosongkan() {
        Keranjang k = keranjangService.getKeranjang(user);
        if (k.kosong()) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Yakin ingin mengosongkan seluruh isi keranjang?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            k.kosongkan();
            reload();
        }
    }

    private void doCheckout() {
        Keranjang k = keranjangService.getKeranjang(user);
        if (k.kosong()) {
            JOptionPane.showMessageDialog(this,
                "Keranjang masih kosong.",
                "Tidak bisa pinjam", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("<html><b>Konfirmasi Peminjaman</b><br><br>");
        sb.append("Peminjam: ").append(escape(user.getNamaLengkap())).append("<br>");
        sb.append("Jumlah buku: ").append(k.jumlahItem()).append("<br><br>");
        sb.append("<table border='0' cellpadding='4'>");
        sb.append("<tr><th align='left'>Buku</th><th>Hari</th><th align='right'>Biaya</th></tr>");
        for (ItemKeranjang it : k.getItems()) {
            sb.append("<tr><td>").append(escape(it.getBuku().getJudul())).append("</td>")
              .append("<td align='center'>").append(it.getMasaPinjamHari()).append("</td>")
              .append("<td align='right'>").append(RupiahFormatter.format(it.getTotalBiaya()))
              .append("</td></tr>");
        }
        sb.append("</table><br>Total: <b>")
          .append(RupiahFormatter.format(k.totalBiaya()))
          .append("</b></html>");

        int ok = JOptionPane.showConfirmDialog(this, sb.toString(),
            "Konfirmasi Pinjam", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Peminjaman p = peminjamanService.checkout(user, k);
            reload();
            simpanNotaPdf(p);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanNotaPdf(Peminjaman p) {
        String defaultName = "Nota-" + p.getId() + ".pdf";
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Nota Peminjaman (PDF)");
        chooser.setSelectedFile(new File(defaultName));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(this,
                "Peminjaman berhasil!\nNo. Transaksi: " + p.getId()
                    + "\nTotal: " + RupiahFormatter.format(p.getTotalBiaya())
                    + "\n\n(Nota PDF tidak disimpan.)",
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".pdf")) {
            target = new File(target.getParentFile(), target.getName() + ".pdf");
        }
        try {
            notaService.writeNota(p, target);
            int open = JOptionPane.showConfirmDialog(this,
                "Peminjaman berhasil!\nNo. Transaksi: " + p.getId()
                    + "\nTotal: " + RupiahFormatter.format(p.getTotalBiaya())
                    + "\n\nNota tersimpan di:\n" + target.getAbsolutePath()
                    + "\n\nBuka file sekarang?",
                "Sukses", JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
            if (open == JOptionPane.YES_OPTION && java.awt.Desktop.isDesktopSupported()) {
                try {
                    java.awt.Desktop.getDesktop().open(target);
                } catch (IOException | UnsupportedOperationException ignored) {
                    // Beberapa platform tidak support; abaikan.
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Peminjaman berhasil, tetapi gagal menulis nota PDF:\n"
                    + ex.getMessage(),
                "Sebagian Sukses", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;")
            .replace("<", "&lt;").replace(">", "&gt;");
    }

    /* ===================== Models ===================== */

    private class KeranjangTableModel extends AbstractTableModel {
        private final String[] cols = {"No", "Judul Buku", "Masa Pinjam", "Biaya Denda", "Aksi"};
        private Keranjang keranjang;

        void setKeranjang(Keranjang k) {
            this.keranjang = k;
            fireTableDataChanged();
        }

        @Override public int getRowCount() {
            return keranjang == null ? 0 : keranjang.jumlahItem();
        }

        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 2 || c == 4;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            if (c == 2) return Integer.class;
            return Object.class;
        }

        @Override
        public Object getValueAt(int r, int c) {
            ItemKeranjang it = keranjang.getItems().get(r);
            switch (c) {
                case 0: return r + 1;
                case 1: return it.getBuku().getJudul();
                case 2: return it.getMasaPinjamHari() + " Hari";
                case 3: return RupiahFormatter.format(it.getTotalBiaya());
                case 4: return "";
                default: return "";
            }
        }

        @Override
        public void setValueAt(Object aValue, int r, int c) {
            if (c == 2) {
                int hari = parseHari(aValue);
                if (hari > 0) {
                    keranjang.getItems().get(r).setMasaPinjamHari(hari);
                    SwingUtilities.invokeLater(KeranjangPanel.this::reload);
                }
            }
        }

        private int parseHari(Object v) {
            if (v == null) return -1;
            if (v instanceof Integer) return (Integer) v;
            String s = v.toString().toLowerCase().replace("hari", "").trim();
            try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
        }
    }

    private class SidebarTableModel extends AbstractTableModel {
        private final String[] cols = {"No", "Judul Buku"};
        private Keranjang keranjang;

        void setKeranjang(Keranjang k) {
            this.keranjang = k;
            fireTableDataChanged();
        }

        @Override public int getRowCount() {
            return keranjang == null ? 0 : keranjang.jumlahItem();
        }

        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Object getValueAt(int r, int c) {
            ItemKeranjang it = keranjang.getItems().get(r);
            return c == 0 ? r + 1 : it.getBuku().getJudul();
        }
    }

    /**
     * Editor + renderer kolom "Aksi" yang menampilkan tombol hapus merah.
     */
    private class DeleteButtonColumn extends AbstractCellEditor
            implements TableCellRenderer, TableCellEditor {
        private final JButton renderBtn = makeButton();
        private final JButton editBtn = makeButton();
        private int editingRow = -1;

        DeleteButtonColumn() {
            editBtn.addActionListener(e -> {
                int row = editingRow;
                fireEditingStopped();
                if (row >= 0) {
                    keranjangService.getKeranjang(user).hapus(row);
                    reload();
                }
            });
        }

        private JButton makeButton() {
            JButton b = new JButton("\uD83D\uDDD1");
            b.setBackground(new Color(0xDC3545));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            return b;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean s, boolean f, int r, int c) {
            return renderBtn;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v,
                boolean s, int r, int c) {
            this.editingRow = r;
            return editBtn;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        @Override
        public boolean isCellEditable(EventObject e) {
            return true;
        }
    }
}

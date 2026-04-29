package com.nicowahyu.perpustakaan.ui;

import com.nicowahyu.perpustakaan.model.ItemKeranjang;
import com.nicowahyu.perpustakaan.model.Peminjaman;
import com.nicowahyu.perpustakaan.model.User;
import com.nicowahyu.perpustakaan.service.PeminjamanService;
import com.nicowahyu.perpustakaan.util.RupiahFormatter;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel riwayat peminjaman. Jika {@code user == null} menampilkan semua
 * riwayat (untuk admin); jika tidak, hanya milik user tersebut.
 */
public class RiwayatPanel extends JPanel {
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final User user; // nullable untuk admin "semua"
    private final PeminjamanService peminjamanService;
    private final RiwayatTableModel headerModel = new RiwayatTableModel();
    private final DetailTableModel detailModel = new DetailTableModel();
    private final JTable headerTable = new JTable(headerModel);
    private final JTable detailTable = new JTable(detailModel);
    private final JLabel info = new JLabel(" ");

    public RiwayatPanel(User user, PeminjamanService peminjamanService) {
        this.user = user;
        this.peminjamanService = peminjamanService;

        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel(user == null
            ? "\uD83D\uDCD3  Riwayat Peminjaman (Semua User)"
            : "\uD83D\uDCD3  Riwayat Peminjaman Saya");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        headerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        headerTable.setRowHeight(26);
        headerTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = headerTable.getSelectedRow();
            if (r < 0) {
                detailModel.setItems(java.util.Collections.emptyList());
                info.setText(" ");
                return;
            }
            Peminjaman p = headerModel.getRow(r);
            detailModel.setItems(p.getItems());
            info.setText(String.format(
                "Transaksi %s · Peminjam: %s · Total: %s · Waktu: %s",
                p.getId(),
                p.getPeminjam().getNamaLengkap(),
                RupiahFormatter.format(p.getTotalBiaya()),
                p.getWaktuPinjam().format(FMT)));
        });

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        headerTable.getColumnModel().getColumn(4).setCellRenderer(right);

        detailTable.setRowHeight(26);
        DefaultTableCellRenderer rightDetail = new DefaultTableCellRenderer();
        rightDetail.setHorizontalAlignment(SwingConstants.RIGHT);
        detailTable.getColumnModel().getColumn(2).setCellRenderer(rightDetail);
        detailTable.getColumnModel().getColumn(3).setCellRenderer(rightDetail);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(headerTable),
            new JScrollPane(detailTable));
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        info.setFont(info.getFont().deriveFont(Font.PLAIN, 12f));
        add(info, BorderLayout.SOUTH);

        reload();
    }

    public void reload() {
        List<Peminjaman> data = (user == null)
            ? peminjamanService.riwayatSemua()
            : peminjamanService.riwayatUser(user);
        headerModel.setData(data);
        detailModel.setItems(java.util.Collections.emptyList());
        if (data.isEmpty()) {
            info.setText("Belum ada peminjaman.");
        } else {
            info.setText("Pilih transaksi untuk melihat detail.");
        }
    }

    private static class RiwayatTableModel extends AbstractTableModel {
        private final String[] cols = {"ID Transaksi", "Tanggal", "Peminjam",
            "Jumlah Buku", "Total"};
        private List<Peminjaman> data = new ArrayList<>();

        void setData(List<Peminjaman> d) {
            this.data = new ArrayList<>(d);
            fireTableDataChanged();
        }
        Peminjaman getRow(int i) { return data.get(i); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Object getValueAt(int r, int c) {
            Peminjaman p = data.get(r);
            switch (c) {
                case 0: return p.getId();
                case 1: return p.getWaktuPinjam().format(FMT);
                case 2: return p.getPeminjam().getNamaLengkap();
                case 3: return p.jumlahBuku();
                case 4: return RupiahFormatter.format(p.getTotalBiaya());
                default: return "";
            }
        }
    }

    private static class DetailTableModel extends AbstractTableModel {
        private final String[] cols = {"No", "Judul Buku", "Masa Pinjam", "Biaya"};
        private List<ItemKeranjang> items = new ArrayList<>();

        void setItems(List<ItemKeranjang> d) {
            this.items = new ArrayList<>(d);
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return items.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Object getValueAt(int r, int c) {
            ItemKeranjang it = items.get(r);
            switch (c) {
                case 0: return r + 1;
                case 1: return it.getBuku().getJudul();
                case 2: return it.getMasaPinjamHari() + " Hari";
                case 3: return RupiahFormatter.format(it.getTotalBiaya());
                default: return "";
            }
        }
    }
}

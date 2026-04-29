package com.nicowahyu.perpustakaan.service;

import com.nicowahyu.perpustakaan.model.ItemKeranjang;
import com.nicowahyu.perpustakaan.model.Peminjaman;
import com.nicowahyu.perpustakaan.util.RupiahFormatter;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Generate nota peminjaman berbentuk PDF menggunakan Apache PDFBox.
 */
public class NotaService {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final PDFont FONT_REG =
        new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDFont FONT_BOLD =
        new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDFont FONT_ITALIC =
        new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

    /** Tulis nota peminjaman ke file PDF. */
    public void writeNota(Peminjaman peminjaman, File output) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float pageWidth = page.getMediaBox().getWidth();
            float marginX = 50f;
            float y = page.getMediaBox().getHeight() - 60f;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                // Header
                drawText(cs, FONT_BOLD, 18f, "Perpustakaan Digital", marginX, y);
                y -= 22f;
                drawText(cs, FONT_REG, 10f, "Nota Peminjaman Buku", marginX, y);
                y -= 16f;

                cs.moveTo(marginX, y);
                cs.lineTo(pageWidth - marginX, y);
                cs.stroke();
                y -= 18f;

                // Info transaksi
                y = drawLabelValue(cs, "No. Transaksi",
                    peminjaman.getId(), marginX, y);
                y = drawLabelValue(cs, "Tanggal",
                    peminjaman.getWaktuPinjam().format(FMT), marginX, y);
                y = drawLabelValue(cs, "Peminjam",
                    peminjaman.getPeminjam().getNamaLengkap()
                        + " (" + peminjaman.getPeminjam().getRole() + ")",
                    marginX, y);
                y -= 8f;

                // Header tabel
                float colNo = marginX;
                float colJudul = marginX + 30f;
                float colHari = marginX + 320f;
                float colBiaya = marginX + 400f;
                float colTotal = pageWidth - marginX;

                drawText(cs, FONT_BOLD, 11f, "No", colNo, y);
                drawText(cs, FONT_BOLD, 11f, "Judul Buku", colJudul, y);
                drawTextRight(cs, FONT_BOLD, 11f, "Hari", colHari, y);
                drawTextRight(cs, FONT_BOLD, 11f, "Biaya/Hari", colBiaya, y);
                drawTextRight(cs, FONT_BOLD, 11f, "Total", colTotal, y);
                y -= 6f;
                cs.moveTo(marginX, y);
                cs.lineTo(pageWidth - marginX, y);
                cs.stroke();
                y -= 14f;

                // Baris item
                int no = 1;
                for (ItemKeranjang item : peminjaman.getItems()) {
                    String judul = truncate(item.getBuku().getJudul(), 48);
                    drawText(cs, FONT_REG, 10f, String.valueOf(no), colNo, y);
                    drawText(cs, FONT_REG, 10f, judul, colJudul, y);
                    drawTextRight(cs, FONT_REG, 10f,
                        String.valueOf(item.getMasaPinjamHari()), colHari, y);
                    drawTextRight(cs, FONT_REG, 10f,
                        RupiahFormatter.format(item.getBuku().getBiayaPerHari()),
                        colBiaya, y);
                    drawTextRight(cs, FONT_REG, 10f,
                        RupiahFormatter.format(item.getTotalBiaya()),
                        colTotal, y);
                    y -= 16f;
                    no++;
                }

                y -= 6f;
                cs.moveTo(marginX, y);
                cs.lineTo(pageWidth - marginX, y);
                cs.stroke();
                y -= 18f;

                // Total
                drawTextRight(cs, FONT_BOLD, 12f,
                    "TOTAL: " + RupiahFormatter.format(peminjaman.getTotalBiaya()),
                    colTotal, y);
                y -= 36f;

                // Footer
                drawText(cs, FONT_ITALIC, 9f,
                    "Terima kasih telah meminjam di Perpustakaan Digital.",
                    marginX, y);
                y -= 12f;
                drawText(cs, FONT_ITALIC, 9f,
                    "Mohon kembalikan buku tepat waktu.", marginX, y);
            }

            doc.save(output);
        }
    }

    private static void drawText(PDPageContentStream cs, PDFont font, float size,
                                 String text, float x, float y) throws IOException {
        cs.setFont(font, size);
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private static void drawTextRight(PDPageContentStream cs, PDFont font, float size,
                                      String text, float rightX, float y)
            throws IOException {
        float width = font.getStringWidth(text) / 1000f * size;
        drawText(cs, font, size, text, rightX - width, y);
    }

    private static float drawLabelValue(PDPageContentStream cs, String label,
                                        String value, float x, float y)
            throws IOException {
        drawText(cs, FONT_REG, 11f, label + ": " + value, x, y);
        return y - 14f;
    }

    private static String truncate(String s, int max) {
        if (s.length() <= max) return s;
        return s.substring(0, max - 1) + "…";
    }
}

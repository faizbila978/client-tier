package util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import model.RekapStok;

/**
 * Generator file PDF 1.4 murni (tanpa dependensi library eksternal)
 * untuk mencetak Laporan Rekap Stok formal berukuran A4.
 */
public final class LaporanPdfExporter {

    private static final float PAGE_WIDTH = 595f;
    private static final float PAGE_HEIGHT = 842f;
    private static final float MARGIN_X = 45f;
    private static final float MARGIN_TOP = 45f;
    private static final float MARGIN_BOTTOM = 55f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2); // 505 pt

    private static final float[] COL_WIDTHS = { 30f, 95f, 185f, 65f, 65f, 65f };
    private static final String[] COL_HEADERS = { "No", "Kode Barang", "Nama Produk", "Masuk", "Keluar", "Sisa" };

    private LaporanPdfExporter() {
    }

    public static void exportRekapStok(File outputFile, List<RekapStok> rekapList,
            String dariTanggal, String sampaiTanggal) throws IOException {

        List<StringBuilder> pages = new ArrayList<>();
        StringBuilder currentPage = new StringBuilder();
        pages.add(currentPage);

        float y = PAGE_HEIGHT - MARGIN_TOP;

        // 1. Kop Laporan Formal
        y = drawKopSurat(currentPage, y);

        // 2. Judul & Metadata Laporan
        y = drawReportHeader(currentPage, y, dariTanggal, sampaiTanggal, rekapList);

        // 3. Tabel Rekap Stok
        float rowHeight = 21f;
        y = drawTableHeader(currentPage, y);

        int totalMasuk = 0;
        int totalKeluar = 0;
        int totalSisa = 0;

        for (int i = 0; i < rekapList.size(); i++) {
            RekapStok item = rekapList.get(i);
            totalMasuk += item.getMasuk();
            totalKeluar += item.getKeluar();
            totalSisa += item.getSisa();

            if (y - rowHeight < MARGIN_BOTTOM + 20f) {
                currentPage = new StringBuilder();
                pages.add(currentPage);
                y = PAGE_HEIGHT - MARGIN_TOP;
                y = drawContinuationHeader(currentPage, y, dariTanggal, sampaiTanggal);
                y = drawTableHeader(currentPage, y);
            }

            boolean shaded = (i % 2 == 1);
            y = drawTableRow(currentPage, y, rowHeight, i + 1, item, shaded);
        }

        // Baris Total
        if (y - 24f < MARGIN_BOTTOM + 20f) {
            currentPage = new StringBuilder();
            pages.add(currentPage);
            y = PAGE_HEIGHT - MARGIN_TOP;
            y = drawContinuationHeader(currentPage, y, dariTanggal, sampaiTanggal);
            y = drawTableHeader(currentPage, y);
        }
        y = drawTotalRow(currentPage, y, 24f, totalMasuk, totalKeluar, totalSisa);

        // 4. Footer di setiap halaman
        int totalPages = pages.size();
        for (int p = 0; p < totalPages; p++) {
            drawFooter(pages.get(p), p + 1, totalPages);
        }

        // 6. Rakit file PDF 1.4 valid
        byte[] pdfBytes = buildPdfDocument(pages);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(pdfBytes);
        }
    }

    private static float drawKopSurat(StringBuilder sb, float y) {
        drawCenteredText(sb, "TOKO PERTANIAN DELLTHA TANI", "F2", 16f, PAGE_WIDTH / 2f, y, 0.12f, 0.16f, 0.22f);
        y -= 17f;
        drawCenteredText(sb, "Sistem Manajemen Gudang & Inventaris Sarana Produksi Pertanian",
                "F1", 9.5f, PAGE_WIDTH / 2f, y, 0.35f, 0.38f, 0.42f);
        y -= 13f;

        // Garis kop ganda (tebal + tipis)
        drawLine(sb, MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, 1.8f, 0.17f, 0.24f, 0.31f);
        drawLine(sb, MARGIN_X, y - 3.2f, PAGE_WIDTH - MARGIN_X, y - 3.2f, 0.6f, 0.17f, 0.24f, 0.31f);
        return y - 24f;
    }

    private static float drawReportHeader(StringBuilder sb, float y, String dari, String sampai,
            List<RekapStok> rekapList) {
        drawCenteredText(sb, "LAPORAN REKAP STOK PRODUK", "F2", 13f, PAGE_WIDTH / 2f, y, 0.12f, 0.16f, 0.22f);
        y -= 20f;

        // Kotak metadata laporan
        float boxHeight = 46f;
        float boxBottom = y - boxHeight;
        drawFilledRect(sb, MARGIN_X, boxBottom, CONTENT_WIDTH, boxHeight, 0.97f, 0.98f, 0.99f);
        drawStrokeRect(sb, MARGIN_X, boxBottom, CONTENT_WIDTH, boxHeight, 0.6f, 0.82f, 0.85f, 0.88f);

        String waktuCetak = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        float leftLabelX = MARGIN_X + 12f;
        float leftValX = MARGIN_X + 102f;
        float rightLabelX = MARGIN_X + 290f;
        float rightValX = MARGIN_X + 375f;

        float row1Y = y - 17f;
        float row2Y = y - 34f;

        drawText(sb, "Periode Laporan", "F2", 9f, leftLabelX, row1Y, 0.2f, 0.2f, 0.2f);
        drawText(sb, ": " + dari + " s/d " + sampai, "F1", 9f, leftValX, row1Y, 0.15f, 0.15f, 0.15f);

        drawText(sb, "Tanggal Cetak", "F2", 9f, rightLabelX, row1Y, 0.2f, 0.2f, 0.2f);
        drawText(sb, ": " + waktuCetak, "F1", 9f, rightValX, row1Y, 0.15f, 0.15f, 0.15f);

        drawText(sb, "Jumlah Produk", "F2", 9f, leftLabelX, row2Y, 0.2f, 0.2f, 0.2f);
        drawText(sb, ": " + rekapList.size() + " Item", "F1", 9f, leftValX, row2Y, 0.15f, 0.15f, 0.15f);

        drawText(sb, "Dicetak Oleh", "F2", 9f, rightLabelX, row2Y, 0.2f, 0.2f, 0.2f);
        drawText(sb, ": Admin Delltha Tani", "F1", 9f, rightValX, row2Y, 0.15f, 0.15f, 0.15f);

        return boxBottom - 16f;
    }

    private static float drawContinuationHeader(StringBuilder sb, float y, String dari, String sampai) {
        drawText(sb, "TOKO PERTANIAN DELLTHA TANI - Laporan Rekap Stok (" + dari + " s/d " + sampai + ")",
                "F2", 9.5f, MARGIN_X, y, 0.25f, 0.28f, 0.32f);
        drawLine(sb, MARGIN_X, y - 6f, PAGE_WIDTH - MARGIN_X, y - 6f, 0.6f, 0.75f, 0.78f, 0.82f);
        return y - 18f;
    }

    private static float drawTableHeader(StringBuilder sb, float y) {
        float headerHeight = 25f;
        float bottomY = y - headerHeight;

        drawFilledRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, headerHeight, 0.17f, 0.24f, 0.31f);
        drawStrokeRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, headerHeight, 0.7f, 0.17f, 0.24f, 0.31f);

        float x = MARGIN_X;
        float textY = bottomY + 8.5f;
        for (int c = 0; c < COL_HEADERS.length; c++) {
            float w = COL_WIDTHS[c];
            if (c == 0) {
                drawCenteredText(sb, COL_HEADERS[c], "F2", 9f, x + w / 2f, textY, 1f, 1f, 1f);
            } else if (c >= 3) {
                drawRightText(sb, COL_HEADERS[c], "F2", 9f, x + w - 8f, textY, 1f, 1f, 1f);
            } else {
                drawText(sb, COL_HEADERS[c], "F2", 9f, x + 8f, textY, 1f, 1f, 1f);
            }
            if (c > 0) {
                drawLine(sb, x, bottomY, x, y, 0.4f, 0.32f, 0.39f, 0.46f);
            }
            x += w;
        }

        return bottomY;
    }

    private static float drawTableRow(StringBuilder sb, float y, float rowHeight, int nomor,
            RekapStok item, boolean shaded) {
        float bottomY = y - rowHeight;

        if (shaded) {
            drawFilledRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, rowHeight, 0.97f, 0.98f, 0.99f);
        }
        drawStrokeRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, rowHeight, 0.5f, 0.80f, 0.83f, 0.86f);

        String kode = item.getKodeBarang() != null ? item.getKodeBarang() : "-";
        String nama = truncateText(item.getNamaBarang() != null ? item.getNamaBarang() : "-", 34);

        String[] values = {
                String.valueOf(nomor),
                kode,
                nama,
                item.getMasukFormatted(),
                item.getKeluarFormatted(),
                item.getSisaFormatted()
        };

        float x = MARGIN_X;
        float textY = bottomY + 6.8f;
        for (int c = 0; c < values.length; c++) {
            float w = COL_WIDTHS[c];
            if (c == 0) {
                drawCenteredText(sb, values[c], "F1", 8.8f, x + w / 2f, textY, 0.15f, 0.15f, 0.15f);
            } else if (c >= 3) {
                drawRightText(sb, values[c], "F1", 8.8f, x + w - 8f, textY, 0.15f, 0.15f, 0.15f);
            } else {
                drawText(sb, values[c], "F1", 8.8f, x + 8f, textY, 0.15f, 0.15f, 0.15f);
            }
            if (c > 0) {
                drawLine(sb, x, bottomY, x, y, 0.4f, 0.85f, 0.87f, 0.90f);
            }
            x += w;
        }

        return bottomY;
    }

    private static float drawTotalRow(StringBuilder sb, float y, float rowHeight,
            int totalMasuk, int totalKeluar, int totalSisa) {
        float bottomY = y - rowHeight;

        drawFilledRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, rowHeight, 0.92f, 0.94f, 0.96f);
        drawStrokeRect(sb, MARGIN_X, bottomY, CONTENT_WIDTH, rowHeight, 0.7f, 0.55f, 0.60f, 0.65f);

        float labelSpanWidth = COL_WIDTHS[0] + COL_WIDTHS[1] + COL_WIDTHS[2];
        float textY = bottomY + 8f;

        drawRightText(sb, "TOTAL KESELURUHAN (UNIT/ITEM)", "F2", 8.8f,
                MARGIN_X + labelSpanWidth - 10f, textY, 0.12f, 0.16f, 0.22f);

        float x = MARGIN_X + labelSpanWidth;
        String[] totals = {
                String.valueOf(totalMasuk),
                String.valueOf(totalKeluar),
                String.valueOf(totalSisa)
        };
        for (int i = 0; i < totals.length; i++) {
            float w = COL_WIDTHS[3 + i];
            drawLine(sb, x, bottomY, x, y, 0.5f, 0.70f, 0.74f, 0.78f);
            drawRightText(sb, totals[i], "F2", 9f, x + w - 8f, textY, 0.12f, 0.16f, 0.22f);
            x += w;
        }

        return bottomY;
    }

    private static void drawFooter(StringBuilder sb, int pageNum, int totalPages) {
        float lineY = 40f;
        drawLine(sb, MARGIN_X, lineY, PAGE_WIDTH - MARGIN_X, lineY, 0.5f, 0.78f, 0.80f, 0.83f);
        drawText(sb, "Dokumen ini dihasilkan secara otomatis oleh Sistem Gudang Toko Delltha Tani",
                "F1", 7.8f, MARGIN_X, 27f, 0.48f, 0.50f, 0.54f);
        drawRightText(sb, "Halaman " + pageNum + " dari " + totalPages,
                "F1", 7.8f, PAGE_WIDTH - MARGIN_X, 27f, 0.48f, 0.50f, 0.54f);
    }

    // ==================== Primitive PDF Drawing Helpers ====================

    private static void drawFilledRect(StringBuilder sb, float x, float y, float w, float h,
            float r, float g, float b) {
        sb.append(String.format(Locale.US, "%.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f\n", r, g, b, x, y, w, h));
    }

    private static void drawStrokeRect(StringBuilder sb, float x, float y, float w, float h,
            float lineWidth, float r, float g, float b) {
        sb.append(String.format(Locale.US, "%.2f w %.3f %.3f %.3f RG %.2f %.2f %.2f %.2f re S\n",
                lineWidth, r, g, b, x, y, w, h));
    }

    private static void drawLine(StringBuilder sb, float x1, float y1, float x2, float y2,
            float lineWidth, float r, float g, float b) {
        sb.append(String.format(Locale.US, "%.2f w %.3f %.3f %.3f RG %.2f %.2f m %.2f %.2f l S\n",
                lineWidth, r, g, b, x1, y1, x2, y2));
    }

    private static void drawText(StringBuilder sb, String text, String fontKey, float fontSize,
            float x, float y, float r, float g, float b) {
        sb.append(String.format(Locale.US, "BT /%s %.2f Tf %.3f %.3f %.3f rg 1 0 0 1 %.2f %.2f Tm (%s) Tj ET\n",
                fontKey, fontSize, r, g, b, x, y, escapePdfText(text)));
    }

    private static void drawCenteredText(StringBuilder sb, String text, String fontKey, float fontSize,
            float centerX, float y, float r, float g, float b) {
        float width = estimateTextWidth(text, fontSize, "F2".equals(fontKey));
        drawText(sb, text, fontKey, fontSize, centerX - (width / 2f), y, r, g, b);
    }

    private static void drawRightText(StringBuilder sb, String text, String fontKey, float fontSize,
            float rightX, float y, float r, float g, float b) {
        float width = estimateTextWidth(text, fontSize, "F2".equals(fontKey));
        drawText(sb, text, fontKey, fontSize, rightX - width, y, r, g, b);
    }

    private static float estimateTextWidth(String text, float fontSize, boolean bold) {
        float sum = 0f;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            float factor;
            if (ch == 'i' || ch == 'l' || ch == 'I' || ch == '!' || ch == '.' || ch == ',' || ch == ':' || ch == ';') {
                factor = 0.27f;
            } else if (ch == ' ' || ch == 't' || ch == 'f' || ch == 'r' || ch == 'j' || ch == '(' || ch == ')') {
                factor = 0.33f;
            } else if (ch == 'm' || ch == 'w' || ch == 'M' || ch == 'W') {
                factor = 0.84f;
            } else if (Character.isUpperCase(ch)) {
                factor = 0.67f;
            } else if (Character.isDigit(ch)) {
                factor = 0.56f;
            } else {
                factor = 0.53f;
            }
            sum += factor;
        }
        return sum * fontSize * (bold ? 1.04f : 1.0f);
    }

    private static String truncateText(String text, int maxChars) {
        if (text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars - 3) + "...";
    }

    private static String escapePdfText(String text) {
        StringBuilder out = new StringBuilder(text.length() + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                out.append('\\').append(c);
            } else if (c >= 32 && c <= 126) {
                out.append(c);
            } else {
                out.append(' ');
            }
        }
        return out.toString();
    }

    // ==================== PDF 1.4 Container Builder ====================

    private static byte[] buildPdfDocument(List<StringBuilder> pageContents) throws IOException {
        // Object layout:
        // 1: Catalog
        // 2: Pages
        // 3: Font F1 (Helvetica)
        // 4: Font F2 (Helvetica-Bold)
        // For each page i (0..n-1):
        //   pageObj = 5 + i*2
        //   contentObj = 6 + i*2
        int numPages = pageContents.size();
        int totalObjects = 4 + (numPages * 2);

        List<byte[]> objects = new ArrayList<>(totalObjects);

        // 1: Catalog
        objects.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));

        // 2: Pages
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < numPages; i++) {
            if (i > 0) kids.append(' ');
            kids.append(5 + (i * 2)).append(" 0 R");
        }
        String pagesDict = String.format(Locale.US,
                "<< /Type /Pages /Kids [ %s ] /Count %d >>", kids, numPages);
        objects.add(pagesDict.getBytes(StandardCharsets.ISO_8859_1));

        // 3 & 4: Standard Type1 Fonts (WinAnsiEncoding)
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));

        // Page + Content Stream objects
        for (int i = 0; i < numPages; i++) {
            int contentObjNum = 6 + (i * 2);
            String pageDict = String.format(Locale.US,
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.0f %.0f] "
                            + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                            + "/Contents %d 0 R >>",
                    PAGE_WIDTH, PAGE_HEIGHT, contentObjNum);
            objects.add(pageDict.getBytes(StandardCharsets.ISO_8859_1));

            byte[] streamBytes = pageContents.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
            ByteArrayOutputStream streamObj = new ByteArrayOutputStream();
            streamObj.write(String.format(Locale.US, "<< /Length %d >>\nstream\n", streamBytes.length)
                    .getBytes(StandardCharsets.ISO_8859_1));
            streamObj.write(streamBytes);
            streamObj.write("\nendstream".getBytes(StandardCharsets.ISO_8859_1));
            objects.add(streamObj.toByteArray());
        }

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write("%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n".getBytes(StandardCharsets.ISO_8859_1));

        int[] offsets = new int[totalObjects + 1];
        for (int i = 0; i < totalObjects; i++) {
            int objNum = i + 1;
            offsets[objNum] = pdf.size();
            pdf.write((objNum + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            pdf.write(objects.get(i));
            pdf.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }

        int xrefOffset = pdf.size();
        pdf.write(("xref\n0 " + (totalObjects + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
        pdf.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
        for (int objNum = 1; objNum <= totalObjects; objNum++) {
            pdf.write(String.format(Locale.US, "%010d 00000 n \n", offsets[objNum])
                    .getBytes(StandardCharsets.ISO_8859_1));
        }

        String trailer = String.format(Locale.US,
                "trailer\n<< /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n",
                totalObjects + 1, xrefOffset);
        pdf.write(trailer.getBytes(StandardCharsets.ISO_8859_1));

        return pdf.toByteArray();
    }
}

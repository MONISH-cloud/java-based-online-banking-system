package com.banking.service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.User;
import com.banking.security.AESUtil;
import com.banking.util.Constants;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

public class PdfExportService {

    private static final DeviceRgb DARK_BG    = new DeviceRgb(26, 37, 47);
    private static final DeviceRgb HEADER_BG  = new DeviceRgb(44, 62, 80);
    private static final DeviceRgb BLUE       = new DeviceRgb(41, 128, 185);
    private static final DeviceRgb GREEN      = new DeviceRgb(39, 174, 96);
    private static final DeviceRgb ORANGE     = new DeviceRgb(230, 126, 34);
    private static final DeviceRgb ROW_EVEN   = new DeviceRgb(245, 247, 250);
    private static final DeviceRgb MUTED      = new DeviceRgb(127, 140, 141);
    private static final DeviceRgb LIGHT_BLUE = new DeviceRgb(214, 234, 248);
    private static final DeviceRgb WHITE      = new DeviceRgb(255, 255, 255);
    private static final DeviceRgb BLACK      = new DeviceRgb(0, 0, 0);
    private static final DeviceRgb GRAY_TEXT  = new DeviceRgb(189, 195, 199);

    public String exportTransactionHistory(User user, Account account,
                                           List<Transaction> transactions) throws Exception {

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "statement_" + account.getAccountNumber() + "_" + timestamp + ".pdf";
        String filePath = System.getProperty("user.home")
                + File.separator + "Downloads" + File.separator + fileName;

        PdfWriter   pdfWriter = new PdfWriter(filePath);
        PdfDocument pdfDoc    = new PdfDocument(pdfWriter);
        Document    document  = new Document(pdfDoc);
        document.setMargins(40, 50, 40, 50);

        // ── Top header ──
        Table headerTable = new Table(
                UnitValue.createPercentArray(new float[]{1, 1}))
                .useAllAvailableWidth();

        headerTable.addCell(new Cell()
                .add(new Paragraph("Secure Banking")
                        .setFontSize(22).setBold().setFontColor(WHITE))
                .add(new Paragraph("Official Account Statement")
                        .setFontSize(10).setFontColor(GRAY_TEXT))
                .setBackgroundColor(DARK_BG).setBorder(null).setPadding(18));

        headerTable.addCell(new Cell()
                .add(new Paragraph("Generated")
                        .setFontSize(10).setFontColor(GRAY_TEXT))
                .add(new Paragraph(LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                        .setFontSize(13).setBold().setFontColor(WHITE))
                .add(new Paragraph(LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("hh:mm a")))
                        .setFontSize(10).setFontColor(GRAY_TEXT))
                .setBackgroundColor(DARK_BG).setBorder(null)
                .setPadding(18).setTextAlignment(TextAlignment.RIGHT));

        document.add(headerTable);
        document.add(spacer(10));

        // ── Account info ──
        document.add(new Paragraph("Account Information")
                .setFontSize(13).setBold().setFontColor(BLUE));
        document.add(new LineSeparator(new SolidLine(0.5f)));
        document.add(spacer(6));

        Table infoTable = new Table(
                UnitValue.createPercentArray(new float[]{1, 1, 1, 1}))
                .useAllAvailableWidth();

        addInfoCell(infoTable, "Account Holder", user.getFullName());
        addInfoCell(infoTable, "Email",           user.getEmail());
        addInfoCell(infoTable, "Account Number",  account.getAccountNumber());
        addInfoCell(infoTable, "Account Type",    account.getAccountType());

        document.add(infoTable);
        document.add(spacer(16));

        // ── Transactions ──
        document.add(new Paragraph("Transaction History")
                .setFontSize(13).setBold().setFontColor(BLUE));
        document.add(new LineSeparator(new SolidLine(0.5f)));
        document.add(spacer(6));

        if (transactions.isEmpty()) {
            document.add(new Paragraph("No transactions found for this account.")
                    .setFontSize(11).setFontColor(MUTED));
        } else {
            Table txTable = new Table(
                    UnitValue.createPercentArray(new float[]{2, 1.6f, 1.6f, 3}))
                    .useAllAvailableWidth();

            for (String h : new String[]{"Date & Time", "Type", "Amount (Rs.)", "Description"}) {
                txTable.addHeaderCell(new Cell()
                        .add(new Paragraph(h).setBold().setFontColor(WHITE).setFontSize(11))
                        .setBackgroundColor(HEADER_BG)
                        .setBorder(null).setPadding(10));
            }

            double totalCredit = 0, totalDebit = 0;
            int rowIdx = 0;

            for (Transaction tx : transactions) {
                Color bg = (rowIdx % 2 == 0) ? WHITE : ROW_EVEN;

                String date = tx.getCreatedAt() != null
                        ? tx.getCreatedAt().substring(0, 16).replace("T", " ")
                        : "N/A";
                String type = tx.getTransactionType();
                String desc = tx.getDescription() != null ? tx.getDescription() : "-";

                double amt = 0;
                String amtStr = "N/A";
                try {
                    amt    = Double.parseDouble(
                            AESUtil.decrypt(tx.getEncryptedAmount(), Constants.AES_KEY));
                    amtStr = String.format("%.2f", amt);
                } catch (Exception ignored) {}

                DeviceRgb typeColor = type.equals("DEPOSIT") ? GREEN : ORANGE;

                if (type.equals("DEPOSIT")) totalCredit += amt;
                else totalDebit += amt;

                txTable.addCell(txCell(date,   bg, MUTED,     false));
                txTable.addCell(txCell(type,   bg, typeColor, true));
                txTable.addCell(txCell(amtStr, bg, typeColor, true));
                txTable.addCell(txCell(desc,   bg, BLACK,     false));
                rowIdx++;
            }

            document.add(txTable);
            document.add(spacer(16));

            // ── Summary ──
            Table summary = new Table(
                    UnitValue.createPercentArray(new float[]{1, 1, 1}))
                    .useAllAvailableWidth();

            summary.addCell(summaryCell("Total Transactions",
                    String.valueOf(transactions.size()), BLUE));
            summary.addCell(summaryCell("Total Credits",
                    "Rs. " + String.format("%.2f", totalCredit), GREEN));
            summary.addCell(summaryCell("Total Debits",
                    "Rs. " + String.format("%.2f", totalDebit), ORANGE));
            document.add(summary);
        }

        // ── Footer ──
        document.add(spacer(24));
        document.add(new LineSeparator(new SolidLine(0.5f)));
        document.add(new Paragraph(
                "This is a computer-generated statement and does not require a signature.")
                .setFontSize(9).setFontColor(MUTED)
                .setTextAlignment(TextAlignment.CENTER));

        document.close();
        return filePath;
    }

    private Paragraph spacer(float height) {
        return new Paragraph("").setFontSize(1).setMarginBottom(height);
    }

    private void addInfoCell(Table table, String label, String value) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setFontSize(10).setBold().setFontColor(MUTED))
                .add(new Paragraph(value).setFontSize(11).setFontColor(HEADER_BG))
                .setBackgroundColor(LIGHT_BLUE).setBorder(null).setPadding(10));
    }

    private Cell txCell(String text, Color bg, DeviceRgb color, boolean bold) {
        Paragraph p = new Paragraph(text).setFontSize(10).setFontColor(color);
        if (bold) p.setBold();
        return new Cell().add(p).setBackgroundColor(bg).setBorder(null).setPadding(8);
    }

    private Cell summaryCell(String label, String value, DeviceRgb color) {
        return new Cell()
                .add(new Paragraph(label).setFontSize(10).setFontColor(MUTED))
                .add(new Paragraph(value).setFontSize(15).setBold().setFontColor(color))
                .setBackgroundColor(ROW_EVEN).setBorder(null).setPadding(14)
                .setTextAlignment(TextAlignment.CENTER);
    }
}
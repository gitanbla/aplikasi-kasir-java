/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author Anonim
 */
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

// Class statis sederhana untuk menyimpan detail item yang dibeli
class ReceiptItem {
    public String menuName;
    public int qty;
    public double price;
    public double total;

    public ReceiptItem(String menuName, int qty, double price, double total) {
        this.menuName = menuName;
        this.qty = qty;
        this.price = price;
        this.total = total;
    }
}

public class ReceiptPrinter implements Printable {

    private final String transactionId;
    private final String kasirName;
    private final List<ReceiptItem> items;
    private final double subtotal;
    private final double totalBayar;
    private final double uangDiterima;
    private final double kembalian;
    private final String paymentMethod;
    private static final DecimalFormat RupiahFormat = new DecimalFormat("#,##0");

    public ReceiptPrinter(String transactionId, String kasirName, List<ReceiptItem> items, 
                          double subtotal, double totalBayar, double uangDiterima, 
                          double kembalian, String paymentMethod) {
        this.transactionId = transactionId;
        this.kasirName = kasirName;
        this.items = items;
        this.subtotal = subtotal;
        this.totalBayar = totalBayar;
        this.uangDiterima = uangDiterima;
        this.kembalian = kembalian;
        this.paymentMethod = paymentMethod;
    }

    /**
     * Metode utama untuk memicu dialog cetak.
     */
    public void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        
        // Menampilkan dialog cetak
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(null, "Struk sedang dicetak.", "Cetak Struk", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(null, "Gagal mencetak struk: " + ex.getMessage(), "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Metode Printable yang dipanggil oleh PrinterJob.
     */
    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        // Konfigurasi Printer Thermal (Width kecil)
        int x = 20; // Posisi X awal
        int y = 20; // Posisi Y awal
        int lineHeight = 15;
        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
        
        Font fontRegular = new Font("Monospaced", Font.PLAIN, 9);
        Font fontBold = new Font("Monospaced", Font.BOLD, 10);
        FontMetrics metrics = g2d.getFontMetrics(fontRegular);

        // --- HEADER ---
        g2d.setFont(fontBold.deriveFont(Font.BOLD, 12f));
        g2d.drawString("NASI GORENG NUSANTARA", x + 10, y);
        y += lineHeight + 5;
        g2d.setFont(fontRegular);
        g2d.drawString("Jl. Contoh No. 123, Kota Anda", x, y);
        y += lineHeight;
        g2d.drawString("Telp: 0812-3456-7890", x, y);
        y += lineHeight + 5;
        
        // Garis Pembatas
        g2d.drawString("--------------------------------", x, y);
        y += lineHeight;

        // --- INFO TRANSAKSI ---
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        g2d.drawString("Tgl: " + sdf.format(new Date()), x, y);
        y += lineHeight;
        g2d.drawString("Kasir: " + this.kasirName, x, y);
        y += lineHeight;
        g2d.drawString("Trx ID: " + this.transactionId, x, y);
        y += lineHeight + 5;

        // Garis Pembatas
        g2d.drawString("--------------------------------", x, y);
        y += lineHeight;

        // --- DETAIL ITEM (QTY | MENU | HARGA | TOTAL) ---
        g2d.setFont(fontBold);
        g2d.drawString(String.format("%-3s %-16s %8s %12s", "Qty", "Menu", "Harga", "Total"), x, y);
        y += lineHeight;
        g2d.setFont(fontRegular);
        
        // Loop Items
        for (ReceiptItem item : items) {
            String qty = String.valueOf(item.qty);
            String name = item.menuName;
            String price = RupiahFormat.format(item.price);
            String total = RupiahFormat.format(item.total);
            
            String line = String.format("%-3s %-16s %8s %12s", qty, name, price, total);
            g2d.drawString(line, x, y);
            y += lineHeight;
        }

        y += 5;
        // Garis Pembatas
        g2d.drawString("--------------------------------", x, y);
        y += lineHeight;
        
        // --- RINGKASAN PEMBAYARAN ---
        g2d.setFont(fontBold);
        
        y = drawSummaryLine(g2d, fontBold, x, y, lineHeight, "Subtotal:", RupiahFormat.format(this.subtotal));
        y = drawSummaryLine(g2d, fontBold, x, y, lineHeight, "Total Bayar:", RupiahFormat.format(this.totalBayar));
        
        y += 5;
        g2d.drawString("--------------------------------", x, y);
        y += lineHeight;
        
        g2d.setFont(fontRegular);
        y = drawSummaryLine(g2d, fontRegular, x, y, lineHeight, "Uang Diterima:", RupiahFormat.format(this.uangDiterima));
        y = drawSummaryLine(g2d, fontRegular, x, y, lineHeight, "Kembalian:", RupiahFormat.format(this.kembalian));
        y = drawSummaryLine(g2d, fontRegular, x, y, lineHeight, "Metode Bayar:", this.paymentMethod);
        
        y += lineHeight;
        g2d.drawString("--------------------------------", x, y);
        y += lineHeight;

        // --- FOOTER ---
        g2d.setFont(fontRegular.deriveFont(Font.BOLD, 10f));
        String footer = "TERIMA KASIH ATAS KUNJUNGAN ANDA";
        int width = metrics.stringWidth(footer);
        int center = (int) (pageFormat.getImageableWidth() / 2) - (width / 2) + x;
        g2d.drawString(footer, center, y);
        y += lineHeight;
        
        return PAGE_EXISTS;
    }
    
    // Helper function untuk menggambar baris ringkasan
    private int drawSummaryLine(Graphics2D g2d, Font font, int x, int y, int lineHeight, String label, String value) {
        g2d.setFont(font);
        g2d.drawString(label, x, y);
        
        // Hitung posisi kanan untuk nilai
        FontMetrics fm = g2d.getFontMetrics(font);
        int valueWidth = fm.stringWidth(value);
        int maxX = 250; // Lebar kertas thermal (diasumsikan 250 pixel)
        int valueX = maxX - valueWidth + x; // Posisi X untuk nilai
        
        g2d.drawString(value, valueX, y);
        return y + lineHeight;
    }
}
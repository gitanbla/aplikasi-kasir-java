/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author Admin
 */
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;
import koneksi.koneksi;
import java.util.List;
import java.util.ArrayList;

public class KasirDashboard extends JFrame {

    private int idKasir;
    private JPanel panelMenuContainer;
    private JTable tabelTransaksi;
    private DefaultTableModel modelTransaksi;
    private JLabel lblTotal, lblKembalian;
    private JTextField txtBayar;
    private JComboBox<String> cmbMetode;
    private JButton btnBatal, btnBayar, btnCetak, btnTambah, btnKurang;
    private DecimalFormat df = new DecimalFormat("#,###");

    public KasirDashboard(int idKasir) {
        this.idKasir = idKasir;
        setTitle("Nasi Goreng Nusantara");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // === BACKGROUND ===
        JLabel background = new JLabel(new ImageIcon(
                new ImageIcon(getClass().getResource("/images/background.jpg"))
                        .getImage().getScaledInstance(950, 600, Image.SCALE_SMOOTH)));
        background.setBounds(0, 0, 950, 600);
        setContentPane(background);
        background.setLayout(null);

        // === HEADER ===
        JLabel header = new JLabel("DASHBOARD KASIR", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBounds(0, 10, 950, 40);
        background.add(header);

        // === PANEL MENU ===
        JPanel menuWrapper = new RoundedPanel(25);
        menuWrapper.setBounds(20, 60, 440, 500);
        menuWrapper.setBackground(new Color(255, 255, 255, 180));
        menuWrapper.setLayout(new BorderLayout());
        background.add(menuWrapper);

        JLabel lblMenu = new JLabel("Daftar Menu", SwingConstants.CENTER);
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMenu.setForeground(Color.BLACK);
        lblMenu.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        menuWrapper.add(lblMenu, BorderLayout.NORTH);

        // === PANEL DAFTAR MENU (3 kolom grid) ===
        panelMenuContainer = new JPanel();
        panelMenuContainer.setOpaque(false);
        panelMenuContainer.setLayout(new GridLayout(0, 3, 10, 10)); // 3 kolom, rapet
        JScrollPane scrollMenu = new JScrollPane(panelMenuContainer);
        scrollMenu.setOpaque(false);
        scrollMenu.getViewport().setOpaque(false);
        scrollMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollMenu.getVerticalScrollBar().setUnitIncrement(16);
        scrollMenu.getVerticalScrollBar().setBackground(new Color(181, 101, 29)); // scrollbar coklat
        scrollMenu.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(181, 101, 29);
                this.trackColor = new Color(240, 220, 200);
            }
        });
        scrollMenu.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        menuWrapper.add(scrollMenu, BorderLayout.CENTER);

        // === PANEL PESANAN ===
        JPanel panelPesanan = new RoundedPanel(25);
        panelPesanan.setBounds(470, 60, 440, 500);
        panelPesanan.setBackground(new Color(255, 255, 255, 180));
        panelPesanan.setLayout(null);
        background.add(panelPesanan);

        JLabel lblTrans = new JLabel("Pesanan Saat Ini:");
        lblTrans.setBounds(10, 10, 200, 20);
        panelPesanan.add(lblTrans);

        modelTransaksi = new DefaultTableModel(new String[]{"Nama Menu", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Double.class : Object.class;
            }
        };

        tabelTransaksi = new JTable(modelTransaksi);
        tabelTransaksi.setRowHeight(30);
        JTableHeader headerTable = tabelTransaksi.getTableHeader();
        headerTable.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollTransaksi = new JScrollPane(tabelTransaksi);
        scrollTransaksi.setBounds(10, 35, 420, 200);
        panelPesanan.add(scrollTransaksi);

        // Tombol + dan - untuk ubah jumlah pesanan
        JPanel qtyPanel = new JPanel(new FlowLayout());
        qtyPanel.setBounds(10, 240, 420, 40);
        qtyPanel.setBackground(new Color(255, 255, 255, 0));
        panelPesanan.add(qtyPanel);

        qtyPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 0)); // jarak antar tombol
        qtyPanel.setBackground(new Color(245, 222, 200, 0)); // warna coklat muda biar nyatu
        qtyPanel.setOpaque(true);
        btnKurang = buatTombolCoklat("-");
        btnKurang.setPreferredSize(new Dimension(50, 30));
        btnTambah = buatTombolCoklat("+");
        btnTambah.setPreferredSize(new Dimension(50, 30));
        qtyPanel.add(btnKurang);
        qtyPanel.add(btnTambah);

        // === Label dan tombol pembayaran ===
        JLabel lblTotalText = new JLabel("Total Bayar:");
        lblTotalText.setBounds(10, 300, 100, 25);
        panelPesanan.add(lblTotalText);

        lblTotal = new JLabel("Rp 0");
        lblTotal.setBounds(120, 300, 150, 25);
        panelPesanan.add(lblTotal);

        JLabel lblMetode = new JLabel("Metode Bayar:");
        lblMetode.setBounds(10, 340, 100, 25);
        panelPesanan.add(lblMetode);

        cmbMetode = new JComboBox<>(new String[]{"Cash", "QRIS", "E-Wallet"});
        cmbMetode.setBounds(120, 340, 150, 30);
        cmbMetode.setBackground(new Color(240, 220, 200)); // pastel coklat
        cmbMetode.setForeground(Color.BLACK);
        cmbMetode.setFocusable(false);
        cmbMetode.setBorder(BorderFactory.createLineBorder(new Color(181, 101, 29), 1));
        panelPesanan.add(cmbMetode);

        // 🎨 Tambahkan custom renderer di bawah ini
        Color coklatHover = new Color(181, 101, 29);
        Color backgroundPutih = Color.WHITE;

        cmbMetode.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    label.setBackground(coklatHover);   // warna saat di-hover atau dipilih
                    label.setForeground(Color.WHITE);   // teks putih
                } else {
                    label.setBackground(backgroundPutih); // warna dasar putih
                    label.setForeground(Color.BLACK);     // teks hitam
                }
                label.setOpaque(true);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                return label;
            }
        });

        JLabel lblBayar = new JLabel("Uang Bayar:");
        lblBayar.setBounds(10, 380, 100, 25);
        panelPesanan.add(lblBayar);

        txtBayar = new JTextField();
        txtBayar.setBounds(120, 380, 150, 30);
        panelPesanan.add(txtBayar);

        JLabel lblKembaliText = new JLabel("Kembalian:");
        lblKembaliText.setBounds(10, 420, 100, 25);
        panelPesanan.add(lblKembaliText);

        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setBounds(120, 420, 150, 25);
        panelPesanan.add(lblKembalian);

        btnBatal = buatTombolCoklat("Batalkan Pesanan");
        btnBatal.setBounds(10, 460, 180, 35);
        panelPesanan.add(btnBatal);

        btnBayar = buatTombolCoklat("Bayar");
        btnBayar.setBounds(200, 460, 100, 35);
        panelPesanan.add(btnBayar);

        btnCetak = buatTombolCoklat("Cetak Struk");
        btnCetak.setBounds(310, 460, 120, 35);
        panelPesanan.add(btnCetak);

        // === AKSI ===
        btnBatal.addActionListener(e -> batalkanPesanan());
        btnBayar.addActionListener(e -> {
        prosesBayar(); // Hitung total, cek uang cukup. lblKembalian akan terisi jika sukses.
 
        // Periksa apakah prosesBayar berhasil menghitung kembalian (uang cukup)
        if (!lblKembalian.getText().equals("Rp 0") || Double.parseDouble(txtBayar.getText()) >= getTotalValue()) {
            int transactionId = simpanTransaksi(); // Simpan ke DB

            if (transactionId > 0) {
            // 1. Tampilkan notifikasi
                JOptionPane.showMessageDialog(this, "Transaksi Berhasil!");

                // 2. Cetak Struk
                cetakStrukOtomatis(transactionId);
 
                // 3. Reset UI/Form
                modelTransaksi.setRowCount(0);
                lblTotal.setText("Rp 0");
                lblKembalian.setText("Rp 0");
                txtBayar.setText("");
            }
        }
        });
        btnCetak.addActionListener(e -> cetakStruk());
        btnTambah.addActionListener(e -> ubahJumlah(true));
        btnKurang.addActionListener(e -> ubahJumlah(false));

        // === LOAD MENU ===
        loadMenuBubble();
    }
    
    // ... di dalam class KasirDashboard

// Method ini dipanggil saat tombol "Cetak Struk" di-klik
private void cetakStruk() {
    // 1. Dapatkan ID transaksi dari input user
    String inputId = JOptionPane.showInputDialog(this, 
            "Masukkan ID Transaksi yang ingin dicetak ulang:", 
            "Cetak Struk Ulang", 
            JOptionPane.QUESTION_MESSAGE);

    if (inputId == null || inputId.trim().isEmpty()) {
        return; // User membatalkan atau input kosong
    }

    try {
        int transactionId = Integer.parseInt(inputId.trim());
        // 2. Ambil data transaksi dari DB berdasarkan ID
        StrukData strukData = getTransactionData(transactionId);
        
        if (strukData != null) {
            // 3. Panggil ReceiptPrinter dengan data yang diambil
            ReceiptPrinter printer = new ReceiptPrinter(
                String.valueOf(transactionId), 
                strukData.kasirName,
                strukData.itemsToPrint,
                strukData.totalBayar, // Subtotal
                strukData.totalBayar, // Final Total
                strukData.uangDiterima,
                strukData.kembalian,
                strukData.paymentMethod
            );
            printer.printReceipt();
            JOptionPane.showMessageDialog(this, "Struk untuk ID " + transactionId + " berhasil dicetak (simulasi).");
        } else {
            JOptionPane.showMessageDialog(this, "ID Transaksi tidak ditemukan atau gagal mengambil data.", "Error", JOptionPane.ERROR_MESSAGE);
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "ID Transaksi harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
    }
}

// Data Model sementara untuk menampung data yang diambil dari DB
private class StrukData {
    int transactionId;
    String kasirName;
    List<ReceiptItem> itemsToPrint;
    double totalBayar;
    double uangDiterima;
    double kembalian;
    String paymentMethod;
}

// Method untuk mengambil data transaksi dari database
private StrukData getTransactionData(int transactionId) {
    StrukData data = null;
    Connection conn = null;
    PreparedStatement psTrans = null;
    PreparedStatement psDetail = null;
    ResultSet rsTrans = null;
    ResultSet rsDetail = null;

    try {
        conn = koneksi.getConnection();

        // 1. Ambil data header transaksi
        String sqlTrans = "SELECT t.total_bayar, t.uang_diterima, t.kembalian, t.payment_method, u.fullname " +
                          "FROM transactions t JOIN users u ON t.kasir_id = u.user_id " +
                          "WHERE t.transaction_id = ?";
        psTrans = conn.prepareStatement(sqlTrans);
        psTrans.setInt(1, transactionId);
        rsTrans = psTrans.executeQuery();

        if (rsTrans.next()) {
            data = new StrukData();
            data.transactionId = transactionId;
            data.totalBayar = rsTrans.getDouble("total_bayar");
            data.uangDiterima = rsTrans.getDouble("uang_diterima");
            data.kembalian = rsTrans.getDouble("kembalian");
            data.paymentMethod = rsTrans.getString("payment_method");
            data.kasirName = rsTrans.getString("fullname");
            data.itemsToPrint = new ArrayList<>();

            // 2. Ambil data detail item
            String sqlDetail = "SELECT td.quantity, td.subtotal, m.menu_name, m.price " +
                               "FROM transaction_details td JOIN menu m ON td.menu_id = m.menu_id " +
                               "WHERE td.transaction_id = ?";
            psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, transactionId);
            rsDetail = psDetail.executeQuery();

            while (rsDetail.next()) {
                String namaMenu = rsDetail.getString("menu_name");
                int qty = rsDetail.getInt("quantity");
                double subtotal = rsDetail.getDouble("subtotal");
                double hargaSatuan = rsDetail.getDouble("price");
                data.itemsToPrint.add(new ReceiptItem(namaMenu, qty, hargaSatuan, subtotal));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return null;
    } finally {
        try {
            if (rsDetail != null) rsDetail.close();
            if (psDetail != null) psDetail.close();
            if (rsTrans != null) rsTrans.close();
            if (psTrans != null) psTrans.close();
            if (conn != null) conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    return data;
}
    
    // Method pembantu untuk mendapatkan nilai total dalam bentuk double
private double getTotalValue() {
    double total = 0;
    for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
        total += (double) modelTransaksi.getValueAt(i, 2);
    }
    return total;
}

    private JButton buatTombolCoklat(String teks) {
        JButton tombol = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // warna dasar tombol
                g2.setColor(getModel().isArmed() ? new Color(161, 81, 19)
                        : (getModel().isRollover() ? new Color(171, 91, 24) : new Color(181, 101, 29)));

                // gambar tombol melengkung
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // tulis teks di tengah
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                g2.drawString(getText(), x, y);

                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                // Hilangkan border default
            }
        };

        tombol.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tombol.setFocusPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return tombol;
    }

    private void loadMenuBubble() {
        panelMenuContainer.removeAll();
        try (Connection conn = koneksi.getConnection()) {
            String sql = "SELECT * FROM menu ORDER BY menu_name ASC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String nama = rs.getString("menu_name");
                double harga = rs.getDouble("price");
                String image_path = rs.getString("image_path");

                RoundedPanel bubble = new RoundedPanel(25);
                bubble.setPreferredSize(new Dimension(130, 130));
                bubble.setLayout(new BorderLayout());
                bubble.setCursor(new Cursor(Cursor.HAND_CURSOR));
                bubble.setBackground(new Color(181, 101, 29, 180)); //
                bubble.setBorder(null);

                JLabel bgImage = new JLabel();
                java.net.URL imgURL = getClass().getResource("/" + image_path);
                if (imgURL != null) {
                    bgImage.setIcon(new ImageIcon(new ImageIcon(imgURL).getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH)));
                }
                bubble.add(bgImage, BorderLayout.CENTER);

                JLabel lblText = new JLabel("<html><center><b>" + nama + "</b><br>Rp " + df.format(harga) + "</center></html>", JLabel.CENTER);
                lblText.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblText.setForeground(Color.WHITE);
                lblText.setOpaque(false);
                bubble.add(lblText, BorderLayout.SOUTH);

                bubble.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        tambahPesanan(nama, harga);
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        bubble.setBackground(new Color(200, 150, 100));
                        bubble.setBorder(BorderFactory.createLineBorder(new Color(140, 70, 20), 2));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        bubble.setBackground(new Color(181, 101, 29, 180));
                        bubble.setBorder(null);
                    }

                });

                panelMenuContainer.add(bubble);
            }
            panelMenuContainer.revalidate();
            panelMenuContainer.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat menu: " + e.getMessage());
        }
    }

    private void tambahPesanan(String nama, double harga) {
        for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
            if (modelTransaksi.getValueAt(i, 0).equals(nama)) {
                int qty = (int) modelTransaksi.getValueAt(i, 1) + 1;
                modelTransaksi.setValueAt(qty, i, 1);
                modelTransaksi.setValueAt(harga * qty, i, 2);
                hitungTotal();
                return;
            }
        }
        modelTransaksi.addRow(new Object[]{nama, 1, harga});
        hitungTotal();
    }

    private void ubahJumlah(boolean tambah) {
        int selected = tabelTransaksi.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu di daftar pesanan dulu!");
            return;
        }

        int qty = (int) modelTransaksi.getValueAt(selected, 1);
        double subtotal = (double) modelTransaksi.getValueAt(selected, 2);
        double hargaSatuan = subtotal / qty;

        if (tambah) {
            qty++;
        } else {
            qty--;
        }

        if (qty <= 0) {
            modelTransaksi.removeRow(selected);
        } else {
            modelTransaksi.setValueAt(qty, selected, 1);
            modelTransaksi.setValueAt(hargaSatuan * qty, selected, 2);
        }
        hitungTotal();
    }

    private void batalkanPesanan() {
        int selectedRow = tabelTransaksi.getSelectedRow();
        if (selectedRow != -1) {
            modelTransaksi.removeRow(selectedRow);
            hitungTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin dibatalkan!");
        }
    }

    private void hitungTotal() {
        double total = 0;
        for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
            total += (double) modelTransaksi.getValueAt(i, 2);
        }
        lblTotal.setText("Rp " + df.format(total));
    }

    private void prosesBayar() {
        if (modelTransaksi.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada pesanan!");
            return;
        }
        double total = 0;
        for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
            total += (double) modelTransaksi.getValueAt(i, 2);
        }

        double bayar;
        try {
            bayar = Double.parseDouble(txtBayar.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang dengan benar!");
            return;
        }

        if (bayar < total) {
            JOptionPane.showMessageDialog(this, "Uang tidak cukup!");
            return;
        }

        double kembalian = bayar - total;
        lblKembalian.setText("Rp " + df.format(kembalian));
    }

    private int simpanTransaksi() {
    if (modelTransaksi.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tidak ada pesanan untuk disimpan!");
        return -1;
    }

    double totalBayar = 0;
    for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
        totalBayar += (double) modelTransaksi.getValueAt(i, 2);
    }

    double uangDiterima;
    try {
        uangDiterima = Double.parseDouble(txtBayar.getText());
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Masukkan nominal uang dengan benar!");
        return -1;
    }

    double kembalian = uangDiterima - totalBayar;

    Connection conn = null;
    PreparedStatement psTransaksi = null;
    PreparedStatement psDetail = null;
    ResultSet rs = null;

    try {
        conn = koneksi.getConnection();
        conn.setAutoCommit(false);

        // Simpan header transaksi termasuk payment_method
        String sqlTransaksi = "INSERT INTO transactions (kasir_id, total_bayar, uang_diterima, kembalian, payment_method) VALUES (?, ?, ?, ?, ?)";
        psTransaksi = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
        psTransaksi.setInt(1, this.idKasir);
        psTransaksi.setDouble(2, totalBayar);
        psTransaksi.setDouble(3, uangDiterima);
        psTransaksi.setDouble(4, kembalian);
        psTransaksi.setString(5, cmbMetode.getSelectedItem().toString());
        psTransaksi.executeUpdate();

        rs = psTransaksi.getGeneratedKeys();
        int transactionId = 0;
        if (rs.next()) {
            transactionId = rs.getInt(1);
        } else {
            throw new SQLException("Gagal mendapatkan ID transaksi.");
        }

        // Simpan detail transaksi
        String sqlDetail = "INSERT INTO transaction_details (transaction_id, menu_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
        psDetail = conn.prepareStatement(sqlDetail);

        for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
            String namaMenu = (String) modelTransaksi.getValueAt(i, 0);
            int qty = (int) modelTransaksi.getValueAt(i, 1);
            double subtotal = (double) modelTransaksi.getValueAt(i, 2);

            PreparedStatement psMenu = conn.prepareStatement("SELECT menu_id FROM menu WHERE menu_name = ?");
            psMenu.setString(1, namaMenu);
            ResultSet rsMenu = psMenu.executeQuery();
            int menuId = 0;
            if (rsMenu.next()) {
                menuId = rsMenu.getInt("menu_id");
            }
            rsMenu.close();
            psMenu.close();

            psDetail.setInt(1, transactionId);
            psDetail.setInt(2, menuId);
            psDetail.setInt(3, qty);
            psDetail.setDouble(4, subtotal);
            psDetail.addBatch();
        }
        psDetail.executeBatch();

        conn.commit();
        return transactionId;

    } catch (SQLException e) {
        try {
            if (conn != null) conn.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + e.getMessage());
        return -1;
    } finally {
        try {
            if (rs != null) rs.close();
            if (psTransaksi != null) psTransaksi.close();
            if (psDetail != null) psDetail.close();
            if (conn != null) conn.setAutoCommit(true);
            if (conn != null) conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}


    class RoundedPanel extends JPanel {

        private int radius;

        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
    // Method baru untuk mencetak struk menggunakan ReceiptPrinter
private void cetakStrukOtomatis(int transactionId) {
    if (modelTransaksi.getRowCount() == 0) return;

    double totalBayar = 0;
    List<ReceiptItem> itemsToPrint = new java.util.ArrayList<>();
    
    // Hitung total dan siapkan data item
    for (int i = 0; i < modelTransaksi.getRowCount(); i++) {
        String namaMenu = (String) modelTransaksi.getValueAt(i, 0);
        int qty = (int) modelTransaksi.getValueAt(i, 1);
        double subtotal = (double) modelTransaksi.getValueAt(i, 2);
        
        // Ambil harga satuan (Hanya perkiraan, karena harga satuan tidak disimpan di modelTransaksi)
        double hargaSatuan = subtotal / qty; 
        
        itemsToPrint.add(new ReceiptItem(namaMenu, qty, hargaSatuan, subtotal));
        totalBayar += subtotal;
    }

    // Ambil data pembayaran
    double uangDiterima;
    try {
        uangDiterima = Double.parseDouble(txtBayar.getText());
    } catch (NumberFormatException e) {
        uangDiterima = 0; // Seharusnya sudah dihandle di prosesBayar()
    }
    double kembalian = uangDiterima - totalBayar;
    String kasirName = getKasirName(this.idKasir); // Anda perlu membuat method ini
    String paymentMethod = cmbMetode.getSelectedItem().toString();

    // Panggil fungsi cetak
    ReceiptPrinter printer = new ReceiptPrinter(
        String.valueOf(transactionId), 
        kasirName,
        itemsToPrint,
        totalBayar, // Subtotal (asumsi tidak ada diskon)
        totalBayar, // Total Bayar Final
        uangDiterima,
        kembalian,
        paymentMethod
    );

    printer.printReceipt();
}

// Tambahkan method ini di class KasirDashboard
private String getKasirName(int kasirId) {
    String name = "Kasir " + kasirId;
    try (Connection conn = koneksi.getConnection()) {
        PreparedStatement ps = conn.prepareStatement("SELECT fullname FROM users WHERE user_id = ?");
        ps.setInt(1, kasirId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            name = rs.getString("fullname");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return name;
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KasirDashboard(1).setVisible(true));
    }
}

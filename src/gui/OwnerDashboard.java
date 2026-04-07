/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author Admin
 */
import koneksi.koneksi;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class OwnerDashboard extends JFrame {

    private JTable tabelTransaksi;
    private DefaultTableModel modelTransaksi;
    private JTextField txtSearchDate;
    private JLabel lblBestSeller, lblTotalPemasukan;
    private JButton btnSearch;

    public OwnerDashboard() {
        setTitle("Laporan Penjualan Nasi Goreng Nusantara");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // === BACKGROUND ===
        JLabel background = new JLabel(new ImageIcon(
                new ImageIcon(getClass().getResource("/images/background.jpg"))
                        .getImage().getScaledInstance(950, 600, Image.SCALE_SMOOTH)
        ));
        background.setBounds(0, 0, 950, 600);
        setContentPane(background);
        background.setLayout(null);

        // === HEADER ===
        JLabel header = new JLabel("LAPORAN PENJUALAN", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBounds(0, 10, 950, 40);
        background.add(header);

        // === PANEL TRANSAKSI ===
        RoundedPanel panelTransaksi = new RoundedPanel(25);
        panelTransaksi.setBounds(10, 60, 910, 400); // digeser ke kiri
        panelTransaksi.setBackground(new Color(255, 255, 255, 180));
        panelTransaksi.setLayout(null);
        background.add(panelTransaksi);

        JLabel lblTanggal = new JLabel("Cari Tanggal (yyyy-mm-dd):");
        lblTanggal.setBounds(20, 10, 180, 25);
        panelTransaksi.add(lblTanggal);

        txtSearchDate = new JTextField();
        txtSearchDate.setBounds(200, 10, 120, 25);
        panelTransaksi.add(txtSearchDate);

        // === TOMBOL CARI (melengkung, coklat, font putih) ===
        btnSearch = new RoundedButton("Cari");
        btnSearch.setBounds(330, 10, 80, 25);
        btnSearch.setBackground(new Color(181, 101, 29)); // coklat
        btnSearch.setForeground(Color.WHITE); // font putih
        btnSearch.setFocusPainted(false);
        btnSearch.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // warna latar tombol
                g2.setColor(c.getBackground());
                // bikin bentuk rounded rectangle (melengkung)
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 15, 15);

                // warna teks
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String text = ((AbstractButton) c).getText();
                int x = (c.getWidth() - fm.stringWidth(text)) / 2;
                int y = (c.getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(text, x, y);

                g2.dispose();
            }
        });

        Color brown = new Color(181, 101, 29);
        Color lightBrown = new Color(153, 102, 51);

        btnSearch.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnSearch.setBackground(lightBrown); // warna lebih terang
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnSearch.setBackground(brown); // kembali ke warna awal
            }
        });

        panelTransaksi.add(btnSearch);

        // === TABEL TRANSAKSI (transparan) ===
        modelTransaksi = new DefaultTableModel(new String[]{
            "ID Transaksi", "Tanggal", "Kasir", "Menu Terjual", "Qty",
            "Total Bayar", "Uang Diterima", "Kembalian", "Metode Bayar"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelTransaksi = new JTable(modelTransaksi);
        tabelTransaksi.setRowHeight(30);
        tabelTransaksi.setOpaque(false);
        ((DefaultTableCellRenderer) tabelTransaksi.getDefaultRenderer(Object.class)).setOpaque(false);

        JScrollPane scroll = new JScrollPane(tabelTransaksi);
        scroll.setBounds(20, 50, 870, 330);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        // === Ubah warna scrollbar jadi coklat ===
        JScrollBar vertical = scroll.getVerticalScrollBar();
        vertical.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(181, 101, 29); // coklat
                this.trackColor = new Color(200, 170, 130);
            }
        });

        panelTransaksi.add(scroll);

        // === PANEL BEST SELLER ===
        RoundedPanel panelBestSeller = new RoundedPanel(25);
        panelBestSeller.setBounds(10, 470, 910, 100);
        panelBestSeller.setBackground(new Color(255, 255, 255, 180));
        panelBestSeller.setLayout(null);
        background.add(panelBestSeller);

        JLabel lblTotalLabel = new JLabel("Total Pemasukan Hari Ini:");
        lblTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalLabel.setBounds(20, 10, 250, 25);
        panelBestSeller.add(lblTotalLabel);

        lblTotalPemasukan = new JLabel("Rp 0");
        lblTotalPemasukan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTotalPemasukan.setBounds(270, 10, 300, 25);
        panelBestSeller.add(lblTotalPemasukan);

        JLabel lblTitleBest = new JLabel("Menu Best Seller Hari Ini:");
        lblTitleBest.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitleBest.setBounds(20, 40, 250, 25);
        panelBestSeller.add(lblTitleBest);

        lblBestSeller = new JLabel("-");
        lblBestSeller.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBestSeller.setBounds(270, 40, 870, 25);
        panelBestSeller.add(lblBestSeller);

        // === LOAD DATA ===
        loadTransaksi(null);
        loadBestSeller();
        loadTotalPemasukan();

        btnSearch.addActionListener(e -> {
            String tanggal = txtSearchDate.getText().trim();
            if (!tanggal.isEmpty()) {
                loadTransaksi(tanggal);
            } else {
                loadTransaksi(null);
            }
        });
    }

    private void loadTransaksi(String tanggal) {
        modelTransaksi.setRowCount(0);
        String sql = "SELECT t.transaction_id, t.tanggal, u.username AS kasir, m.menu_name, d.quantity, "
                + "t.total_bayar, t.uang_diterima, t.kembalian, t.payment_method "
                + "FROM transactions t "
                + "JOIN transaction_details d ON t.transaction_id = d.transaction_id "
                + "JOIN menu m ON d.menu_id = m.menu_id "
                + "LEFT JOIN users u ON t.kasir_id = u.user_id ";
        if (tanggal != null && !tanggal.isEmpty()) {
            sql += "WHERE DATE(t.tanggal)=? ";
        }
        sql += "ORDER BY t.transaction_id ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (tanggal != null && !tanggal.isEmpty()) {
                try {
                    ps.setDate(1, java.sql.Date.valueOf(tanggal));
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(this, "Format tanggal salah (yyyy-mm-dd)");
                    return;
                }
            }
            ResultSet rs = ps.executeQuery();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            while (rs.next()) {
                modelTransaksi.addRow(new Object[]{
                    rs.getInt("transaction_id"),
                    sdf.format(rs.getTimestamp("tanggal")),
                    rs.getString("kasir"),
                    rs.getString("menu_name"),
                    rs.getInt("quantity"),
                    "Rp " + rs.getDouble("total_bayar"),
                    "Rp " + rs.getDouble("uang_diterima"),
                    "Rp " + rs.getDouble("kembalian"),
                    rs.getString("payment_method")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi: " + e.getMessage());
        }
    }

    private void loadBestSeller() {
        String sql = "SELECT m.menu_name, SUM(d.quantity) as total_sold "
                + "FROM transaction_details d "
                + "JOIN transactions t ON d.transaction_id = t.transaction_id "
                + "JOIN menu m ON d.menu_id = m.menu_id "
                + "WHERE DATE(t.tanggal) = CURRENT_DATE "
                + "GROUP BY m.menu_name ORDER BY total_sold DESC LIMIT 1";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                lblBestSeller.setText(rs.getString("menu_name") + " (" + rs.getInt("total_sold") + " pcs)");
            } else {
                lblBestSeller.setText("-");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat best seller: " + e.getMessage());
        }
    }

    private void loadTotalPemasukan() {
        String sql = "SELECT SUM(total_bayar) AS total FROM transactions WHERE DATE(tanggal)=CURRENT_DATE";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                lblTotalPemasukan.setText("Rp " + String.format("%,.0f", total));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghitung total pemasukan: " + e.getMessage());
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OwnerDashboard().setVisible(true));
    }
}

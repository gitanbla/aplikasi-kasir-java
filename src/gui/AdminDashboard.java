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
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;

// ============ CLASS UTAMA =============
public class AdminDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public AdminDashboard() {
        setTitle("Dashboard Admin - Nasi Goreng Nusantara");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // === LOAD & BLUR BACKGROUND ===
        Image blurredBackground = getBlurredImage("src/images/background.jpg");
        JLabel background;

        if (blurredBackground != null) {
            background = new JLabel(new ImageIcon(blurredBackground));
        } else {
            // fallback jika gagal load gambar
            background = new JLabel();
            background.setOpaque(true);
            background.setBackground(new Color(50, 30, 10)); // warna coklat gelap
        }

        // Set background jadi konten utama
        setContentPane(background);
        background.setLayout(null);

        // === PANEL UTAMA ===
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBounds(0, 0, 950, 600);
        mainPanel.setOpaque(false);
        background.add(mainPanel);

        // === TAMBAH PANEL KE CARDLAYOUT ===
        JPanel panelHome = createHomePanel();
        JPanel panelEditMenu = createEditMenuPanel();
        JPanel panelAddEmployee = createAddEmployeePanel();

        mainPanel.add(panelHome, "home");
        mainPanel.add(panelEditMenu, "edit_menu");
        mainPanel.add(panelAddEmployee, "add_employee");

        cardLayout.show(mainPanel, "home");
    }

    // ====== METHOD UNTUK BLUR BACKGROUND ======
    private Image getBlurredImage(String path) {
        try {
            java.io.File file = new java.io.File(path);
            if (!file.exists()) {
                System.out.println("⚠️ File background tidak ditemukan: " + file.getAbsolutePath());
                return null;
            }

            BufferedImage original = javax.imageio.ImageIO.read(file);

            Image scaled = original.getScaledInstance(950, 600, Image.SCALE_SMOOTH);
            BufferedImage resized = new BufferedImage(950, 600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = resized.createGraphics();
            g2.drawImage(scaled, 0, 0, null);
            g2.dispose();

            float[] blurKernel = {
                1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f,
                1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f,
                1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f,
                1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f,
                1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f, 1f / 25f
            };

            BufferedImageOp op = new ConvolveOp(new Kernel(5, 5, blurKernel));
            return op.filter(op.filter(resized, null), null); // double pass = lebih blur

        } catch (IOException e) {
            return null;
        }
    }

    // ========== PANEL HOME ==========
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 60, 950, 40);
        panel.add(title);

        RoundedButton btnEditMenu = new RoundedButton("Edit Menu");
        btnEditMenu.setBounds(375, 200, 200, 45);
        panel.add(btnEditMenu);

        RoundedButton btnAddEmployee = new RoundedButton("Daftarkan Karyawan");
        btnAddEmployee.setBounds(375, 280, 200, 45);
        panel.add(btnAddEmployee);

        btnEditMenu.addActionListener(e -> cardLayout.show(mainPanel, "edit_menu"));
        btnAddEmployee.addActionListener(e -> cardLayout.show(mainPanel, "add_employee"));

        return panel;
    }

    // ========== PANEL EDIT MENU ==========
    private JPanel createEditMenuPanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("Kelola Menu Restoran", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 20, 950, 30);
        panel.add(title);

        RoundedPanel container = new RoundedPanel(40);
        container.setBounds(100, 70, 750, 420);
        container.setLayout(null);
        panel.add(container);

        // ==== MODEL TABEL TANPA KOLOM GAMBAR ====
        DefaultTableModel modelMenu = new DefaultTableModel(
                new String[]{"ID", "Nama Menu", "Harga"}, 0
        );

        JTable tabelMenu = new JTable(modelMenu);
        tabelMenu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabelMenu.setForeground(new Color(50, 30, 20));
        tabelMenu.setRowHeight(28);
        tabelMenu.setOpaque(false);
        ((DefaultTableCellRenderer) tabelMenu.getDefaultRenderer(Object.class)).setOpaque(false);

        // ===== RENDERER BARIS ZEBRA =====
        tabelMenu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(255, 248, 240, 180));
                    } else {
                        c.setBackground(new Color(240, 230, 210, 180));
                    }
                } else {
                    c.setBackground(new Color(180, 120, 60, 200));
                }
                return c;
            }
        });

        // ===== HEADER TABEL =====
        JTableHeader header = tabelMenu.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(Color.WHITE);
        header.setBackground(new Color(181, 101, 29));
        header.setOpaque(true);

        // ===== SCROLL PANE =====
        JScrollPane scroll = new JScrollPane(tabelMenu);
        scroll.setBounds(40, 40, 670, 250);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new CustomScrollBarUI());
        container.add(scroll);

        // ===== BUTTONS =====
        RoundedButton btnTambah = new RoundedButton("Tambah");
        RoundedButton btnEdit = new RoundedButton("Edit");
        RoundedButton btnHapus = new RoundedButton("Hapus");
        RoundedButton btnKembali = new RoundedButton("Kembali");

        btnTambah.setBounds(100, 320, 120, 40);
        btnEdit.setBounds(250, 320, 120, 40);
        btnHapus.setBounds(400, 320, 120, 40);
        btnKembali.setBounds(550, 320, 120, 40);

        container.add(btnTambah);
        container.add(btnEdit);
        container.add(btnHapus);
        container.add(btnKembali);

        loadMenu(modelMenu); // load menu dari DB

        // ===== ACTION LISTENERS =====
        btnTambah.addActionListener(e -> {
            JTextField namaField = new JTextField();
            JTextField hargaField = new JTextField();
            JTextField gambarField = new JTextField();

            Object[] message = {
                "Nama Menu:", namaField,
                "Harga Menu:", hargaField,
                "Path Gambar:", gambarField
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Tambah Menu", JOptionPane.OK_CANCEL_OPTION);
            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String nama = namaField.getText().trim();
            String hargaStr = hargaField.getText().trim();
            String gambar = gambarField.getText().trim();

            if (nama.isEmpty() || hargaStr.isEmpty() || gambar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lengkapi semua field!");
                return;
            }

            try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO menu(menu_name, price, image_path) VALUES (?, ?, ?)")) {

                ps.setString(1, nama);
                ps.setDouble(2, Double.parseDouble(hargaStr));
                ps.setString(3, gambar); // simpan path gambar tapi tidak tampil di tabel
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan!");
                loadMenu(modelMenu);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah menu: " + ex.getMessage());
            }
        });

        btnEdit.addActionListener(e -> {
            int row = tabelMenu.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu yang ingin diedit!");
                return;
            }

            int id = Integer.parseInt(modelMenu.getValueAt(row, 0).toString());

            // Ambil path gambar dari DB agar bisa diedit
            String gambar = "";
            try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT image_path FROM menu WHERE menu_id=?")) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    gambar = rs.getString("image_path");
                }
            } catch (SQLException ex) {
                gambar = "";
            }

            JTextField namaField = new JTextField(modelMenu.getValueAt(row, 1).toString());
            JTextField hargaField = new JTextField(modelMenu.getValueAt(row, 2).toString().replace("Rp ", ""));
            JTextField gambarField = new JTextField(gambar);

            Object[] message = {
                "Nama Menu:", namaField,
                "Harga Menu:", hargaField,
                "Path Gambar:", gambarField
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Edit Menu", JOptionPane.OK_CANCEL_OPTION);
            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String nama = namaField.getText().trim();
            String hargaStr = hargaField.getText().trim();
            gambar = gambarField.getText().trim();

            if (nama.isEmpty() || hargaStr.isEmpty() || gambar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lengkapi semua field!");
                return;
            }

            try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE menu SET menu_name=?, price=?, image_path=? WHERE menu_id=?")) {

                ps.setString(1, nama);
                ps.setDouble(2, Double.parseDouble(hargaStr));
                ps.setString(3, gambar);
                ps.setInt(4, id);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Menu berhasil diperbarui!");
                loadMenu(modelMenu);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal edit menu: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tabelMenu.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dihapus!");
                return;
            }

            int id = Integer.parseInt(modelMenu.getValueAt(row, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE menu_id=?")) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!");
                    loadMenu(modelMenu);
                } else {
                    JOptionPane.showMessageDialog(this, "Menu gagal dihapus!");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus menu: " + ex.getMessage());
            }
        });

        btnKembali.addActionListener(e -> cardLayout.show(mainPanel, "home"));

        return panel;
    }

    // ========== PANEL DAFTARKAN KARYAWAN ==========
    private JPanel createAddEmployeePanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel title = new JLabel("Daftarkan Karyawan Baru", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 60, 950, 30);
        panel.add(title);

        // Container rounded
        RoundedPanel container = new RoundedPanel(40);
        container.setBounds(280, 120, 380, 320);
        container.setLayout(null);
        panel.add(container);

        // === Field Input ===
        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(40, 40, 100, 30);
        container.add(lblUser);

        JTextField txtUser = new JTextField();
        txtUser.setBounds(140, 40, 200, 30);
        container.add(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(40, 90, 100, 30);
        container.add(lblPass);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(140, 90, 200, 30);
        container.add(txtPass);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(40, 140, 100, 30);
        container.add(lblRole);

        JComboBox<String> cmbRole = new JComboBox<>();
        cmbRole.setBounds(140, 140, 200, 30);
        container.add(cmbRole);

// 1️⃣ Load role dari database
        loadRoles(cmbRole);

// 2️⃣ Pasang custom renderer untuk warna hover coklat
        cmbRole.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected,
                    boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                // Warna teks default
                setForeground(new Color(181, 101, 29));

                // Warna saat hover / dipilih
                if (isSelected) {
                    c.setBackground(new Color(130, 90, 50)); // coklat saat hover/disorot
                    setForeground(Color.WHITE);               // teks putih agar kontras
                } else {
                    c.setBackground(new Color(255, 248, 240)); // background default krem
                }

                return c;
            }
        });

        // === Tombol kiri-kanan di bawah ===
        int panelWidth = 380; // lebar container
        int buttonWidth = 140;
        int buttonHeight = 40;
        int bottomY = 260; // posisi vertikal tombol

        RoundedButton btnSimpan = new RoundedButton("Simpan");
        RoundedButton btnKembali = new RoundedButton("Kembali");

        btnSimpan.setBounds(30, bottomY, buttonWidth, buttonHeight); // kiri
        btnKembali.setBounds(panelWidth - buttonWidth - 30, bottomY, buttonWidth, buttonHeight); // kanan

        container.add(btnSimpan);
        container.add(btnKembali);

        // === Action Listener Tombol ===
        btnSimpan.addActionListener(e -> {
            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());
            String role = (String) cmbRole.getSelectedItem();

            if (user.isEmpty() || pass.isEmpty() || role == null) {
                JOptionPane.showMessageDialog(this, "Lengkapi semua field!");
                return;
            }

            simpanKaryawan(user, pass, role);
            txtUser.setText("");
            txtPass.setText("");
        });

        btnKembali.addActionListener(e -> cardLayout.show(mainPanel, "home"));

        return panel;
    }

    // ========== DATABASE HANDLER ==========
    private void loadMenu(DefaultTableModel model) {
        model.setRowCount(0);
        String sql = "SELECT menu_id, menu_name, price FROM menu";
        try (Connection conn = koneksi.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("menu_id"),
                    rs.getString("menu_name"),
                    "Rp " + rs.getDouble("price")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat menu: " + e.getMessage());
        }
    }

    private void tambahMenu(DefaultTableModel model) {
        String nama = JOptionPane.showInputDialog("Nama menu:");
        String hargaStr = JOptionPane.showInputDialog("Harga menu:");
        if (nama == null || hargaStr == null) {
            return;
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO menu(menu_name, price) VALUES (?, ?)")) {
            ps.setString(1, nama);
            ps.setDouble(2, Double.parseDouble(hargaStr));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan!");
            loadMenu(model);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal tambah menu: " + e.getMessage());
        }
    }

    private void editMenu(DefaultTableModel model, JTable tabel) {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin diedit!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String nama = JOptionPane.showInputDialog("Nama baru:", model.getValueAt(row, 1));
        String hargaStr = JOptionPane.showInputDialog("Harga baru:", model.getValueAt(row, 2).toString().replace("Rp ", ""));
        if (nama == null || hargaStr == null) {
            return;
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE menu SET menu_name=?, price=? WHERE menu_id=?")) {
            ps.setString(1, nama);
            ps.setDouble(2, Double.parseDouble(hargaStr));
            ps.setInt(3, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Menu berhasil diperbarui!");
            loadMenu(model);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit menu: " + e.getMessage());
        }
    }

    private void hapusMenu(DefaultTableModel model, JTable tabel) {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dihapus!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE menu_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!");
            loadMenu(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus menu: " + e.getMessage());
        }
    }

    private void simpanKaryawan(String user, String pass, String role) {
        String sql = "INSERT INTO users (username, password, fullname, role_id) "
                + "VALUES (?, ?, ?, (SELECT role_id FROM roles WHERE role_name=?))";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, pass);
            ps.setString(3, user);
            ps.setString(4, role);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Karyawan berhasil ditambahkan!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah karyawan: " + e.getMessage());
        }
    }

    private void loadRoles(JComboBox<String> cmbRole) {
        try (Connection conn = koneksi.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT role_name FROM roles")) {
            while (rs.next()) {
                cmbRole.addItem(rs.getString("role_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat role: " + e.getMessage());
        }
    }

    // ========== KOMPONEN CUSTOM ==========
    public class RoundedButton extends JButton {

        private int radius = 25;

        public RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setBackground(new Color(200, 160, 120));
            setFont(new Font("Segoe UI", Font.BOLD, 16)); // font normal, tidak bold
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Warna tombol (lebih terang saat hover)
            Color baseColor = getBackground();
            if (getModel().isRollover()) {
                baseColor = baseColor.brighter();
            }

            // Gambar tombol utama
            g2.setColor(baseColor);
            g2.fillRoundRect(0, 0, width, height, radius, radius);

            // Teks tombol
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int textX = (width - fm.stringWidth(getText())) / 2;
            int textY = (height + fm.getAscent()) / 2 - 4;
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }

        @Override
        public boolean contains(int x, int y) {
            int width = getWidth();
            int height = getHeight();
            Shape shape = new java.awt.geom.RoundRectangle2D.Float(0, 0, width, height, radius, radius);
            return shape.contains(x, y);
        }
    }

    class CustomScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(181, 101, 29);    // sinkron tombol & header
            trackColor = new Color(220, 200, 170);  // krem terang

        }
    }

    class RoundedPanel extends JPanel {

        private int radius;

        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
            setBackground(new Color(255, 255, 255, 180));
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
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}

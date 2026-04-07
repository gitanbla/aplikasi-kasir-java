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
import java.awt.*;
import java.awt.image.*;
import java.io.IOException;
import java.sql.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class formlogin extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblStatus;

    public formlogin() {
        setTitle("Nasi Goreng Nusantara");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel() {
            BufferedImage bgImage;

            {
                try {
                    BufferedImage original = ImageIO.read(getClass().getResource("/images/background.jpg"));
                    bgImage = blurImage(original, 10);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        mainPanel.setLayout(null);
        setContentPane(mainPanel);

        JPanel loginPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(181, 101, 29));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
            }
        };
        loginPanel.setLayout(null);
        loginPanel.setBounds(100, 70, 300, 250);
        loginPanel.setOpaque(false);
        mainPanel.add(loginPanel);

        Font titleFont = new Font("Poppins", Font.BOLD, 20);
        Font fieldFont = new Font("Poppins", Font.PLAIN, 14);

        JLabel lblTitle = new JLabel("𝐒𝐄𝐋𝐀𝐌𝐀𝐓 𝐃𝐀𝐓𝐀𝐍𝐆", SwingConstants.CENTER);
        lblTitle.setFont(titleFont);
        lblTitle.setForeground(new Color(181, 101, 29));
        lblTitle.setBounds(25, 20, 250, 30);
        loginPanel.add(lblTitle);

        JLabel lblUser = new JLabel("𝚄𝚜𝚎𝚛𝚗𝚊𝚖𝚎:");
        lblUser.setBounds(40, 70, 100, 25);
        lblUser.setFont(fieldFont);
        lblUser.setForeground(new Color(181, 101, 29));
        loginPanel.add(lblUser);

        txtUsername = new RoundedTextField(140);
        txtUsername.setBounds(120, 70, 140, 25);
        txtUsername.setFont(fieldFont);
        loginPanel.add(txtUsername);

        JLabel lblPass = new JLabel("𝙿𝚊𝚜𝚜𝚠𝚘𝚛𝚍:");
        lblPass.setBounds(40, 110, 100, 25);
        lblPass.setFont(fieldFont);
        lblPass.setForeground(new Color(181, 101, 29));
        loginPanel.add(lblPass);

        txtPassword = new RoundedPasswordField(140);
        txtPassword.setBounds(120, 110, 140, 25);
        txtPassword.setFont(fieldFont);
        loginPanel.add(txtPassword);

        JButton btnLogin = new RoundedButton("𝙼𝚊𝚜𝚞𝚔");
        btnLogin.setBounds(90, 160, 120, 35);
        btnLogin.setBackground(new Color(181, 101, 29));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(fieldFont.deriveFont(Font.BOLD, 14f));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        loginPanel.add(btnLogin);

        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setBounds(30, 210, 240, 25);
        lblStatus.setForeground(Color.RED);
        lblStatus.setFont(fieldFont);
        loginPanel.add(lblStatus);

        btnLogin.addActionListener(e -> loginUser());
        txtPassword.addActionListener(e -> loginUser());
    }

    private void loginUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("⚠️ 𝑈𝑠𝑒𝑟𝑛𝑎𝑚𝑒 𝑑𝑎𝑛 𝑝𝑎𝑠𝑠𝑤𝑜𝑟𝑑 𝑤𝑎𝑗𝑖𝑏 𝑑𝑖𝑖𝑠𝑖!");
            return;
        }

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "𝐾𝑜𝑛𝑒𝑘𝑠𝑖 𝑘𝑒 𝑑𝑎𝑡𝑎𝑏𝑎𝑠𝑒 𝑔𝑎𝑔𝑎𝑙!");
                return;
            }

            String sql = """
                SELECT u.user_id, u.fullname, r.role_name 
                FROM users u
                JOIN roles r ON u.role_id = r.role_id 
                WHERE u.username = ? AND u.password = ?
            """;
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role_name");
                String fullname = rs.getString("fullname");
                int userId = rs.getInt("user_id");

                JOptionPane.showMessageDialog(this,
                        "Selamat datang, " + fullname + " (" + role + ")!",
                        "Login Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

                switch (role.toLowerCase()) {
                    case "admin" ->
                        new AdminDashboard().setVisible(true);
                    case "kasir" ->
                        new KasirDashboard(userId).setVisible(true);
                    case "owner" ->
                        new OwnerDashboard().setVisible(true);
                    default ->
                        JOptionPane.showMessageDialog(this, "𝑅𝑜𝑙𝑒 𝑡𝑖𝑑𝑎𝑘 𝑑𝑖𝑘𝑒𝑛𝑎𝑙𝑖: " + role);
                }

            } else {
                lblStatus.setText("❌ 𝑈𝑠𝑒𝑟𝑛𝑎𝑚𝑒 𝑎𝑡𝑎𝑢 𝑝𝑎𝑠𝑠𝑤𝑜𝑟𝑑 𝑠𝑎𝑙𝑎ℎ!");
            }

        } catch (SQLException e) {
            lblStatus.setText("❌ 𝐸𝑟𝑟𝑜𝑟 𝑘𝑜𝑛𝑒𝑘𝑠𝑖: " + e.getMessage());
        }
    }

    private static BufferedImage blurImage(BufferedImage image, int radius) {
        float[] matrix = new float[radius * radius];
        for (int i = 0; i < matrix.length; i++) {
            matrix[i] = 1.0f / (radius * radius);
        }

        BufferedImageOp op = new ConvolveOp(new Kernel(radius, radius, matrix),
                ConvolveOp.EDGE_NO_OP, null);
        return op.filter(image, null);
    }

    static class RoundedTextField extends JTextField {

        private int radius = 15;

        public RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g2);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(181, 101, 29));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
        }
    }

    static class RoundedPasswordField extends JPasswordField {

        private int radius = 15;

        public RoundedPasswordField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g2);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(181, 101, 29));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
        }
    }

    static class RoundedButton extends JButton {

        private int radius = 15;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(5, 15, 5, 15));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? getBackground().darker() : getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g2);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground().darker());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new formlogin().setVisible(true));
    }
}

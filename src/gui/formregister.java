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
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class formregister extends JFrame {

    private JTextField txtFullname, txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnRegister, btnBack;
    private JLabel lblStatus;

    public formregister() {
        setTitle("Register - Sistem Kasir F&B");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel lblTitle = new JLabel("REGISTER USER BARU", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 18));
        lblTitle.setBounds(50, 20, 300, 30);
        add(lblTitle);

        JLabel lblName = new JLabel("Nama Lengkap:");
        lblName.setBounds(50, 70, 120, 25);
        add(lblName);

        txtFullname = new JTextField();
        txtFullname.setBounds(180, 70, 150, 25);
        add(txtFullname);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 110, 120, 25);
        add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(180, 110, 150, 25);
        add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 150, 120, 25);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(180, 150, 150, 25);
        add(txtPassword);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(50, 190, 120, 25);
        add(lblRole);

        cmbRole = new JComboBox<>(new String[]{"Admin", "Kasir", "Owner"});
        cmbRole.setBounds(180, 190, 150, 25);
        add(cmbRole);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(80, 240, 100, 30);
        btnRegister.setBackground(new Color(0, 153, 76));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.addActionListener(e -> registerUser());
        add(btnRegister);

        btnBack = new JButton("Kembali");
        btnBack.setBounds(200, 240, 100, 30);
        btnBack.addActionListener(e -> {
            new formlogin().setVisible(true);
            dispose();
        });
        add(btnBack);

        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setBounds(50, 280, 300, 25);
        add(lblStatus);
    }

    private void registerUser() {
        String fullname = txtFullname.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();

        if (fullname.isEmpty() || username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("⚠️ Semua kolom wajib diisi!");
            lblStatus.setForeground(Color.RED);
            return;
        }

        try (Connection conn = koneksi.getConnection()) {
            // cari role_id dari tabel roles
            PreparedStatement psRole = conn.prepareStatement("SELECT role_id FROM roles WHERE role_name = ?");
            psRole.setString(1, role);
            ResultSet rsRole = psRole.executeQuery();

            int roleId = 0;
            if (rsRole.next()) {
                roleId = rsRole.getInt("role_id");
            } else {
                lblStatus.setText("Role tidak ditemukan di database!");
                lblStatus.setForeground(Color.RED);
                return;
            }

            // masukkan data user baru
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, password, fullname, role_id) VALUES (?, ?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullname);
            ps.setInt(4, roleId);
            ps.executeUpdate();

            lblStatus.setText("✅ Registrasi berhasil! Silakan login.");
            lblStatus.setForeground(new Color(0, 153, 76));

            // kosongkan field
            txtFullname.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            cmbRole.setSelectedIndex(0);

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry") || e.getMessage().contains("unique constraint")) {
                lblStatus.setText("❌ Username sudah digunakan!");
            } else {
                lblStatus.setText("❌ Gagal registrasi: " + e.getMessage());
            }
            lblStatus.setForeground(Color.RED);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new formregister().setVisible(true));
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package koneksi;

/**
 *
 * @author Admin
 */
import koneksi.koneksi;
import java.sql.Connection;

public class mainkoneksi {
    public static void main(String[] args) {
        Connection conn = koneksi.getConnection();
        if (conn != null) {
            System.out.println("Database terhubung!");
        } else {
            System.out.println("Gagal koneksi ke database.");
        }
    }
}

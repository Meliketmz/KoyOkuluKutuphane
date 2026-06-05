package com.kutuphane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.kutuphane.config.DbHelper;
import com.kutuphane.model.User;

public class UserDao {

    // 1. GİRİŞ YAPMA (LOGIN) METODU
    // Kullanıcı adı ve şifreyi alıp veritabanında arıyoruz. Bulursak o kullanıcıyı (User nesnesi) döndürüyoruz.
    public User login(String username, String password) {
        User user = null;
        // Statement yerine PreparedStatement kullanıyorum ki dışarıdan sisteme SQL Injection saldırısı yapılamasın.
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            // SELECT sorgusu olduğu için executeQuery kullanıyoruz, dönen tablo ResultSet içine giriyor
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Eğer kayıt eşleşirse boş user nesnemizi dolduruyoruz
                user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("role")
                );
            }
        } catch (SQLException e) {
            System.out.println("Sistem Hatası: Giriş yapılırken sorun oluştu - " + e.getMessage());
        }
        return user; // Hatalıysa veya yoksa null döner, başarılıysa user nesnesi döner
    }

    // 2. YENİ KULLANICI EKLEME (Öğretmen, sisteme yeni öğrenci veya öğretmen kaydederken kullanacak)
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getRole());
            
            // INSERT, UPDATE, DELETE işlemleri executeUpdate ile çalıştırılır. 
            // Etkilenen satır sayısı 0'dan büyükse kayıt başarılı demektir.
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("Sistem Hatası: Kullanıcı eklenemedi - " + e.getMessage());
            return false;
        }
    }

    // 3. TÜM KULLANICILARI LİSTELEME (Arayüzde tabloya veri çekerken lazım olacak)
    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        String sql = "SELECT * FROM users";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                User u = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("role")
                );
                userList.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Sistem Hatası: Kullanıcılar listelenirken sorun oluştu - " + e.getMessage());
        }
        return userList;
    }
}
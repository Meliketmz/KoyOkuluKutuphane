package com.kutuphane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.kutuphane.config.DbHelper;
import com.kutuphane.model.Transaction;

public class TransactionDao {

    public boolean borrowBook(Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, book_id, borrow_date, return_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transaction.getUserId());
            pstmt.setInt(2, transaction.getBookId());
            pstmt.setString(3, transaction.getBorrowDate());
            pstmt.setString(4, transaction.getReturnDate());
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean returnBook(int transactionId, String actualReturnDate) {
        String sql = "UPDATE transactions SET actual_return_date = ? WHERE id = ?";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, actualReturnDate);
            pstmt.setInt(2, transactionId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getStudentReport(int studentId) {
        List<String[]> report = new ArrayList<>();
        String sql = "SELECT b.title, b.author, t.borrow_date, t.actual_return_date, t.return_date " +
                     "FROM transactions t JOIN books b ON t.book_id = b.id WHERE t.user_id = ?";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String actRet = rs.getString("actual_return_date");
                String durum = (actRet == null) ? "Hala Okuyor (Son: " + rs.getString("return_date") + ")" : actRet + " Tarihinde İade Etti";
                report.add(new String[]{rs.getString("title"), rs.getString("author"), rs.getString("borrow_date"), durum});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return report;
    }

    public List<String[]> getStudentFullReportByUsername(String username) {
        List<String[]> report = new ArrayList<>();
        String sql = "SELECT b.title, t.borrow_date, t.return_date, t.actual_return_date " +
                     "FROM transactions t JOIN users u ON t.user_id = u.id JOIN books b ON t.book_id = b.id " +
                     "WHERE u.username = ?";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String act = rs.getString("actual_return_date");
                String durum = (act == null) ? "Teslim Etmedi (Geçmesi Gereken: " + rs.getString("return_date") + ")" : act + " Tarihinde İade Etti";
                report.add(new String[]{rs.getString("title"), rs.getString("borrow_date"), durum});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return report;
    }

    public String getBookwormOfTheMonth() {
        String sql = "SELECT u.full_name, COUNT(t.id) as okuma_sayisi FROM transactions t " +
                     "JOIN users u ON t.user_id = u.id GROUP BY u.id ORDER BY okuma_sayisi DESC LIMIT 1";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getString("full_name") + " (" + rs.getInt("okuma_sayisi") + " Kitap)";
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "Henüz yeterli veri yok";
    }

    // GÜNCELLENEN: Artık sadece iade edilmeyenleri değil, geç iade edilenleri ve iade tarihini de getiriyor
    public List<String[]> getOverdueBooks() {
        List<String[]> report = new ArrayList<>();
        String sql = "SELECT u.full_name, b.title, t.return_date, t.actual_return_date FROM transactions t " +
                     "JOIN users u ON t.user_id = u.id JOIN books b ON t.book_id = b.id " +
                     "WHERE (t.actual_return_date IS NULL AND t.return_date < date('now')) " +
                     "OR (t.actual_return_date IS NOT NULL AND t.actual_return_date > t.return_date)";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                report.add(new String[]{rs.getString("full_name"), rs.getString("title"), rs.getString("return_date"), rs.getString("actual_return_date")});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return report;
    }
}
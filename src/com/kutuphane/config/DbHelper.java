package com.kutuphane.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DbHelper {
    
    // Veritabanı dosyamızın yolunu belirliyorum. İnternetsiz çalışması istendiği için 
    // proje klasörünün ana dizininde kutuphane.db adında yerel bir dosya oluşacak.
    private static final String URL = "jdbc:sqlite:kutuphane.db";

    // SQL sorgularını çalıştırırken sürekli bağlantı açmam gerekecek, 
    // kod tekrarına düşmemek için bu bağlantıyı veren ortak bir metod yazdım.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Uygulama ilk açıldığında çalışacak olan ana kurulum metodum.
    // Veritabanında tablolar yoksa sıfırdan oluşturacak, varsa dokunmayacak (IF NOT EXISTS).
    public static void createTables() {
        
        // SQLite'ta Foreign Key özelliği varsayılan olarak kapalı geliyor. 
        // Hoca ilişkisel tablo mantığı istediği için tablolar arası bağlantı kopmasın diye bunu aktif ettim.
        String pragmaSQL = "PRAGMA foreign_keys = ON;";

        // 1. Kullanıcılar Tablosu: Hem öğretmenler hem öğrenciler buraya kaydolacak.
        // role alanına 'TEACHER' veya 'STUDENT' yazdırarak yetki kontrolünü sağlayacağım.
        String usersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE NOT NULL,"
                + "password TEXT NOT NULL,"
                + "full_name TEXT NOT NULL,"
                + "role TEXT NOT NULL" 
                + ");";

        // 2. Kitaplar Tablosu: Kütüphanedeki tüm kitapların dijital kataloğu.
        // is_available sütunu 1 ise kitap rafta, 0 ise birisine ödünç verilmiş demek olacak.
        String booksTable = "CREATE TABLE IF NOT EXISTS books ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "title TEXT NOT NULL,"
                + "author TEXT NOT NULL,"
                + "category TEXT NOT NULL,"
                + "is_available INTEGER DEFAULT 1" 
                + ");";

        // 3. İşlem Kayıtları Tablosu: Projenin en önemli kısmı. 
        // Hangi kitabın, hangi öğrenci tarafından ne zaman alındığını ve iade durumunu burada tutuyorum.
        // Ayın kitap kurdunu ve geciken kitapları bu tablo üzerinden SQL sorgusuyla çekeceğim.
        String transactionsTable = "CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "book_id INTEGER NOT NULL,"
                + "borrow_date TEXT NOT NULL,"
                + "return_date TEXT NOT NULL,"
                + "actual_return_date TEXT,"
                + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,"
                + "FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE"
                + ");";

        // Bağlantının açık kalıp sistemi yormaması (Memory Leak) için try-with-resources yapısı kullandım.
        // İşlem bitince connection otomatik kapanacak. Bir sorun çıkarsa catch bloğunda yakalayacağım.
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(pragmaSQL);
            stmt.execute(usersTable);
            stmt.execute(booksTable);
            stmt.execute(transactionsTable);
            
            System.out.println("Sistem: Veritabanı ve tablolar sorunsuz bir şekilde kontrol edildi.");
            
        } catch (SQLException e) {
            // Tablo oluşturulurken bir çökme olursa programın patlamaması için hatayı burada yazdırıyorum.
            System.out.println("Sistem Hatası: Veritabanı oluşturulurken bir sorun çıktı - " + e.getMessage());
        }
    }
}
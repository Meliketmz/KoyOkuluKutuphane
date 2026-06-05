package com.kutuphane.model;

public class Transaction {
    
    // İşlem tablosu sütunlarını Kapsülleme (Encapsulation) kuralına göre private tanımlıyorum.
    private int id;
    private int userId;    // Kitabı alan öğrencinin ID'si (Foreign Key)
    private int bookId;    // Alınan kitabın ID'si (Foreign Key)
    private String borrowDate;       // Kitabın alındığı tarih (YYYY-MM-DD formatında tutacağım)
    private String returnDate;       // Kitabın iade edilmesi gereken son tarih
    private String actualReturnDate; // Öğrencinin kitabı gerçekten getirdiği tarih (Boşsa kitap hala öğrencidedir)

    // Boş Constructor: Veritabanından satırları okurken nesneyi oluşturup setter ile içini doldurmak için.
    public Transaction() {
    }

    // Yeni Ödünç Verme Constructor'ı:
    // Öğretmen bir kitabı öğrenciye zimmetlerken veritabanı ID'yi otomatik vereceği için ID'siz hali.
    // Ayrıca yeni verilen kitabın henüz 'gerçekleşen iade tarihi' (actualReturnDate) olamaz, o yüzden o da yok.
    public Transaction(int userId, int bookId, String borrowDate, String returnDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    // Tam Constructor: 
    // Geciken kitapları veya geçmiş okuma karnesini çekerken, veritabanındaki tüm satırı RAM'e aktarmak için.
    public Transaction(int id, int userId, int bookId, String borrowDate, String returnDate, String actualReturnDate) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.actualReturnDate = actualReturnDate;
    }

    // --- GETTER VE SETTER METOTLARI ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public String getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(String actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }
}
package com.kutuphane.model;

public class Book {
    
    // Kitabın temel özelliklerini private tanımlayarak Kapsülleme (Encapsulation) yapıyorum.
    private int id;
    private String title;
    private String author;
    private String category;
    
    // Veritabanında 1 (rafta) veya 0 (ödünçte) olarak tuttuğum durumu, 
    // Java tarafında kodlarken daha rahat etmek için boolean (true/false) olarak kullanacağım.
    private boolean isAvailable; 

    // Boş Constructor: Veritabanından verileri okurken boş nesne oluşturup içini setter'larla doldurmak için.
    public Book() {
    }

    // Yeni kitap ekleme Constructor'ı: 
    // Öğretmen yeni kitap eklediğinde veritabanı ID'yi otomatik atayacağı için ID parametresi yok.
    // Ayrıca kütüphaneye yeni giren kitap varsayılan olarak raftadır, bu yüzden isAvailable = true diyorum.
    public Book(String title, String author, String category) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = true; 
    }

    // Tam Constructor: Veritabanındaki kayıtlı bir kitabı tüm bilgileriyle RAM'e aktarırken bunu kullanacağım.
    public Book(int id, String title, String author, String category, boolean isAvailable) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = isAvailable;
    }

    // --- GETTER VE SETTER METOTLARI ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    // Çok önemli: Arayüz tasarımında (GUI) bu kitapları JComboBox (Açılır liste) içine atarsam, 
    // ekranda saçma sapan bellek adresleri görünmesin diye toString metodunu eziyorum (Override).
    // Böylece listede doğrudan kitabın adı ve yazarı görünecek.
    @Override
    public String toString() {
        return title + " - " + author;
    }
}
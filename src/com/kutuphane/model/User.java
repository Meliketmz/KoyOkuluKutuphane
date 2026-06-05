package com.kutuphane.model;

public class User {
    
    // Değişkenleri private yaparak Kapsülleme (Encapsulation) kuralına uyuyorum.
    // Dışarıdan bu değişkenlere sadece aşağıda yazdığım getter/setter metotlarıyla erişilebilecek.
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role; // Sisteme giren kişinin 'TEACHER' mı yoksa 'STUDENT' mı olduğunu tutacak

    // Parametresiz (Boş) Constructor
    // Veritabanından verileri çekerken boş bir nesne oluşturup içini sonradan doldurmak için gerekli.
    public User() {
    }

    // ID'si olmayan Constructor
    // Sisteme yeni bir kullanıcı kaydederken henüz veritabanı ID atamadığı için bu yapıcı metodu kullanacağım.
    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    // Tüm parametreleri alan Constructor
    // Veritabanındaki mevcut bir kullanıcıyı RAM'e (nesneye) aktarırken bunu kullanacağım.
    public User(int id, String username, String password, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    // --- GETTER VE SETTER METOTLARI ---
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
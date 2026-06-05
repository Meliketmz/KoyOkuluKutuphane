package com.kutuphane.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.RowFilter;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.kutuphane.config.DbHelper;
import com.kutuphane.dao.BookDao;
import com.kutuphane.dao.TransactionDao;
import com.kutuphane.dao.UserDao;
import com.kutuphane.model.Book;
import com.kutuphane.model.Transaction;
import com.kutuphane.model.User;

public class TeacherView extends JFrame {

    private JPanel wrapperPane;
    private JPanel contentPane;
    private User loggedInTeacher;
    
    private BookDao bookDao;
    private UserDao userDao;
    private TransactionDao transactionDao;
    
    private DefaultTableModel bookTableModel;
    private JTable bookTable;
    private JTextField txtBookTitle;
    private JTextField txtAuthor;
    private JTextField txtCategory;
    private TableRowSorter<DefaultTableModel> bookRowSorter; 
    
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField txtStudentNo;
    private JTextField txtStudentName;
    private JTextField txtStudentPassword;
    private JComboBox<String> cmbRole; 
    
    private DefaultTableModel activeTransTableModel;
    private JTable activeTransTable;
    private JTextField txtBorrowStudentNo;
    private JTextField txtBorrowBookId;
    
    private JLabel lblBookwormValue;
    private DefaultTableModel overdueTableModel;
    private JTextField txtKarneNo;
    private JComboBox<String> cmbFormat; 

    private DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public TeacherView(User teacher, Rectangle bounds, int state) {
        this.loggedInTeacher = teacher;
        this.bookDao = new BookDao(); 
        this.userDao = new UserDao();
        this.transactionDao = new TransactionDao();
        
        javax.swing.UIManager.put("TabbedPane.selected", LoginView.softSkyBlue);
        
        setTitle("Köy Okulu Kütüphanesi - Öğretmen Paneli");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(bounds);
        setExtendedState(state);
        setResizable(true); 
        
        wrapperPane = new JPanel(new GridBagLayout()) {
            Image bgImage;
            {
                try {
                    URL imgUrl = getClass().getResource("/images/arkaplan.jpeg");
                    if (imgUrl != null) bgImage = new javax.swing.ImageIcon(imgUrl).getImage();
                } catch (Exception e) {}
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    int imgW = bgImage.getWidth(this); int imgH = bgImage.getHeight(this);
                    if (imgW > 0 && imgH > 0) {
                        int pW = getWidth(); int pH = getHeight();
                        double scale = Math.max((double) pW / imgW, (double) pH / imgH);
                        int scaledW = (int) (imgW * scale); int scaledH = (int) (imgH * scale);
                        int x = (pW - scaledW) / 2; int y = (pH - scaledH) / 2;
                        g.drawImage(bgImage, x, y, scaledW, scaledH, this);
                    }
                } else {
                    g.setColor(LoginView.mistGray); g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        setContentPane(wrapperPane);
        
        contentPane = new JPanel();
        contentPane.setPreferredSize(new Dimension(860, 620));
        contentPane.setBackground(LoginView.ivoryWhite); 
        contentPane.setBorder(new LineBorder(LoginView.blossomPink, 3, true));
        contentPane.setLayout(null);
        wrapperPane.add(contentPane);
        
        JLabel lblWelcome = new JLabel("Hoş Geldiniz, " + loggedInTeacher.getFullName());
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(LoginView.softBlack);
        lblWelcome.setBounds(20, 20, 500, 30);
        contentPane.add(lblWelcome);

        LoginView.RoundButton btnLogout = new LoginView.RoundButton("Çıkış Yap", LoginView.blossomPink, LoginView.ivoryWhite);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setBounds(680, 20, 140, 35);
        btnLogout.addActionListener(e -> {
            CustomConfirmDialog confirm = new CustomConfirmDialog(TeacherView.this, "Çıkış Yap", "Sistemden çıkmak istediğinize<br>emin misiniz?");
            confirm.setVisible(true);
            if (confirm.isConfirmed()) {
                LoginView login = new LoginView(); 
                login.setVisible(true); 
                TeacherView.this.dispose();
            }
        });
        contentPane.add(btnLogout);
        
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBounds(20, 70, 820, 530);
        
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? LoginView.softSkyBlue : LoginView.mistGray);
                g2.fillRoundRect(x, y, w, h, 15, 15); 
                g2.dispose();
            }
            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {}
            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {}
        });
        contentPane.add(tabbedPane);
        
        // ==========================================
        // 1. SEKME: KİTAP YÖNETİMİ
        // ==========================================
        JPanel pnlBooks = new JPanel();
        pnlBooks.setBackground(LoginView.ivoryWhite); 
        pnlBooks.setLayout(null);
        tabbedPane.addTab("Kitap İşlemleri", null, pnlBooks, null);
        
        JLabel lblBookTitleMain = new JLabel("Kütüphane Kitaplığı ve Kayıt İşlemleri");
        lblBookTitleMain.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBookTitleMain.setForeground(LoginView.slateGray);
        lblBookTitleMain.setBounds(20, 10, 350, 30);
        pnlBooks.add(lblBookTitleMain);

        JPanel pnlLineBook = new JPanel();
        pnlLineBook.setBackground(LoginView.blossomPink);
        pnlLineBook.setBounds(20, 40, 325, 3);
        pnlBooks.add(pnlLineBook);
        
        JLabel lblBookSearch = new JLabel("Hızlı Arama:");
        lblBookSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBookSearch.setForeground(LoginView.slateGray);
        lblBookSearch.setBounds(330, 60, 80, 28);
        pnlBooks.add(lblBookSearch);

        JComboBox<String> cmbBookSearch = new JComboBox<>(new String[]{"Tümünde Ara", "Sadece Kitap Adı", "Sadece Yazar", "Sadece Kategori"});
        cmbBookSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbBookSearch.setBounds(410, 60, 130, 28);
        cmbBookSearch.setBackground(LoginView.ivoryWhite);
        pnlBooks.add(cmbBookSearch);

        LoginView.RoundTextField txtBookSearch = new LoginView.RoundTextField(15);
        txtBookSearch.setBounds(550, 60, 250, 28);
        setupUpperCaseFilter(txtBookSearch);
        pnlBooks.add(txtBookSearch);

        JLabel lblKitapAdi = new JLabel("Kitap Adı:");
        lblKitapAdi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKitapAdi.setBounds(20, 60, 100, 25);
        pnlBooks.add(lblKitapAdi);
        
        txtBookTitle = new LoginView.RoundTextField(15);
        txtBookTitle.setBounds(110, 60, 200, 28);
        setupUpperCaseFilter(txtBookTitle); 
        pnlBooks.add(txtBookTitle);
        
        JLabel lblYazar = new JLabel("Yazarı:");
        lblYazar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblYazar.setBounds(20, 100, 100, 25);
        pnlBooks.add(lblYazar);
        
        txtAuthor = new LoginView.RoundTextField(15);
        txtAuthor.setBounds(110, 100, 200, 28);
        setupUpperCaseFilter(txtAuthor); 
        pnlBooks.add(txtAuthor);
        
        JLabel lblKategori = new JLabel("Kategori:");
        lblKategori.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKategori.setBounds(20, 140, 100, 25);
        pnlBooks.add(lblKategori);
        
        txtCategory = new LoginView.RoundTextField(15);
        txtCategory.setBounds(110, 140, 200, 28);
        setupUpperCaseFilter(txtCategory); 
        pnlBooks.add(txtCategory);
        
        LoginView.RoundButton btnAddBook = new LoginView.RoundButton("Rafa Ekle", LoginView.softSkyBlue, LoginView.ivoryWhite);
        btnAddBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddBook.setBounds(20, 180, 290, 32); 
        btnAddBook.addActionListener(e -> {
            String title = txtBookTitle.getText().trim(); String author = txtAuthor.getText().trim(); String category = txtCategory.getText().trim();
            if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {
                new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Lütfen kitabın tüm bilgilerini doldurun!", "WARNING", false).setVisible(true); return;
            }
            if (bookDao.addBook(new Book(title, author, category))) {
                txtBookTitle.setText(""); txtAuthor.setText(""); txtCategory.setText(""); bookTable.clearSelection(); refreshBookTable(); 
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kitap kütüphaneye eklendi!", "SUCCESS", false).setVisible(true);
            }
        });
        pnlBooks.add(btnAddBook);

        LoginView.RoundButton btnUpdateBook = new LoginView.RoundButton("Seçili Kitabı Güncelle", LoginView.slateGray, LoginView.ivoryWhite);
        btnUpdateBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUpdateBook.setBounds(20, 220, 290, 32);
        btnUpdateBook.addActionListener(e -> {
            int viewRow = bookTable.getSelectedRow();
            if (viewRow == -1) {
                new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen tablodan güncellenecek kitabı seçin.", "WARNING", false).setVisible(true); return;
            }
            String title = txtBookTitle.getText().trim(); String author = txtAuthor.getText().trim(); String category = txtCategory.getText().trim();
            if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {
                new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Lütfen kitabın tüm bilgilerini doldurun!", "WARNING", false).setVisible(true); return;
            }
            int modelRow = bookTable.convertRowIndexToModel(viewRow);
            int bookId = (int) bookTableModel.getValueAt(modelRow, 0); 
            Book b = new Book(title, author, category);
            b.setId(bookId);
            if (bookDao.updateBook(b)) {
                txtBookTitle.setText(""); txtAuthor.setText(""); txtCategory.setText(""); bookTable.clearSelection(); refreshBookTable();
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kitap bilgileri güncellendi.", "SUCCESS", false).setVisible(true); 
            }
        });
        pnlBooks.add(btnUpdateBook);
        
        LoginView.RoundButton btnDeleteBook = new LoginView.RoundButton("Seçili Kitabı Sil", LoginView.blossomPink, LoginView.ivoryWhite);
        btnDeleteBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDeleteBook.setBounds(20, 260, 290, 32);
        btnDeleteBook.addActionListener(e -> {
            int viewRow = bookTable.getSelectedRow();
            if (viewRow == -1) {
                new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen listeden silinecek kitabı seçin.", "WARNING", false).setVisible(true); return;
            }
            int modelRow = bookTable.convertRowIndexToModel(viewRow);
            int bookId = (int) bookTableModel.getValueAt(modelRow, 0); 
            if (bookDao.deleteBook(bookId)) {
                txtBookTitle.setText(""); txtAuthor.setText(""); txtCategory.setText(""); bookTable.clearSelection(); refreshBookTable();
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kitap kütüphaneden silindi.", "SUCCESS", false).setVisible(true); 
            }
        });
        pnlBooks.add(btnDeleteBook);

        LoginView.RoundButton btnClearForm = new LoginView.RoundButton("Formu Temizle / Vazgeç", LoginView.mistGray, LoginView.slateGray);
        btnClearForm.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClearForm.setBounds(20, 300, 290, 32);
        btnClearForm.addActionListener(e -> {
            txtBookTitle.setText(""); txtAuthor.setText(""); txtCategory.setText(""); bookTable.clearSelection();
        });
        pnlBooks.add(btnClearForm);

        String[] bookColumns = {"ID", "Kitap Adı", "Yazar", "Kategori", "Durum"};
        bookTableModel = new DefaultTableModel(bookColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        bookTable = new JTable(bookTableModel);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 13)); bookTable.setRowHeight(25); 
        
        setupTableStyleAndClick(bookTable); 
        bookRowSorter = new TableRowSorter<>(bookTableModel);
        bookTable.setRowSorter(bookRowSorter);

        txtBookSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
            private void filterTable() {
                String text = txtBookSearch.getText().trim();
                int filterIndex = cmbBookSearch.getSelectedIndex();
                if (text.isEmpty()) { bookRowSorter.setRowFilter(null); } 
                else {
                    if(filterIndex == 0) { bookRowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text)); } 
                    else { bookRowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, filterIndex)); } 
                }
            }
        });

        bookTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int viewRow = bookTable.getSelectedRow();
                if(viewRow >= 0) {
                    int modelRow = bookTable.convertRowIndexToModel(viewRow);
                    txtBookTitle.setText(bookTableModel.getValueAt(modelRow, 1).toString());
                    txtAuthor.setText(bookTableModel.getValueAt(modelRow, 2).toString());
                    txtCategory.setText(bookTableModel.getValueAt(modelRow, 3).toString());
                }
            }
        });
        
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(40); bookTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        
        JScrollPane scrollPaneBooks = new JScrollPane(bookTable);
        scrollPaneBooks.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED); 
        scrollPaneBooks.setBounds(330, 100, 470, 380);
        scrollPaneBooks.setBorder(new LineBorder(LoginView.softSkyBlue, 2, true));
        pnlBooks.add(scrollPaneBooks);
        
        // ==========================================
        // 2. SEKME: KULLANICI KAYIT
        // ==========================================
        JPanel pnlStudents = new JPanel();
        pnlStudents.setBackground(LoginView.ivoryWhite);
        pnlStudents.setLayout(null);
        tabbedPane.addTab("Kullanıcı Kayıt", null, pnlStudents, null);
        
        JLabel lblStudentTitleMain = new JLabel("Yeni Kullanıcı (Öğrenci/Hoca) Kaydı");
        lblStudentTitleMain.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblStudentTitleMain.setForeground(LoginView.slateGray);
        lblStudentTitleMain.setBounds(20, 10, 350, 30);
        pnlStudents.add(lblStudentTitleMain);

        JPanel pnlLineUser = new JPanel();
        pnlLineUser.setBackground(LoginView.blossomPink);
        pnlLineUser.setBounds(20, 40, 300, 3);
        pnlStudents.add(pnlLineUser);
        
        JLabel lblRole = new JLabel("Hesap Tipi:");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRole.setBounds(20, 60, 100, 25);
        pnlStudents.add(lblRole);
        
        cmbRole = new JComboBox<>(new String[]{"Öğrenci", "Öğretmen"});
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbRole.setBounds(110, 60, 200, 28);
        cmbRole.setBackground(LoginView.ivoryWhite);
        pnlStudents.add(cmbRole);

        JLabel lblStudentNo = new JLabel("No / K.Adı:");
        lblStudentNo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStudentNo.setBounds(20, 100, 100, 25);
        pnlStudents.add(lblStudentNo);
        
        txtStudentNo = new LoginView.RoundTextField(15); 
        txtStudentNo.setBounds(110, 100, 200, 28);
        pnlStudents.add(txtStudentNo);
        
        JLabel lblStudentName = new JLabel("Ad Soyad:");
        lblStudentName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStudentName.setBounds(20, 140, 100, 25);
        pnlStudents.add(lblStudentName);
        
        txtStudentName = new LoginView.RoundTextField(15);
        txtStudentName.setBounds(110, 140, 200, 28);
        setupUpperCaseFilter(txtStudentName); 
        pnlStudents.add(txtStudentName);
        
        JLabel lblStudentPassword = new JLabel("Şifre Belirle:");
        lblStudentPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStudentPassword.setBounds(20, 180, 100, 25);
        pnlStudents.add(lblStudentPassword);
        
        txtStudentPassword = new LoginView.RoundTextField(15);
        txtStudentPassword.setBounds(110, 180, 150, 28);
        setupNumericLimitFilter(txtStudentPassword, 10); 
        pnlStudents.add(txtStudentPassword);
        
        LoginView.RoundButton btnAutoPass = new LoginView.RoundButton("", LoginView.mistGray, LoginView.slateGray);
        btnAutoPass.setIcon(new LoginView.DiceIcon(LoginView.slateGray));
        btnAutoPass.setBounds(265, 180, 45, 28);
        btnAutoPass.addActionListener(e -> {
            int randomPass = (int)(Math.random() * 900000) + 100000; 
            txtStudentPassword.setText(String.valueOf(randomPass));
        });
        pnlStudents.add(btnAutoPass);

        JPanel pnlWarningStudent = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 215, 0, 80)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(255, 215, 0, 150)); 
                g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
                g2.setColor(new Color(255, 249, 196)); 
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 12, 12);
                g2.setColor(new Color(255, 160, 0));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 12, 12);
                g2.dispose();
            }
        };
        pnlWarningStudent.setLayout(null);
        pnlWarningStudent.setOpaque(false);
        pnlWarningStudent.setBounds(20, 215, 290, 125); 

        JLabel lblWarningTextStudent = new JLabel("<html><center>"
                + "<font color='#D35400' face='Segoe UI' size='3'><b>🌟 ÖNEMLİ BİLGİLENDİRME 🌟</b></font><br><br>"
                + "<font color='#D35400' face='Segoe UI' size='3'>Öğrenci kaydederken şifre, sistem tarafından<br>"
                + "otomatik olarak <b>Okul Numarası</b> yapılmaktadır.<br><br>"
                + "Sadece öğretmen eklerken özel şifre belirleyiniz.</font>"
                + "</center></html>");
        lblWarningTextStudent.setBounds(10, 5, 270, 115);
        lblWarningTextStudent.setHorizontalAlignment(SwingConstants.CENTER);
        pnlWarningStudent.add(lblWarningTextStudent);
        pnlStudents.add(pnlWarningStudent);

        cmbRole.addActionListener(e -> {
            boolean isTeacher = cmbRole.getSelectedItem().toString().equals("Öğretmen");
            lblStudentPassword.setVisible(isTeacher);
            txtStudentPassword.setVisible(isTeacher);
            btnAutoPass.setVisible(isTeacher);
            if (!isTeacher) txtStudentPassword.setText("");
        });
        lblStudentPassword.setVisible(false);
        txtStudentPassword.setVisible(false);
        btnAutoPass.setVisible(false);
        
        LoginView.RoundButton btnAddStudent = new LoginView.RoundButton("Kullanıcıyı Kaydet", LoginView.softSkyBlue, LoginView.ivoryWhite);
        btnAddStudent.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddStudent.setBounds(20, 350, 290, 32);
        btnAddStudent.addActionListener(e -> {
            String roleStr = cmbRole.getSelectedItem().toString().equals("Öğretmen") ? "TEACHER" : "STUDENT";
            String okulNo = txtStudentNo.getText().trim(); 
            String adSoyad = txtStudentName.getText().trim(); 
            String sifre = roleStr.equals("STUDENT") ? okulNo : txtStudentPassword.getText().trim();
            
            if (okulNo.isEmpty() || adSoyad.isEmpty() || sifre.isEmpty()) {
                new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen tüm bilgileri doldurun!", "WARNING", false).setVisible(true); return;
            }
            if (userDao.addUser(new User(okulNo, sifre, adSoyad, roleStr))) {
                txtStudentNo.setText(""); txtStudentName.setText(""); txtStudentPassword.setText(""); refreshStudentTable(); 
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kullanıcı başarıyla kaydedildi!", "SUCCESS", false).setVisible(true);
            } else {
                new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Kayıt başarısız. Numara/Kullanıcı Adı zaten var.", "ERROR", false).setVisible(true);
            }
        });
        pnlStudents.add(btnAddStudent);

        LoginView.RoundButton btnUpdateUser = new LoginView.RoundButton("Seçili Kullanıcıyı Güncelle", LoginView.slateGray, LoginView.ivoryWhite);
        btnUpdateUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUpdateUser.setBounds(20, 390, 290, 32);
        btnUpdateUser.addActionListener(e -> {
            int viewRow = studentTable.getSelectedRow();
            if (viewRow == -1) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen tablodan kişi seçin.", "WARNING", false).setVisible(true); return; }
            int modelRow = studentTable.convertRowIndexToModel(viewRow);
            int userId = (int) studentTableModel.getValueAt(modelRow, 0);
            
            String roleStr = cmbRole.getSelectedItem().toString().equals("Öğretmen") ? "TEACHER" : "STUDENT";
            String okulNo = txtStudentNo.getText().trim(); 
            String adSoyad = txtStudentName.getText().trim(); 
            String sifre = roleStr.equals("STUDENT") ? okulNo : txtStudentPassword.getText().trim();
            
            if (okulNo.isEmpty() || adSoyad.isEmpty() || (roleStr.equals("TEACHER") && sifre.isEmpty())) {
                 new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Eksik bilgi girdiniz!", "WARNING", false).setVisible(true); return;
            }
            try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement("UPDATE users SET username=?, full_name=?, role=?, password=? WHERE id=?")) {
                pstmt.setString(1, okulNo); pstmt.setString(2, adSoyad); pstmt.setString(3, roleStr); pstmt.setString(4, sifre); pstmt.setInt(5, userId);
                pstmt.executeUpdate();
                refreshStudentTable(); txtStudentNo.setText(""); txtStudentName.setText(""); txtStudentPassword.setText(""); studentTable.clearSelection();
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kullanıcı güncellendi.", "SUCCESS", false).setVisible(true); 
            } catch(Exception ex) {}
        });
        pnlStudents.add(btnUpdateUser);

        LoginView.RoundButton btnDeleteUser = new LoginView.RoundButton("Seçili Kullanıcıyı Sil", LoginView.blossomPink, LoginView.ivoryWhite);
        btnDeleteUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDeleteUser.setBounds(20, 430, 290, 32);
        btnDeleteUser.addActionListener(e -> {
            int viewRow = studentTable.getSelectedRow();
            if (viewRow == -1) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen listeden kişi seçin.", "WARNING", false).setVisible(true); return; }
            int modelRow = studentTable.convertRowIndexToModel(viewRow);
            int userId = (int) studentTableModel.getValueAt(modelRow, 0);
            
            try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
                refreshStudentTable(); txtStudentNo.setText(""); txtStudentName.setText(""); txtStudentPassword.setText(""); studentTable.clearSelection();
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kullanıcı sistemden silindi.", "SUCCESS", false).setVisible(true); 
            } catch(Exception ex) {}
        });
        pnlStudents.add(btnDeleteUser);

        LoginView.RoundButton btnClearUser = new LoginView.RoundButton("Formu Temizle / Vazgeç", LoginView.mistGray, LoginView.slateGray);
        btnClearUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClearUser.setBounds(20, 470, 290, 32);
        btnClearUser.addActionListener(e -> {
            txtStudentNo.setText(""); txtStudentName.setText(""); txtStudentPassword.setText(""); studentTable.clearSelection();
        });
        pnlStudents.add(btnClearUser);
        
        String[] studentColumns = {"ID", "No / K.Adı", "Ad Soyad", "Hesap Tipi"};
        studentTableModel = new DefaultTableModel(studentColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        studentTable = new JTable(studentTableModel);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13)); studentTable.setRowHeight(25); 
        
        setupTableStyleAndClick(studentTable); 

        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int viewRow = studentTable.getSelectedRow();
                if(viewRow >= 0) {
                    int modelRow = studentTable.convertRowIndexToModel(viewRow);
                    int userId = (int) studentTableModel.getValueAt(modelRow, 0);
                    txtStudentNo.setText(studentTableModel.getValueAt(modelRow, 1).toString());
                    txtStudentName.setText(studentTableModel.getValueAt(modelRow, 2).toString());
                    String tableRole = studentTableModel.getValueAt(modelRow, 3).toString();
                    cmbRole.setSelectedItem(tableRole);
                    
                    if (tableRole.equals("Öğretmen")) {
                        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement("SELECT password FROM users WHERE id=?")) {
                            pstmt.setInt(1, userId); ResultSet rs = pstmt.executeQuery();
                            if(rs.next()) txtStudentPassword.setText(rs.getString("password"));
                        } catch(Exception ex) {}
                    }
                }
            }
        });
        
        JScrollPane scrollPaneStudents = new JScrollPane(studentTable);
        scrollPaneStudents.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPaneStudents.setBounds(330, 60, 470, 420);
        scrollPaneStudents.setBorder(new LineBorder(LoginView.softSkyBlue, 2, true));
        pnlStudents.add(scrollPaneStudents);

        // ==========================================
        // 3. SEKME: ÖDÜNÇ & İADE İŞLEMLERİ
        // ==========================================
        JPanel pnlTransactions = new JPanel();
        pnlTransactions.setBackground(LoginView.ivoryWhite);
        pnlTransactions.setLayout(null);
        tabbedPane.addTab("Ödünç & İade", null, pnlTransactions, null);
        
        JLabel lblTransTitleMain = new JLabel("Kitap Zimmetleme ve İade Alma");
        lblTransTitleMain.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTransTitleMain.setForeground(LoginView.slateGray);
        lblTransTitleMain.setBounds(20, 10, 300, 30);
        pnlTransactions.add(lblTransTitleMain);

        JPanel pnlLineTrans = new JPanel();
        pnlLineTrans.setBackground(LoginView.blossomPink);
        pnlLineTrans.setBounds(20, 40, 275, 3);
        pnlTransactions.add(pnlLineTrans);
        
        JLabel lblBorrowStudentNo = new JLabel("Öğrenci Okul No:");
        lblBorrowStudentNo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBorrowStudentNo.setBounds(20, 60, 130, 25);
        pnlTransactions.add(lblBorrowStudentNo);
        
        txtBorrowStudentNo = new LoginView.RoundTextField(15);
        txtBorrowStudentNo.setBounds(150, 60, 160, 28);
        setupNumericLimitFilter(txtBorrowStudentNo, 5);
        pnlTransactions.add(txtBorrowStudentNo);
        
        JLabel lblBorrowBookId = new JLabel("Verilecek Kitap ID:");
        lblBorrowBookId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBorrowBookId.setBounds(20, 100, 130, 25);
        pnlTransactions.add(lblBorrowBookId);
        
        txtBorrowBookId = new LoginView.RoundTextField(15);
        txtBorrowBookId.setBounds(150, 100, 160, 28);
        setupNumericLimitFilter(txtBorrowBookId, 5); 
        pnlTransactions.add(txtBorrowBookId);
        
        JPanel pnlRuleInfo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(new Color(255, 215, 0, 80)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(255, 215, 0, 150)); 
                g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
                
                g2.setColor(new Color(255, 249, 196)); 
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 12, 12);
                
                g2.setColor(new Color(255, 160, 0));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 12, 12);
                
                g2.dispose();
            }
        };
        pnlRuleInfo.setLayout(null);
        pnlRuleInfo.setOpaque(false);
        pnlRuleInfo.setBounds(20, 145, 290, 115);

        JLabel lblRule = new JLabel("<html><center>"
                + "<font color='#D35400' face='Segoe UI' size='3'><b>🌟 ÖNEMLİ BİLGİLENDİRME 🌟</b></font><br><br>"
                + "<font color='#D35400' face='Segoe UI' size='3'>Sistem kitapları öğrencilere otomatik olarak<br><br>"
                + "<b>15 gün</b> süreyle zimmetlemektedir.</font>"
                + "</center></html>");
        lblRule.setBounds(10, 5, 270, 105);
        lblRule.setHorizontalAlignment(SwingConstants.CENTER);
        pnlRuleInfo.add(lblRule);
        pnlTransactions.add(pnlRuleInfo);

        LoginView.RoundButton btnBorrowBook = new LoginView.RoundButton("Kitabı Teslim Et", LoginView.softSkyBlue, LoginView.ivoryWhite);
        btnBorrowBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBorrowBook.setBounds(20, 275, 290, 35);
        btnBorrowBook.addActionListener(e -> {
            String okulNo = txtBorrowStudentNo.getText().trim(); String kitapIdStr = txtBorrowBookId.getText().trim();
            if (okulNo.isEmpty() || kitapIdStr.isEmpty()) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen bilgileri doldurun!", "WARNING", false).setVisible(true); return; }
            int bookId = Integer.parseInt(kitapIdStr);
            User foundStudent = null;
            for (User u : userDao.getAllUsers()) { if (u.getUsername().equals(okulNo) && u.getRole().equals("STUDENT")) { foundStudent = u; break; } }
            if (foundStudent == null) { new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Öğrenci bulunamadı.", "ERROR", false).setVisible(true); return; }
            Book foundBook = null;
            for (Book b : bookDao.getAllBooks()) { if (b.getId() == bookId) { foundBook = b; break; } }
            if (foundBook == null) { new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Kitap bulunamadı.", "ERROR", false).setVisible(true); return; }
            if (!foundBook.isAvailable()) { new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Kitap şu an rafta değil!", "WARNING", false).setVisible(true); return; }
            
            Transaction t = new Transaction(foundStudent.getId(), foundBook.getId(), LocalDate.now().toString(), LocalDate.now().plusDays(15).toString());
            if (transactionDao.borrowBook(t)) {
                bookDao.updateBookStatus(foundBook.getId(), false);
                txtBorrowStudentNo.setText(""); txtBorrowBookId.setText(""); refreshBookTable(); refreshActiveTransTable(); refreshReports();
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kitap öğrenciye verildi.", "SUCCESS", false).setVisible(true);
            }
        });
        pnlTransactions.add(btnBorrowBook);
        
        LoginView.RoundButton btnReturnBook = new LoginView.RoundButton("Seçili Kitabı Geri Al", LoginView.blossomPink, LoginView.ivoryWhite);
        btnReturnBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnReturnBook.setBounds(20, 320, 290, 35);
        btnReturnBook.addActionListener(e -> {
            int selectedRow = activeTransTable.getSelectedRow();
            if (selectedRow == -1) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen tablodan işlem seçin.", "WARNING", false).setVisible(true); return; }
            int transactionId = (int) activeTransTableModel.getValueAt(selectedRow, 0);
            int bookId = (int) activeTransTableModel.getValueAt(selectedRow, 4); 
            if (transactionDao.returnBook(transactionId, LocalDate.now().toString())) {
                bookDao.updateBookStatus(bookId, true);
                refreshBookTable(); refreshActiveTransTable(); refreshReports(); 
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Kitap kütüphaneye geri alındı.", "SUCCESS", false).setVisible(true);
            }
        });
        pnlTransactions.add(btnReturnBook);
        
        String[] transColumns = {"İşlem ID", "Okul No", "Öğrenci Adı", "Kitap Adı", "Kitap ID", "Gereken Teslim Tarihi"};
        activeTransTableModel = new DefaultTableModel(transColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        activeTransTable = new JTable(activeTransTableModel);
        activeTransTable.setFont(new Font("Segoe UI", Font.PLAIN, 12)); activeTransTable.setRowHeight(25); 
        
        activeTransTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        activeTransTable.getTableHeader().setBackground(LoginView.ivoryWhite);
        activeTransTable.getTableHeader().setForeground(LoginView.slateGray);
        activeTransTable.setShowGrid(true); 
        activeTransTable.setGridColor(LoginView.mistGray);

        final int[] hoveredRowTrans = {-1};
        activeTransTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int row = activeTransTable.rowAtPoint(e.getPoint());
                if (hoveredRowTrans[0] != row) { hoveredRowTrans[0] = row; activeTransTable.repaint(); }
            }
        });
        activeTransTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseExited(java.awt.event.MouseEvent e) { hoveredRowTrans[0] = -1; activeTransTable.repaint(); }
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = activeTransTable.rowAtPoint(e.getPoint());
                int col = activeTransTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col >= 0) {
                    Object val = activeTransTable.getValueAt(row, col);
                    if (val != null && val.toString().length() > 15) {
                        new LoginView.CustomMessageDialog(TeacherView.this, "Detaylı Bilgi", val.toString(), "SUCCESS", true).setVisible(true);
                    }
                }
            }
        });

        activeTransTable.setDefaultRenderer(Object.class, new LoginView.TooltipCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String dueDateStr = (String) table.getValueAt(row, 5); 
                try {
                    if (LocalDate.parse(dueDateStr, displayFormatter).isBefore(LocalDate.now())) {
                        c.setBackground(isSelected ? new Color(178, 34, 34) : (row == hoveredRowTrans[0] ? new Color(205, 92, 92) : new Color(220, 53, 69)));
                        c.setForeground(Color.WHITE); 
                    } else {
                        c.setBackground(isSelected ? LoginView.softSkyBlue : (row == hoveredRowTrans[0] ? new Color(230, 245, 252) : LoginView.ivoryWhite));
                        c.setForeground(isSelected ? Color.WHITE : LoginView.softBlack);
                    }
                } catch(Exception ex) {}
                return c;
            }
        });
        
        // GÜNCELLENEN: Tablo genişliği 485px'e çıkarıldı ve sütunlar buna göre genişletildi.
        JScrollPane scrollPaneTrans = new JScrollPane(activeTransTable);
        scrollPaneTrans.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPaneTrans.setBounds(335, 60, 485, 420);
        scrollPaneTrans.setBorder(new LineBorder(LoginView.softSkyBlue, 2, true));
        pnlTransactions.add(scrollPaneTrans);

        // ==========================================
        // 4. SEKME: RAPORLAR VE .TXT/CSV ÇIKTISI
        // ==========================================
        JPanel pnlReports = new JPanel();
        pnlReports.setBackground(LoginView.ivoryWhite);
        pnlReports.setLayout(null);
        tabbedPane.addTab("Raporlar", null, pnlReports, null);
        
        JPanel pnlBookworm = new JPanel();
        pnlBookworm.setBackground(LoginView.ivoryWhite); 
        pnlBookworm.setBorder(new LineBorder(LoginView.softSkyBlue, 2, true));
        pnlBookworm.setBounds(20, 15, 775, 70);
        pnlBookworm.setLayout(null);
        pnlReports.add(pnlBookworm);

        JLabel lblBookwormTitle = new JLabel("*** AYIN KİTAP KURDU ***");
        lblBookwormTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblBookwormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBookwormTitle.setForeground(LoginView.slateGray); 
        lblBookwormTitle.setBounds(0, 10, 775, 25);
        pnlBookworm.add(lblBookwormTitle);

        lblBookwormValue = new JLabel("-"); 
        lblBookwormValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblBookwormValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBookwormValue.setForeground(LoginView.softBlack);
        lblBookwormValue.setBounds(0, 40, 775, 25);
        pnlBookworm.add(lblBookwormValue);

        JLabel lblOverdue = new JLabel("Geciken Kitaplar Listesi (İade Tarihi Geçenler)");
        lblOverdue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblOverdue.setForeground(LoginView.slateGray);
        lblOverdue.setBounds(20, 95, 450, 30);
        pnlReports.add(lblOverdue);

        JPanel pnlLineOverdue = new JPanel();
        pnlLineOverdue.setBackground(LoginView.blossomPink);
        pnlLineOverdue.setBounds(20, 125, 385, 3);
        pnlReports.add(pnlLineOverdue);

        String[] overdueColumns = {"Öğrenci Adı", "Kitap Adı", "Gereken İade Tarihi", "Gerçekleşen İade / Durum"};
        overdueTableModel = new DefaultTableModel(overdueColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        JTable overdueTable = new JTable(overdueTableModel);
        overdueTable.setFont(new Font("Segoe UI", Font.PLAIN, 13)); overdueTable.setRowHeight(25);
        setupTableStyleAndClick(overdueTable); 

        JScrollPane scrollPaneOverdue = new JScrollPane(overdueTable);
        scrollPaneOverdue.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPaneOverdue.setBounds(20, 135, 775, 200);
        scrollPaneOverdue.setBorder(new LineBorder(LoginView.blossomPink, 2, true));
        pnlReports.add(scrollPaneOverdue);

        JLabel lblExportTitle = new JLabel("Öğrenci Karnesi Sorgula ve İndir (.txt / .csv)");
        lblExportTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblExportTitle.setForeground(LoginView.slateGray);
        lblExportTitle.setBounds(20, 345, 450, 30);
        pnlReports.add(lblExportTitle);

        JPanel pnlLineExport = new JPanel();
        pnlLineExport.setBackground(LoginView.blossomPink);
        pnlLineExport.setBounds(20, 375, 385, 3);
        pnlReports.add(pnlLineExport);

        JLabel lblKarneNo = new JLabel("Öğrenci Okul No:");
        lblKarneNo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKarneNo.setBounds(20, 390, 120, 25);
        pnlReports.add(lblKarneNo);

        txtKarneNo = new LoginView.RoundTextField(15);
        txtKarneNo.setBounds(140, 390, 100, 28);
        setupNumericLimitFilter(txtKarneNo, 5);
        pnlReports.add(txtKarneNo);

        cmbFormat = new JComboBox<>(new String[]{".txt", ".csv"});
        cmbFormat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cmbFormat.setBounds(250, 390, 70, 28);
        cmbFormat.setBackground(LoginView.ivoryWhite);
        pnlReports.add(cmbFormat);

        LoginView.RoundButton btnExport = new LoginView.RoundButton("Masaüstüne İndir", LoginView.slateGray, LoginView.ivoryWhite);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExport.setBounds(330, 387, 180, 34);
        btnExport.addActionListener(e -> {
            String no = txtKarneNo.getText().trim();
            if(no.isEmpty()) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Lütfen bir Okul No girin.", "WARNING", false).setVisible(true); return;}
            List<String[]> data = transactionDao.getStudentFullReportByUsername(no);
            if(data.isEmpty()) { new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Bu öğrenciye ait kayıt bulunamadı.", "ERROR", false).setVisible(true); return;}
            
            boolean isCsv = cmbFormat.getSelectedItem().toString().equals(".csv");
            String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
            File fileToSave = new File(desktopPath, "Karne_" + no + (isCsv ? ".csv" : ".txt"));

            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8")) {
                if (isCsv) {
                    writer.println("Kitap Adı,Aldığı Tarih,İade Durumu"); 
                    for (String[] row : data) writer.println(row[0] + "," + row[1] + "," + row[2]);
                } else {
                    writer.println("=========================================");
                    writer.println("      KÖY OKULU - ÖĞRENCİ OKUMA KARNESİ  ");
                    writer.println("=========================================");
                    writer.println("Öğrenci No: " + no);
                    writer.println("Toplam Okunan Kitap: " + data.size());
                    writer.println("-----------------------------------------");
                    for (String[] row : data) {
                        writer.println("-> Kitap: " + row[0] + "\n   Aldığı Tarih: " + row[1] + "\n   İade Durumu: " + row[2] + "\n");
                    }
                }
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Karne Masaüstüne indirildi!", "SUCCESS", false).setVisible(true);
                txtKarneNo.setText("");
            } catch (Exception ex) { 
                new LoginView.CustomMessageDialog(TeacherView.this, "Hata", "Dosya kaydedilemedi. Masaüstü izni yok.", "ERROR", false).setVisible(true); 
            }
        });
        pnlReports.add(btnExport);

        // ==========================================
        // 5. SEKME: PROFİLİM
        // ==========================================
        JPanel pnlProfile = new JPanel();
        pnlProfile.setBackground(LoginView.ivoryWhite);
        pnlProfile.setLayout(null);
        tabbedPane.addTab("Profilim", null, pnlProfile, null);
        
        JLabel lblProfTitle = new JLabel("Öğretmen Profili Bilgileri");
        lblProfTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblProfTitle.setForeground(LoginView.slateGray);
        lblProfTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblProfTitle.setBounds(0, 80, 815, 30);
        pnlProfile.add(lblProfTitle);

        JPanel pnlLineProf = new JPanel();
        pnlLineProf.setBackground(LoginView.blossomPink);
        pnlLineProf.setBounds(270, 115, 275, 3); 
        pnlProfile.add(pnlLineProf);
        
        JLabel lblNameHeader = new JLabel("Ad Soyad");
        lblNameHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblNameHeader.setForeground(LoginView.slateGray);
        lblNameHeader.setBounds(250, 160, 130, 25);
        pnlProfile.add(lblNameHeader);

        JLabel lblColon1 = new JLabel(":");
        lblColon1.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblColon1.setForeground(LoginView.slateGray);
        lblColon1.setBounds(380, 160, 20, 25);
        pnlProfile.add(lblColon1);

        JLabel lblNameValue = new JLabel(loggedInTeacher.getFullName());
        lblNameValue.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lblNameValue.setForeground(LoginView.softBlack);
        lblNameValue.setBounds(400, 160, 300, 25);
        pnlProfile.add(lblNameValue);

        JLabel lblUserHeader = new JLabel("Kullanıcı Adı");
        lblUserHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblUserHeader.setForeground(LoginView.slateGray);
        lblUserHeader.setBounds(250, 200, 130, 25);
        pnlProfile.add(lblUserHeader);

        JLabel lblColon2 = new JLabel(":");
        lblColon2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblColon2.setForeground(LoginView.slateGray);
        lblColon2.setBounds(380, 200, 20, 25);
        pnlProfile.add(lblColon2);

        JLabel lblUserValue = new JLabel(loggedInTeacher.getUsername());
        lblUserValue.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lblUserValue.setForeground(LoginView.softBlack);
        lblUserValue.setBounds(400, 200, 300, 25);
        pnlProfile.add(lblUserValue);

        JLabel lblPassHeader = new JLabel("Yeni Şifre");
        lblPassHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblPassHeader.setForeground(LoginView.slateGray);
        lblPassHeader.setBounds(250, 240, 130, 25);
        pnlProfile.add(lblPassHeader);

        JLabel lblColon3 = new JLabel(":");
        lblColon3.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblColon3.setForeground(LoginView.slateGray);
        lblColon3.setBounds(380, 240, 20, 25);
        pnlProfile.add(lblColon3);

        LoginView.RoundTextField txtNewPass = new LoginView.RoundTextField(15);
        txtNewPass.setBounds(400, 238, 160, 28);
        setupNumericLimitFilter(txtNewPass, 10);
        pnlProfile.add(txtNewPass);

        LoginView.RoundButton btnChangePass = new LoginView.RoundButton("Şifremi Güncelle", LoginView.softSkyBlue, LoginView.ivoryWhite);
        btnChangePass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnChangePass.setBounds(250, 290, 310, 35); 
        btnChangePass.addActionListener(e -> {
            String newPass = txtNewPass.getText().trim();
            if(newPass.isEmpty()) { new LoginView.CustomMessageDialog(TeacherView.this, "Uyarı", "Yeni şifre boş olamaz!", "WARNING", false).setVisible(true); return; }
            try(Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
                pstmt.setString(1, newPass); pstmt.setInt(2, loggedInTeacher.getId());
                pstmt.executeUpdate();
                txtNewPass.setText("");
                new LoginView.CustomMessageDialog(TeacherView.this, "Başarılı", "Şifreniz başarıyla güncellendi.", "SUCCESS", false).setVisible(true);
            } catch(Exception ex) {}
        });
        pnlProfile.add(btnChangePass);
        
        refreshBookTable(); refreshStudentTable(); refreshActiveTransTable(); refreshReports();
    }

    private void setupTableStyleAndClick(JTable table) {
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(LoginView.ivoryWhite);
        table.getTableHeader().setForeground(LoginView.slateGray);
        table.setShowGrid(true); 
        table.setGridColor(LoginView.mistGray);
        
        final int[] hoveredRow = {-1};

        table.setDefaultRenderer(Object.class, new LoginView.TooltipCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(LoginView.softSkyBlue);
                    c.setForeground(Color.WHITE);
                } else if (row == hoveredRow[0]) {
                    c.setBackground(new Color(230, 245, 252)); 
                    c.setForeground(LoginView.softBlack);
                } else {
                    c.setBackground(LoginView.ivoryWhite);
                    c.setForeground(LoginView.softBlack);
                }
                return c;
            }
        });

        table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (hoveredRow[0] != row) {
                    hoveredRow[0] = row;
                    table.repaint();
                }
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseExited(java.awt.event.MouseEvent e) {
                hoveredRow[0] = -1;
                table.repaint();
            }
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && col >= 0) {
                    Object val = table.getValueAt(row, col);
                    if (val != null && val.toString().length() > 15) {
                        new LoginView.CustomMessageDialog(TeacherView.this, "Detaylı Bilgi", val.toString(), "SUCCESS", true).setVisible(true);
                    }
                }
            }
        });
    }
    
    private void refreshReports() {
        lblBookwormValue.setText(transactionDao.getBookwormOfTheMonth());
        overdueTableModel.setRowCount(0);
        
        for (String[] row : transactionDao.getOverdueBooks()) {
            try {
                LocalDate dueDate = LocalDate.parse(row[2]); // YYYY-MM-DD
                LocalDate actualDate = (row[3] == null) ? LocalDate.now() : LocalDate.parse(row[3]);
                long daysLate = ChronoUnit.DAYS.between(dueDate, actualDate);
                
                String displayDueDate = dueDate.format(displayFormatter);
                String displayActualDate = (row[3] == null) ? "" : actualDate.format(displayFormatter);
                
                String durum = (row[3] == null) ? "Teslim Etmedi (" + daysLate + " Gün Gecikti)" : displayActualDate + " (" + daysLate + " Gün Gecikmeli)";
                
                overdueTableModel.addRow(new Object[]{row[0], row[1], displayDueDate, durum});
            } catch(Exception ex) {
                overdueTableModel.addRow(new Object[]{row[0], row[1], row[2], "Hata"});
            }
        }
    }

    private void refreshActiveTransTable() {
        activeTransTableModel.setRowCount(0);
        String sql = "SELECT t.id, u.username, u.full_name, b.title, b.id as bookId, t.return_date FROM transactions t JOIN users u ON t.user_id = u.id JOIN books b ON t.book_id = b.id WHERE t.actual_return_date IS NULL";
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) { 
                String dbDate = rs.getString("return_date");
                String formattedDate = LocalDate.parse(dbDate).format(displayFormatter);
                activeTransTableModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("username"), rs.getString("full_name"), rs.getString("title"), rs.getInt("bookId"), formattedDate }); 
            }
        } catch (Exception e) {}
    }

    private void setupNumericLimitFilter(JTextField textField, int maxLength) {
        AbstractDocument doc = (AbstractDocument) textField.getDocument();
        doc.setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string != null && (string.isEmpty() || string.matches("\\d+")) && (fb.getDocument().getLength() + string.length() <= maxLength)) { super.insertString(fb, offset, string, attr); }
            }
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text != null && (text.isEmpty() || text.matches("\\d+")) && (fb.getDocument().getLength() - length + text.length() <= maxLength)) { super.replace(fb, offset, length, text, attrs); }
            }
        });
    }
    
    private void setupUpperCaseFilter(JTextField textField) {
        AbstractDocument doc = (AbstractDocument) textField.getDocument();
        doc.setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
                if (text != null) { fb.insertString(offset, text.toUpperCase(new Locale("tr", "TR")), attr); }
            }
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text != null) { fb.replace(offset, length, text.toUpperCase(new Locale("tr", "TR")), attrs); }
            }
        });
    }
    
    private void refreshBookTable() {
        bookTableModel.setRowCount(0); 
        for (Book b : bookDao.getAllBooks()) { bookTableModel.addRow(new Object[]{ b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(), (b.isAvailable() ? "Rafta" : "Ödünç Verildi") }); }
    }
    
    private void refreshStudentTable() {
        studentTableModel.setRowCount(0); 
        for (User u : userDao.getAllUsers()) { studentTableModel.addRow(new Object[]{ u.getId(), u.getUsername(), u.getFullName(), u.getRole().equals("TEACHER") ? "Öğretmen" : "Öğrenci" }); }
    }

    class CustomConfirmDialog extends JDialog {
        private boolean confirmed = false;

        public CustomConfirmDialog(JFrame parent, String title, String message) {
            super(parent, true); 
            setUndecorated(true); 
            setSize(380, 160);
            setLocationRelativeTo(parent);
            setBackground(new Color(0, 0, 0, 0)); 
            
            JPanel panel = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(LoginView.ivoryWhite); g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 25, 25);
                    g2.setColor(LoginView.slateGray); g2.setStroke(new BasicStroke(2)); g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 25, 25);
                    g2.setColor(LoginView.blossomPink); g2.setStroke(new BasicStroke(3)); g2.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 23, 23);
                    g2.dispose();
                }
            };
            panel.setOpaque(false); panel.setLayout(null); setContentPane(panel);

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblTitle.setForeground(LoginView.blossomPink);
            lblTitle.setHorizontalAlignment(SwingConstants.CENTER); 
            lblTitle.setBounds(0, 15, 380, 25);
            panel.add(lblTitle);

            JLabel lblMessage = new JLabel("<html><center><p width=\"280\">" + message + "</p></center></html>");
            lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            lblMessage.setForeground(LoginView.softBlack);
            lblMessage.setHorizontalAlignment(SwingConstants.CENTER);
            lblMessage.setBounds(20, 45, 340, 50);
            panel.add(lblMessage);

            LoginView.RoundButton btnYes = new LoginView.RoundButton("Evet", LoginView.softSkyBlue, LoginView.ivoryWhite);
            btnYes.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnYes.setBounds(70, 105, 100, 35);
            btnYes.addActionListener(e -> { confirmed = true; dispose(); });
            panel.add(btnYes);

            LoginView.RoundButton btnNo = new LoginView.RoundButton("Hayır", LoginView.mistGray, LoginView.slateGray);
            btnNo.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnNo.setBounds(210, 105, 100, 35);
            btnNo.addActionListener(e -> { confirmed = false; dispose(); });
            panel.add(btnNo);
        }

        public boolean isConfirmed() { return confirmed; }
    }
}
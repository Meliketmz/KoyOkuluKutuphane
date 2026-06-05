package com.kutuphane.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.ImageIcon;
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
import com.kutuphane.model.Book;
import com.kutuphane.model.User;

public class StudentView extends JFrame {

    private JPanel wrapperPane;
    private JPanel contentPane;
    private User loggedInStudent;
    
    private BookDao bookDao;
    private TransactionDao transactionDao;
    
    private DefaultTableModel catalogTableModel;
    private JTable catalogTable;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    
    private DefaultTableModel reportTableModel;
    private JLabel lblStatsRead; 
    private JLabel lblStatsCurrent; 

    public StudentView(User student, Rectangle bounds, int state) {
        this.loggedInStudent = student;
        this.bookDao = new BookDao();
        this.transactionDao = new TransactionDao();
        
        javax.swing.UIManager.put("TabbedPane.selected", LoginView.softSkyBlue);
        
        setTitle("Köy Okulu Kütüphanesi - Öğrenci Paneli");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(bounds);
        setExtendedState(state);
        setResizable(true); 
        
        wrapperPane = new JPanel(new GridBagLayout()) {
            Image bgImage;
            {
                try {
                    URL imgUrl = getClass().getResource("/images/arkaplan.jpeg");
                    if (imgUrl != null) bgImage = new ImageIcon(imgUrl).getImage();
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
        contentPane.setPreferredSize(new Dimension(800, 520));
        contentPane.setBackground(LoginView.ivoryWhite); 
        contentPane.setBorder(new LineBorder(LoginView.softSkyBlue, 3, true));
        contentPane.setLayout(null);
        wrapperPane.add(contentPane);
        
        JLabel lblWelcome = new JLabel("Hoş Geldin, " + loggedInStudent.getFullName() + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(LoginView.softBlack);
        lblWelcome.setBounds(20, 20, 500, 30);
        contentPane.add(lblWelcome);
        
        JLabel lblMotto = new JLabel("~ \"Bugün okuyan, yarın yönetir...\" ~");
        lblMotto.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblMotto.setForeground(LoginView.slateGray);
        lblMotto.setBounds(20, 50, 500, 20);
        contentPane.add(lblMotto);

        LoginView.RoundButton btnLogout = new LoginView.RoundButton("Çıkış Yap", LoginView.blossomPink, LoginView.ivoryWhite);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setBounds(630, 20, 140, 35);
        btnLogout.addActionListener(e -> {
            CustomConfirmDialog confirm = new CustomConfirmDialog(StudentView.this, "Çıkış Yap", "Sistemden çıkmak istediğinize<br>emin misiniz?");
            confirm.setVisible(true);
            if (confirm.isConfirmed()) {
                LoginView login = new LoginView(); 
                login.setVisible(true); 
                StudentView.this.dispose();
            }
        });
        contentPane.add(btnLogout);
        
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBounds(20, 90, 750, 400);
        
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? LoginView.softSkyBlue : LoginView.mistGray);
                g2.fillRoundRect(x, y, w, h, 15, 15); g2.dispose();
            }
            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {}
            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {}
        });
        contentPane.add(tabbedPane);
        
        // ==========================================
        // 1. SEKME: KÜTÜPHANE KATALOĞU
        // ==========================================
        JPanel pnlCatalog = new JPanel();
        pnlCatalog.setBackground(LoginView.ivoryWhite);
        pnlCatalog.setLayout(null);
        tabbedPane.addTab("Tüm Kitaplar", null, pnlCatalog, null);
        
        JLabel lblCatalogTitle = new JLabel("Kütüphanemizin Tüm Arşivi (Genel Katalog)");
        lblCatalogTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCatalogTitle.setForeground(LoginView.slateGray);
        lblCatalogTitle.setBounds(20, 10, 450, 30);
        pnlCatalog.add(lblCatalogTitle);
        
        JPanel pnlLineCat = new JPanel();
        pnlLineCat.setBackground(LoginView.blossomPink);
        pnlLineCat.setBounds(20, 40, 385, 3);
        pnlCatalog.add(pnlLineCat);
        
        JLabel lblSearch = new JLabel("Hızlı Arama:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(LoginView.slateGray);
        lblSearch.setBounds(20, 50, 80, 28);
        pnlCatalog.add(lblSearch);
        
        JComboBox<String> cmbSearchFilter = new JComboBox<>(new String[]{"Tümünde Ara", "Sadece Kitap Adı", "Sadece Yazar", "Sadece Kategori"});
        cmbSearchFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbSearchFilter.setBounds(100, 50, 130, 28);
        cmbSearchFilter.setBackground(LoginView.ivoryWhite);
        pnlCatalog.add(cmbSearchFilter);
        
        LoginView.RoundTextField txtSearch = new LoginView.RoundTextField(15);
        txtSearch.setBounds(240, 50, 485, 28);
        setupUpperCaseFilter(txtSearch); 
        pnlCatalog.add(txtSearch);
        
        String[] catalogColumns = {"Kitap Adı", "Yazar", "Kategori", "Durum"};
        catalogTableModel = new DefaultTableModel(catalogColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        catalogTable = new JTable(catalogTableModel);
        catalogTable.setFont(new Font("Segoe UI", Font.PLAIN, 13)); catalogTable.setRowHeight(25);
        
        setupTableStyleAndClick(catalogTable);
        
        rowSorter = new TableRowSorter<>(catalogTableModel);
        catalogTable.setRowSorter(rowSorter);
        
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
            
            private void filterTable() {
                String text = txtSearch.getText().trim();
                int filterIndex = cmbSearchFilter.getSelectedIndex();
                if (text.isEmpty()) { rowSorter.setRowFilter(null); } 
                else {
                    if(filterIndex == 0) { rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text)); } 
                    else { rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, filterIndex - 1)); } 
                }
            }
        });
        
        JScrollPane scrollPaneCatalog = new JScrollPane(catalogTable);
        scrollPaneCatalog.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPaneCatalog.setBounds(20, 90, 705, 260);
        scrollPaneCatalog.setBorder(new LineBorder(LoginView.softSkyBlue, 2, true));
        pnlCatalog.add(scrollPaneCatalog);
        
        // ==========================================
        // 2. SEKME: OKUMA KARNEM
        // ==========================================
        JPanel pnlReport = new JPanel();
        pnlReport.setBackground(LoginView.ivoryWhite);
        pnlReport.setLayout(null);
        tabbedPane.addTab("Okuma Karnem", null, pnlReport, null);
        
        JLabel lblReportTitle = new JLabel("Okuduğun ve Sende Olan Kitaplar");
        lblReportTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblReportTitle.setForeground(LoginView.slateGray);
        lblReportTitle.setBounds(20, 10, 350, 30);
        pnlReport.add(lblReportTitle);
        
        JPanel pnlLineRep = new JPanel();
        pnlLineRep.setBackground(LoginView.blossomPink);
        pnlLineRep.setBounds(20, 40, 290, 3);
        pnlReport.add(pnlLineRep);
        
        lblStatsRead = new JLabel("Toplam Okunan / Alınan: 0");
        lblStatsRead.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatsRead.setForeground(LoginView.softSkyBlue);
        lblStatsRead.setHorizontalAlignment(SwingConstants.RIGHT);
        lblStatsRead.setBounds(500, 10, 220, 20);
        pnlReport.add(lblStatsRead);
        
        lblStatsCurrent = new JLabel("Şu An Sende Olan: 0");
        lblStatsCurrent.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatsCurrent.setForeground(LoginView.blossomPink);
        lblStatsCurrent.setHorizontalAlignment(SwingConstants.RIGHT);
        lblStatsCurrent.setBounds(500, 30, 220, 20);
        pnlReport.add(lblStatsCurrent);
        
        String[] reportColumns = {"Kitap Adı", "Yazar", "Aldığın Tarih", "İade Durumu"};
        reportTableModel = new DefaultTableModel(reportColumns, 0) { public boolean isCellEditable(int row, int column) { return false; } };
        JTable reportTable = new JTable(reportTableModel);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 13)); reportTable.setRowHeight(25);
        
        setupTableStyleAndClick(reportTable);
        
        JScrollPane scrollPaneReport = new JScrollPane(reportTable);
        scrollPaneReport.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPaneReport.setBounds(20, 60, 705, 290);
        scrollPaneReport.setBorder(new LineBorder(LoginView.blossomPink, 2, true));
        pnlReport.add(scrollPaneReport);
        
        // ==========================================
        // 3. SEKME: KİŞİSEL PROFİL
        // ==========================================
        JPanel pnlProfile = new JPanel();
        pnlProfile.setBackground(LoginView.ivoryWhite);
        pnlProfile.setLayout(null);
        tabbedPane.addTab("Profilim", null, pnlProfile, null);
        
        JLabel lblProfTitle = new JLabel("Öğrenci Kimlik Kartı");
        lblProfTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblProfTitle.setForeground(LoginView.slateGray);
        lblProfTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblProfTitle.setBounds(0, 80, 745, 30);
        pnlProfile.add(lblProfTitle);
        
        JPanel pnlLine = new JPanel();
        pnlLine.setBackground(LoginView.blossomPink);
        pnlLine.setBounds(260, 115, 225, 3);
        pnlProfile.add(pnlLine);
        
        JLabel lblNameHeader = new JLabel("Ad Soyad");
        lblNameHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblNameHeader.setForeground(LoginView.slateGray);
        lblNameHeader.setBounds(230, 160, 140, 25);
        pnlProfile.add(lblNameHeader);
        
        JLabel lblColon1 = new JLabel(":");
        lblColon1.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblColon1.setForeground(LoginView.slateGray);
        lblColon1.setBounds(370, 160, 20, 25);
        pnlProfile.add(lblColon1);
        
        JLabel lblNameValue = new JLabel(loggedInStudent.getFullName());
        lblNameValue.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lblNameValue.setForeground(LoginView.softBlack);
        lblNameValue.setBounds(390, 160, 300, 25);
        pnlProfile.add(lblNameValue);
        
        JLabel lblNoHeader = new JLabel("Okul Numarası");
        lblNoHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblNoHeader.setForeground(LoginView.slateGray);
        lblNoHeader.setBounds(230, 200, 140, 25);
        pnlProfile.add(lblNoHeader);
        
        JLabel lblColon2 = new JLabel(":");
        lblColon2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblColon2.setForeground(LoginView.slateGray);
        lblColon2.setBounds(370, 200, 20, 25);
        pnlProfile.add(lblColon2);
        
        JLabel lblNoValue = new JLabel(loggedInStudent.getUsername());
        lblNoValue.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lblNoValue.setForeground(LoginView.softBlack);
        lblNoValue.setBounds(390, 200, 300, 25);
        pnlProfile.add(lblNoValue);

        loadCatalogData(); 
        loadReportData();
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
                        new LoginView.CustomMessageDialog(StudentView.this, "Detaylı Bilgi", val.toString(), "SUCCESS", true).setVisible(true);
                    }
                }
            }
        });
    }
    
    private void loadCatalogData() {
        catalogTableModel.setRowCount(0);
        for (Book b : bookDao.getAllBooks()) {
            String durum = "Rafta Seni Bekliyor";
            if (!b.isAvailable()) { String borrower = getBorrowerName(b.getId()); durum = (borrower != null) ? "Şu an " + borrower + " okuyor" : "Şu An Başkasında"; }
            catalogTableModel.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getCategory(), durum});
        }
    }
    
    private String getBorrowerName(int bookId) {
        String sql = "SELECT u.full_name FROM transactions t JOIN users u ON t.user_id = u.id WHERE t.book_id = ? AND t.actual_return_date IS NULL";
        // Hatayı düzelttiğimiz yer: conn.prepareStatement eklendi.
        try (Connection conn = DbHelper.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookId); ResultSet rs = pstmt.executeQuery();
            if (rs.next()) { return rs.getString("full_name"); }
        } catch (Exception e) {} return null;
    }
    
    private void loadReportData() {
        reportTableModel.setRowCount(0);
        int totalRead = 0;
        int currentlyBorrowed = 0;
        
        List<String[]> allRecords = transactionDao.getStudentReport(loggedInStudent.getId());
        List<String[]> activeRecords = new ArrayList<>();
        List<String[]> pastRecords = new ArrayList<>();
        
        for (String[] row : allRecords) { 
            totalRead++;
            if(row[3] != null && row[3].startsWith("Hala Okuyor")) {
                currentlyBorrowed++;
                activeRecords.add(row);
            } else {
                pastRecords.add(row);
            }
        }
        
        for(String[] row : activeRecords) {
            reportTableModel.addRow(row);
        }
        
        for(String[] row : pastRecords) {
            reportTableModel.addRow(row);
        }
        
        lblStatsRead.setText("Toplam Okunan / Alınan: " + totalRead);
        lblStatsCurrent.setText("Şu An Sende Olan: " + currentlyBorrowed);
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
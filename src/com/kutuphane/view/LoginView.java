package com.kutuphane.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import com.kutuphane.dao.UserDao;
import com.kutuphane.model.User;
import com.kutuphane.config.DbHelper;

public class LoginView extends JFrame {

    private JPanel wrapperPane;
    private JPanel contentPane;
    private RoundTextField txtUsername;
    private RoundPasswordField txtPassword;
    private UserDao userDao;

    public static final Color blossomPink = Color.decode("#F4B6C2");
    public static final Color softSkyBlue = Color.decode("#7EC8E3");
    public static final Color ivoryWhite = Color.decode("#FFFDF8");
    public static final Color mistGray = Color.decode("#E8EAF0");
    public static final Color slateGray = Color.decode("#5C6470");
    public static final Color softBlack = Color.decode("#2B2D42");

    public static void main(String[] args) {
        DbHelper.createTables(); 
        EventQueue.invokeLater(() -> {
            try {
                LoginView frame = new LoginView();
                frame.setVisible(true);
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    public LoginView() {
        userDao = new UserDao();
        setTitle("Köy Okulu Kütüphanesi - Hoş Geldiniz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600); 
        setLocationRelativeTo(null); 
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
                    g.setColor(mistGray); g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        setContentPane(wrapperPane);

        contentPane = new JPanel();
        contentPane.setPreferredSize(new Dimension(520, 420));
        contentPane.setBackground(blossomPink); 
        contentPane.setBorder(new javax.swing.border.LineBorder(ivoryWhite, 3, true));
        contentPane.setLayout(null); 
        wrapperPane.add(contentPane);

        JLabel lblTitle = new JLabel("Bilgiye Açılan Kapıya Giriş");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26)); 
        lblTitle.setForeground(softBlack); 
        lblTitle.setBounds(10, 30, 484, 40);
        contentPane.add(lblTitle);

        JLabel lblUsername = new JLabel("Okul No / Sisteme Giriş Adı:");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsername.setForeground(slateGray); 
        lblUsername.setBounds(40, 100, 180, 25);
        contentPane.add(lblUsername);

        txtUsername = new RoundTextField(15);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBackground(ivoryWhite);
        txtUsername.setForeground(softBlack);
        txtUsername.setBounds(230, 100, 235, 32);
        contentPane.add(txtUsername);

        JLabel lblPassword = new JLabel("Şifreniz:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setForeground(slateGray);
        lblPassword.setBounds(40, 150, 180, 25);
        contentPane.add(lblPassword);

        txtPassword = new RoundPasswordField(15);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBackground(ivoryWhite);
        txtPassword.setForeground(softBlack);
        txtPassword.setBounds(230, 150, 175, 32);
        txtPassword.setEchoChar('\u2022'); 
        setupNumericLimitFilter(txtPassword, 10); 
        contentPane.add(txtPassword);

        RoundButton btnTogglePass = new RoundButton("", mistGray, slateGray); 
        btnTogglePass.setIcon(new EyeIcon(false, slateGray)); 
        btnTogglePass.setBounds(415, 150, 50, 32); 
        btnTogglePass.addActionListener(e -> {
            if (txtPassword.getEchoChar() != (char) 0) {
                txtPassword.setEchoChar((char) 0); 
                btnTogglePass.setIcon(new EyeIcon(true, slateGray)); 
                btnTogglePass.setBackground(ivoryWhite);
            } else {
                txtPassword.setEchoChar('\u2022'); 
                btnTogglePass.setIcon(new EyeIcon(false, slateGray)); 
                btnTogglePass.setBackground(mistGray);
            }
        });
        contentPane.add(btnTogglePass);

        RoundButton btnLogin = new RoundButton("Kütüphaneye Gir", softSkyBlue, ivoryWhite);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBounds(230, 210, 235, 45);

        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword()).trim();
                
                if(username.isEmpty() || password.isEmpty()) {
                    new CustomMessageDialog(LoginView.this, "Eksik Bilgi", "Lütfen şifre ve giriş adını<br>eksik bırakma!", "WARNING", false).setVisible(true); return; 
                }
                
                User loggedInUser = userDao.login(username, password);
                if(loggedInUser != null) {
                    CustomMessageDialog dialog = new CustomMessageDialog(LoginView.this, "Giriş Başarılı", "Kütüphaneye hoş geldin,<br>" + loggedInUser.getFullName() + "!", "SUCCESS", true);
                    dialog.setVisible(true);
                    
                    if (dialog.isConfirmed()) {
                        Rectangle bounds = LoginView.this.getBounds();
                        int state = LoginView.this.getExtendedState();
                        
                        if (loggedInUser.getRole().equals("TEACHER")) {
                            TeacherView teacherView = new TeacherView(loggedInUser, bounds, state);
                            teacherView.setIconImage(LoginView.this.getIconImage());
                            teacherView.setVisible(true);
                            LoginView.this.dispose(); 
                        } else {
                            StudentView studentView = new StudentView(loggedInUser, bounds, state);
                            studentView.setIconImage(LoginView.this.getIconImage());
                            studentView.setVisible(true);
                            LoginView.this.dispose();
                        }
                    }
                } else {
                    new CustomMessageDialog(LoginView.this, "Giriş Başarısız", "Bilgiler hatalı.<br>(Öğrenciysen Okul Numaranı girmelisin)", "ERROR", false).setVisible(true);
                }
            }
        });
        contentPane.add(btnLogin);

        JLabel lblQuote = new JLabel("~ \"Okumak uçmaktır, kitaplar ise senin kanatların...\" ~");
        lblQuote.setHorizontalAlignment(SwingConstants.CENTER);
        lblQuote.setFont(new Font("Segoe UI", Font.ITALIC | Font.BOLD, 13));
        lblQuote.setForeground(slateGray); 
        lblQuote.setBounds(10, 320, 484, 30);
        contentPane.add(lblQuote);

        JLabel lblImage = new JLabel("");
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);
        lblImage.setBounds(60, 175, 130, 130);
        contentPane.add(lblImage);
        try {
            URL imgUrl = getClass().getResource("/images/kitap.png");
            if(imgUrl != null) {
                ImageIcon originalIcon = new ImageIcon(imgUrl);
                Image scaledImage = originalIcon.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
                lblImage.setIcon(new ImageIcon(scaledImage));
                setIconImage(originalIcon.getImage());
            } else { lblImage.setText("📚"); }
        } catch (Exception e) {}
        createDefaultTeacherIfNotExists();
    }
    
    private void createDefaultTeacherIfNotExists() {
        if(userDao.getAllUsers().isEmpty()) { userDao.addUser(new User("admin", "1234", "Öğretmen Ali", "TEACHER")); }
    }
    
    // GÜNCELLENEN: Artık silme/boşaltma (empty string) işlemine izin veriyor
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

    public static class RoundTextField extends JTextField {
        private int arc = 15;
        public RoundTextField(int columns) { super(columns); setOpaque(false); setBorder(new EmptyBorder(5, 10, 5, 10)); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); super.paintComponent(g2); g2.dispose();
        }
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LoginView.mistGray); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); g2.dispose();
        }
    }

    public static class RoundPasswordField extends JPasswordField {
        private int arc = 15;
        public RoundPasswordField(int columns) { super(columns); setOpaque(false); setBorder(new EmptyBorder(5, 10, 5, 10)); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); super.paintComponent(g2); g2.dispose();
        }
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LoginView.mistGray); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); g2.dispose();
        }
    }

    public static class RoundButton extends JButton {
        private int arc = 20; private Color originalBg; private Color hoverBg;
        public RoundButton(String text, Color bg, Color fg) {
            super(text); this.originalBg = bg;
            this.hoverBg = new Color(Math.max(bg.getRed() - 25, 0), Math.max(bg.getGreen() - 25, 0), Math.max(bg.getBlue() - 25, 0));
            setBackground(originalBg); setForeground(fg); setOpaque(false); setFocusPainted(false); setContentAreaFilled(false); setBorderPainted(false);
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setBackground(hoverBg); }
                public void mouseExited(MouseEvent e) { setBackground(originalBg); }
            });
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc); super.paintComponent(g2); g2.dispose();
        }
    }

    public static class EyeIcon implements Icon {
        private boolean isOpen; private Color color;
        public EyeIcon(boolean isOpen, Color color) { this.isOpen = isOpen; this.color = color; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(x, y + 5, 20, 10, 0, 180); g2.drawArc(x, y + 5, 20, 10, 180, 180); g2.fillOval(x + 7, y + 7, 6, 6);
            if (!isOpen) { g2.setStroke(new BasicStroke(2.0f)); g2.drawLine(x + 2, y + 2, x + 18, y + 18); }
            g2.dispose();
        }
        public int getIconWidth() { return 20; } public int getIconHeight() { return 20; }
    }

    public static class DiceIcon implements Icon {
        private Color color;
        public DiceIcon(Color color) { this.color = color; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 2, y + 2, 16, 16, 4, 4);
            g2.fillOval(x + 5, y + 5, 3, 3);   g2.fillOval(x + 12, y + 12, 3, 3);
            g2.fillOval(x + 5, y + 12, 3, 3);  g2.fillOval(x + 12, y + 5, 3, 3);
            g2.dispose();
        }
        public int getIconWidth() { return 20; } public int getIconHeight() { return 20; }
    }

    public static class AlertIcon implements Icon {
        private Color color;
        public AlertIcon(Color color) { this.color = color; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(x, y, 24, 24); g2.drawLine(x+12, y+6, x+12, y+14); g2.fillOval(x+10, y+17, 4, 4); g2.dispose();
        }
        public int getIconWidth() { return 24; } public int getIconHeight() { return 24; }
    }

    public static class CustomMessageDialog extends JDialog {
        private boolean confirmed = false;
        public CustomMessageDialog(JFrame parent, String title, String message, String type, boolean showClose) {
            super(parent, true); setUndecorated(true); setSize(380, 160); setLocationRelativeTo(parent);
            setBackground(new Color(0, 0, 0, 0)); 
            
            Color mainColor = type.equals("SUCCESS") ? LoginView.softSkyBlue : LoginView.blossomPink; 
            Color glowColor = type.equals("SUCCESS") ? LoginView.blossomPink : LoginView.slateGray;
            
            JPanel panel = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(LoginView.ivoryWhite); g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 25, 25);
                    g2.setColor(glowColor); g2.setStroke(new BasicStroke(2)); g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 25, 25);
                    g2.setColor(mainColor); g2.setStroke(new BasicStroke(3)); g2.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 23, 23);
                    g2.dispose();
                }
            };
            panel.setOpaque(false); panel.setLayout(null); setContentPane(panel);

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18)); lblTitle.setForeground(mainColor);
            lblTitle.setHorizontalAlignment(SwingConstants.CENTER); lblTitle.setBounds(0, 15, 380, 25);
            panel.add(lblTitle);
            
            if(!type.equals("SUCCESS")) {
                JLabel lblIcon = new JLabel(new AlertIcon(mainColor)); lblIcon.setBounds(20, 15, 24, 24); panel.add(lblIcon);
            }

            if(showClose) {
                JButton btnClose = new JButton("X");
                btnClose.setFont(new Font("Segoe UI", Font.BOLD, 16)); btnClose.setForeground(LoginView.slateGray);
                btnClose.setBounds(335, 10, 30, 30); btnClose.setFocusPainted(false); btnClose.setBorderPainted(false);
                btnClose.setContentAreaFilled(false); btnClose.setMargin(new java.awt.Insets(0, 0, 0, 0)); 
                btnClose.addActionListener(e -> dispose()); panel.add(btnClose);
            }

            JLabel lblMessage = new JLabel("<html><center><p width=\"280\">" + message + "</p></center></html>");
            lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 15)); lblMessage.setForeground(LoginView.softBlack);
            lblMessage.setHorizontalAlignment(SwingConstants.CENTER); lblMessage.setBounds(20, 45, 340, 50);
            panel.add(lblMessage);

            RoundButton btnOk = new RoundButton("Tamam", mainColor, LoginView.ivoryWhite);
            btnOk.setFont(new Font("Segoe UI", Font.BOLD, 14)); btnOk.setBounds(140, 105, 100, 35);
            btnOk.addActionListener(e -> { confirmed = true; dispose(); }); panel.add(btnOk);
        }
        public boolean isConfirmed() { return confirmed; }
    }
    
    public static class TooltipCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) { setToolTipText("<html><p width=\"250\">" + value.toString() + "</p></html>"); }
            return c;
        }
    }
    
    public static class TitleLabel extends JLabel {
        public TitleLabel(String text) { super(text); setFont(new Font("Segoe UI", Font.BOLD, 18)); setForeground(LoginView.slateGray); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(LoginView.blossomPink); g2.fillRect(0, getHeight() - 5, getWidth(), 3); g2.dispose();
        }
    }
}
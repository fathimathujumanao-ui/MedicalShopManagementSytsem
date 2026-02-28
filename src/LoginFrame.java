import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JButton btnLogin, btnShowPassword;
    private boolean passwordVisible = false;

    public LoginFrame() {
        setTitle("Login - Medicare System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(550, 350);
        setLocationRelativeTo(null);
        setResizable(true);

        // ---------- MAIN PANEL ----------
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        // ---------- LEFT LOGO PANEL ----------
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(60, 120, 180));
        logoPanel.setPreferredSize(new Dimension(150, 0));
        logoPanel.setLayout(new GridBagLayout());
        JLabel lblImage = new JLabel(new ImageIcon("/logo.png")); 
        logoPanel.add(lblImage);
        mainPanel.add(logoPanel, BorderLayout.WEST);

        // ---------- RIGHT FORM PANEL ----------
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(245, 245, 245));
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.add(formPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Welcome Back!");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(60, 120, 180));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(lblTitle, gbc);

        // Username
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Username:"), gbc);

        tfUsername = new JTextField(15);
        tfUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60,120,180), 2),
                BorderFactory.createEmptyBorder(5,5,5,5)
        ));
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(tfUsername, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Password:"), gbc);

        pfPassword = new JPasswordField(15);
        pfPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60,120,180), 2),
                BorderFactory.createEmptyBorder(5,5,5,5)
        ));
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(pfPassword, gbc);

        btnShowPassword = new JButton("Show");
        gbc.gridx = 2; gbc.gridy = 2;
        formPanel.add(btnShowPassword, gbc);

        btnShowPassword.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            pfPassword.setEchoChar(passwordVisible ? (char)0 : '•');
            btnShowPassword.setText(passwordVisible ? "Hide" : "Show");
        });

        // ---------- LOGIN BUTTON ONLY ----------
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonsPanel.setOpaque(false);

        btnLogin = createGradientButton("Login", new Color(60,120,180), new Color(100,180,220));
        buttonsPanel.add(btnLogin);
        formPanel.add(buttonsPanel, gbc);

        // Action
        btnLogin.addActionListener(e -> login());
    }

    private JButton createGradientButton(String text, Color c1, Color c2){
        JButton btn = new JButton(text){
            protected void paintComponent(Graphics g){
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,c1,0,getHeight(),c2);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0,0,getWidth(),getHeight(),30,30);
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10,25,10,25));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
        });
        return btn;
    }

    private void login(){
        String username = tfUsername.getText();
        String password = new String(pfPassword.getPassword());
        try(Connection conn = DBConnection.getConnection()){
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            if(rs.next()){
                JOptionPane.showMessageDialog(this,"Login Successful!");
                dispose();
                new MainApp().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,"Invalid credentials.");
            }
        } catch(SQLException e){
            JOptionPane.showMessageDialog(this,"Database Error: "+e.getMessage());
        }
    }

    public static void main(String[] args){
        try{ Class.forName("com.mysql.cj.jdbc.Driver"); } 
        catch(ClassNotFoundException e){ JOptionPane.showMessageDialog(null,"MySQL JDBC Driver not found."); return; }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

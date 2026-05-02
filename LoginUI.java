package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginUI extends JFrame {

    private JTextField idField;        // 🔥 NEW
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPassword;
    private JCheckBox rememberMe;
    private JComboBox<String> roleBox;

    public LoginUI() {

        setTitle("Smart Attendance System - Login");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // 🔹 LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBounds(0, 0, 350, 500);
        leftPanel.setBackground(new Color(20, 20, 20));
        leftPanel.setLayout(null);

        JLabel heading = new JLabel("<html><div style='text-align:center;'>Smart Attendance System</div></html>");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBounds(25, 150, 300, 60);

        JLabel subHeading = new JLabel("Welcome! Please login to continue");
        subHeading.setForeground(new Color(180, 180, 180));
        subHeading.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subHeading.setHorizontalAlignment(SwingConstants.CENTER);
        subHeading.setBounds(25, 210, 300, 40);

        leftPanel.add(heading);
        leftPanel.add(subHeading);

        // 🔹 RIGHT PANEL
        JPanel rightPanel = new JPanel();
        rightPanel.setBounds(350, 0, 450, 500);
        rightPanel.setBackground(new Color(35, 35, 35));
        rightPanel.setLayout(null);

        JLabel loginLabel = new JLabel("LOGIN");
        loginLabel.setFont(new Font("Arial", Font.BOLD, 24));
        loginLabel.setForeground(Color.WHITE);
        loginLabel.setBounds(180, 40, 120, 30);

        // 🔥 ID FIELD (NEW)
        idField = new JTextField();
        idField.setBounds(100, 80, 250, 40);
        idField.setBackground(new Color(50, 50, 50));
        idField.setForeground(Color.WHITE);
        idField.setCaretColor(Color.WHITE);
        idField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "User ID", 0, 0, null, Color.WHITE));

        // Username
        usernameField = new JTextField();
        usernameField.setBounds(100, 130, 250, 40);
        usernameField.setBackground(new Color(50, 50, 50));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Username", 0, 0, null, Color.WHITE));

        // Password
        passwordField = new JPasswordField();
        passwordField.setBounds(100, 180, 250, 40);
        passwordField.setBackground(new Color(50, 50, 50));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Password", 0, 0, null, Color.WHITE));

        // Show Password
        showPassword = new JCheckBox("Show Password");
        showPassword.setBounds(100, 225, 150, 20);
        showPassword.setBackground(new Color(35, 35, 35));
        showPassword.setForeground(Color.WHITE);

        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('*');
            }
        });

        // Role
        roleBox = new JComboBox<>(new String[]{"ADMIN", "TEACHER", "STUDENT"});
        roleBox.setBounds(100, 255, 250, 35);
        roleBox.setBackground(new Color(50, 50, 50));
        roleBox.setForeground(Color.WHITE);

        // Remember Me
        rememberMe = new JCheckBox("Remember Me");
        rememberMe.setBounds(100, 295, 150, 20);
        rememberMe.setBackground(new Color(35, 35, 35));
        rememberMe.setForeground(Color.WHITE);

        // Login Button
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBounds(100, 330, 250, 40);
        loginBtn.setBackground(Color.WHITE);
        loginBtn.setForeground(Color.BLACK);

        // Create Account Button
        JButton createAccountBtn = new JButton("CREATE ACCOUNT");
        createAccountBtn.setBounds(100, 380, 250, 40);
        createAccountBtn.setBackground(new Color(70, 70, 70));
        createAccountBtn.setForeground(Color.WHITE);

        createAccountBtn.addActionListener(e -> {
            this.dispose();
            new RegisterUI().setVisible(true);
        });

        // 🔥 LOGIN LOGIC UPDATED
        loginBtn.addActionListener(e -> {

            String userId = idField.getText();
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String selectedRole = roleBox.getSelectedItem().toString();

            if (userId.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields!");
                return;
            }

            try {
                java.sql.Connection conn = db.DBConnection.getConnection();

                java.sql.PreparedStatement pst;
                java.sql.ResultSet rs;

                // 🔥 STUDENT LOGIN (ONLY ID + USERNAME)
                if (selectedRole.equalsIgnoreCase("STUDENT")) {

                    String sql = "SELECT u.id, u.role, s.id AS student_id " +
                            "FROM users u " +
                            "JOIN students s ON u.id = s.user_id " +
                            "WHERE u.id=? AND u.username=? AND u.role='STUDENT'";

                    pst = conn.prepareStatement(sql);
                    pst.setInt(1, Integer.parseInt(userId));
                    pst.setString(2, username);

                }
                // 🔥 ADMIN / TEACHER LOGIN (NORMAL)
                else {

                    if (password.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter password!");
                        return;
                    }

                    String sql = "SELECT u.id, u.role, s.id AS student_id " +
                            "FROM users u " +
                            "LEFT JOIN students s ON u.id = s.user_id " +
                            "WHERE u.id=? AND u.username=? AND u.password=? AND u.role=?";

                    pst = conn.prepareStatement(sql);
                    pst.setInt(1, Integer.parseInt(userId));
                    pst.setString(2, username);
                    pst.setString(3, password);
                    pst.setString(4, selectedRole);
                }

                rs = pst.executeQuery();

                if (rs.next()) {

                    String role = rs.getString("role");

                    JOptionPane.showMessageDialog(this,
                            "Login Successful as " + role);

                    this.dispose();

                    if (role.equalsIgnoreCase("ADMIN")) {
                        new AdminDashboardUI().setVisible(true);

                    } else if (role.equalsIgnoreCase("TEACHER")) {
                        new TeacherDashboardUI().setVisible(true);

                    } else if (role.equalsIgnoreCase("STUDENT")) {

                        int studentId = rs.getInt("student_id");

                        if (rs.wasNull() || studentId == 0) {
                            JOptionPane.showMessageDialog(this,
                                    "Student record not linked!");
                            return;
                        }

                        new StudentDashboardUI(studentId).setVisible(true);
                    }

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid credentials!");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Database Error!");
            }
        });

        // Add components
        rightPanel.add(loginLabel);
        rightPanel.add(idField); // 🔥 NEW
        rightPanel.add(usernameField);
        rightPanel.add(passwordField);
        rightPanel.add(showPassword);
        rightPanel.add(roleBox);
        rightPanel.add(rememberMe);
        rightPanel.add(loginBtn);
        rightPanel.add(createAccountBtn);

        add(leftPanel);
        add(rightPanel);
    }

    public static void main(String[] args) {
        new LoginUI().setVisible(true);
    }
}
package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RegisterUI extends JFrame {

    private JTextField idField;        // 🔥 NEW
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    public RegisterUI() {

        setTitle("Create Account");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // 🔹 LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBounds(0, 0, 350, 500);
        leftPanel.setBackground(new Color(20, 20, 20));
        leftPanel.setLayout(null);

        JLabel heading = new JLabel("<html><div style='text-align:center;'>Create Account</div></html>");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBounds(25, 150, 300, 60);

        JLabel subHeading = new JLabel("Register to continue");
        subHeading.setForeground(new Color(180, 180, 180));
        subHeading.setHorizontalAlignment(SwingConstants.CENTER);
        subHeading.setBounds(25, 210, 300, 40);

        leftPanel.add(heading);
        leftPanel.add(subHeading);

        // 🔹 RIGHT PANEL
        JPanel rightPanel = new JPanel();
        rightPanel.setBounds(350, 0, 450, 500);
        rightPanel.setBackground(new Color(35, 35, 35));
        rightPanel.setLayout(null);

        JLabel title = new JLabel("REGISTER");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBounds(160, 40, 200, 30);

        // 🔥 USER ID FIELD (NEW)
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
        usernameField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Username", 0, 0, null, Color.WHITE));

        // Password
        passwordField = new JPasswordField();
        passwordField.setBounds(100, 180, 250, 40);
        passwordField.setBackground(new Color(50, 50, 50));
        passwordField.setForeground(Color.WHITE);
        passwordField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Password", 0, 0, null, Color.WHITE));

        // Role
        roleBox = new JComboBox<>(new String[]{"ADMIN", "TEACHER"});
        roleBox.setBounds(100, 240, 250, 35);
        roleBox.setBackground(new Color(50, 50, 50));
        roleBox.setForeground(Color.WHITE);

        // Register Button
        JButton registerBtn = new JButton("CREATE ACCOUNT");
        registerBtn.setBounds(100, 300, 250, 40);
        registerBtn.setBackground(Color.WHITE);
        registerBtn.setForeground(Color.BLACK);

        // Back Button
        JButton backBtn = new JButton("Back to Login");
        backBtn.setBounds(100, 350, 250, 35);
        backBtn.setBackground(new Color(70, 70, 70));
        backBtn.setForeground(Color.WHITE);

        // 🔥 REGISTER LOGIC UPDATED
        registerBtn.addActionListener(e -> {

            String idText = idField.getText();
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String role = roleBox.getSelectedItem().toString();

            if (idText.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields!");
                return;
            }

            try {
                int id = Integer.parseInt(idText);

                Connection conn = db.DBConnection.getConnection();

                // 🔥 CHECK DUPLICATE ID
                String checkSql = "SELECT id FROM users WHERE id=?";
                PreparedStatement checkPst = conn.prepareStatement(checkSql);
                checkPst.setInt(1, id);

                ResultSet rs = checkPst.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "ID already exists!");
                    return;
                }

                // 🔥 INSERT WITH ID
                String sql = "INSERT INTO users(id, username, password, role) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);

                pst.setInt(1, id);
                pst.setString(2, username);
                pst.setString(3, password);
                pst.setString(4, role);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Account Created Successfully!");

                // 👉 Go back to login
                this.dispose();
                new LoginUI().setVisible(true);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID must be a number!");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error!");
            }
        });

        // 🔹 BACK TO LOGIN
        backBtn.addActionListener(e -> {
            this.dispose();
            new LoginUI().setVisible(true);
        });

        // Add components
        rightPanel.add(title);
        rightPanel.add(idField);   // 🔥 NEW
        rightPanel.add(usernameField);
        rightPanel.add(passwordField);
        rightPanel.add(roleBox);
        rightPanel.add(registerBtn);
        rightPanel.add(backBtn);

        add(leftPanel);
        add(rightPanel);
    }
}
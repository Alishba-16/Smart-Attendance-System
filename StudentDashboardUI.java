package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentDashboardUI extends JFrame {

    private JLabel nameLabel, rollLabel, classLabel;
    private JLabel attendanceValue, marksValue;
    private JTextArea behaviorText;

    public StudentDashboardUI(int studentId) {

        setTitle("Student Dashboard - Smart Attendance System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color dark = new Color(20, 20, 20);
        Color mid = new Color(40, 40, 40);
        Color light = new Color(230, 230, 230);

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(dark);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setLayout(new GridLayout(7, 1, 0, 8));

        JLabel logo = new JLabel(" STUDENT", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sidebar.add(logo);

        JButton profileBtn = menuButton("My Profile");
        JButton attendanceBtn = menuButton("Attendance");
        JButton marksBtn = menuButton("Marks Summary");
        JButton reportBtn = menuButton("My Reports");
        JButton logoutBtn = menuButton("Logout");

        sidebar.add(profileBtn);
        sidebar.add(attendanceBtn);
        sidebar.add(marksBtn);
        sidebar.add(reportBtn);
        sidebar.add(new JLabel());
        sidebar.add(logoutBtn);

        // ================= HEADER =================
        JPanel header = new JPanel();
        header.setBackground(mid);
        header.setPreferredSize(new Dimension(1100, 70));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("  STUDENT DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel user = new JLabel("Welcome Student   ");
        user.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        // ================= MAIN PANEL =================
        JPanel main = new JPanel();
        main.setBackground(light);
        main.setLayout(null);

        // 🔹 PROFILE CARD
        JPanel profileCard = cardPanel("Profile", 30, 30);

        nameLabel = new JLabel("Name:");
        rollLabel = new JLabel("Roll No:");
        classLabel = new JLabel("Class:");

        styleLabel(nameLabel);
        styleLabel(rollLabel);
        styleLabel(classLabel);

        nameLabel.setBounds(20, 40, 250, 20);
        rollLabel.setBounds(20, 70, 250, 20);
        classLabel.setBounds(20, 100, 250, 20);

        profileCard.add(nameLabel);
        profileCard.add(rollLabel);
        profileCard.add(classLabel);

        // 🔹 ATTENDANCE CARD
        JPanel attendanceCard = cardPanel("Attendance %", 300, 30);

        attendanceValue = new JLabel("0%");
        attendanceValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        attendanceValue.setForeground(Color.WHITE);
        attendanceValue.setBounds(20, 60, 200, 40);

        attendanceCard.add(attendanceValue);

        // 🔹 MARKS CARD
        JPanel marksCard = cardPanel("Average Marks", 570, 30);

        marksValue = new JLabel("0");
        marksValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        marksValue.setForeground(Color.WHITE);
        marksValue.setBounds(20, 60, 200, 40);

        marksCard.add(marksValue);

        // 🔹 BEHAVIOR CARD
        JPanel behaviorCard = cardPanel("Behavior Report", 30, 220);

        behaviorText = new JTextArea();
        behaviorText.setBounds(20, 50, 480, 100);
        behaviorText.setBackground(new Color(70, 70, 70));
        behaviorText.setForeground(Color.WHITE);

        behaviorCard.add(behaviorText);

        // ================= LOAD DATA =================
        loadStudentProfile(studentId);
        attendanceValue.setText(String.format("%.2f%%", getAttendance(studentId)));
        marksValue.setText(String.format("%.2f", getAverageMarks(studentId)));
        loadBehavior(studentId);

        // ================= BUTTON ACTIONS =================
        logoutBtn.addActionListener(e -> {
            this.dispose();
            new LoginUI().setVisible(true);
        });

        profileBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(this, nameLabel.getText()));

        attendanceBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Attendance: " + attendanceValue.getText()));

        marksBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Marks: " + marksValue.getText()));

        reportBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(this, behaviorText.getText()));

        // ================= ADD =================
        main.add(profileCard);
        main.add(attendanceCard);
        main.add(marksCard);
        main.add(behaviorCard);

        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(main, BorderLayout.CENTER);
    }

    // ================= CARD PANEL =================
    private JPanel cardPanel(String title, int x, int y) {

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(x, y, 250, 150);
        panel.setBackground(new Color(50, 50, 50));

        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setBounds(15, 10, 200, 20);

        panel.add(t);
        return panel;
    }

    // ================= BUTTON STYLE =================
    private JButton menuButton(String text) {

        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 70, 70));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(40, 40, 40));
            }
        });

        return btn;
    }

    private void styleLabel(JLabel lbl) {
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    // ================= DB METHODS (UNCHANGED) =================
    public void loadStudentProfile(int studentId) {
        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM students WHERE id=?");
            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                nameLabel.setText("Name: " + rs.getString("name"));
                rollLabel.setText("Roll No: " + rs.getString("roll_no"));
                classLabel.setText("Class: " + rs.getString("class_name"));
            }

            if (rs.next()) {
                System.out.println("Student Found ID: " + studentId);

                nameLabel.setText("Name: " + rs.getString("name"));
                rollLabel.setText("Roll No: " + rs.getString("roll_no"));
                classLabel.setText("Class: " + rs.getString("class_name"));
            } else {
                System.out.println("NO STUDENT FOUND for ID: " + studentId);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public double getAttendance(int studentId) {
        double percent = 0;

        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst1 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM attendance WHERE student_id=?");
            pst1.setInt(1, studentId);
            ResultSet rs1 = pst1.executeQuery();

            PreparedStatement pst2 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM attendance WHERE student_id=? AND status='Present'");
            pst2.setInt(1, studentId);
            ResultSet rs2 = pst2.executeQuery();

            int total = 0, present = 0;

            if (rs1.next()) total = rs1.getInt(1);
            if (rs2.next()) present = rs2.getInt(1);

            if (total > 0) {
                percent = (present * 100.0) / total;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return percent;
    }

    public double getAverageMarks(int studentId) {
        double avg = 0;

        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT AVG(marks) FROM marks WHERE student_id=?");
            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                avg = rs.getDouble(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return avg;
    }

    public void loadBehavior(int studentId) {
        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT report FROM behavior WHERE student_id=?");
            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                behaviorText.setText(rs.getString("report"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new StudentDashboardUI(1).setVisible(true);
    }
}
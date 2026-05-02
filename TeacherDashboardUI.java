package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TeacherDashboardUI extends JFrame {

    private JTable studentTable;
    private JTextField searchField;
    private DefaultTableModel model;

    public TeacherDashboardUI() {

        setTitle("Teacher Dashboard - Smart Attendance System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color dark = new Color(20, 20, 20);
        Color mid = new Color(40, 40, 40);
        Color light = new Color(235, 235, 235);

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(dark);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setLayout(new GridLayout(6, 1, 0, 10));

        JLabel logo = new JLabel(" TEACHER", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton attendanceBtn = menuButton("Mark Attendance");
        JButton marksBtn = menuButton("Add Marks");
        JButton viewBtn = menuButton("View Students");
        JButton logoutBtn = menuButton("Logout");

        sidebar.add(logo);
        sidebar.add(attendanceBtn);
        sidebar.add(marksBtn);
        sidebar.add(viewBtn);
        sidebar.add(new JLabel());
        sidebar.add(logoutBtn);

        // ================= HEADER =================
        JPanel header = new JPanel();
        header.setBackground(mid);
        header.setPreferredSize(new Dimension(1100, 70));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("  TEACHER DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel user = new JLabel("Welcome Teacher   ");
        user.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        // ================= MAIN PANEL =================
        JPanel main = new JPanel();
        main.setBackground(light);
        main.setLayout(null);

        // 🔹 Search Field
        searchField = new JTextField();
        searchField.setBounds(30, 30, 300, 35);
        searchField.setBorder(BorderFactory.createTitledBorder("Search Student"));

        JButton searchBtn = new JButton("Search");
        searchBtn.setBounds(350, 30, 120, 35);

        main.add(searchField);
        main.add(searchBtn);

        // 🔹 TABLE
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Roll No", "Class"}, 0
        );

        studentTable = new JTable(model);
        studentTable.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBounds(30, 90, 900, 500);

        main.add(scrollPane);

        // ================= LOAD DATA =================
        loadStudents();

        // ================= ACTIONS =================

        logoutBtn.addActionListener(e -> {
            this.dispose();
            new LoginUI().setVisible(true);
        });

        attendanceBtn.addActionListener(e -> {
            new TeacherAttendanceUI().setVisible(true);
        });

        marksBtn.addActionListener(e -> {
            new TeacherMarksUI().setVisible(true);
        });

        viewBtn.addActionListener(e -> loadStudents());

        searchBtn.addActionListener(e -> searchStudents());

        // ================= ADD =================
        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(main, BorderLayout.CENTER);
    }

    // ================= BUTTON STYLE =================
    private JButton menuButton(String text) {

        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Hover Effect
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

    // ================= LOAD =================
    private void loadStudents() {

        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT id, name, roll_no, class FROM students"
            );

            ResultSet rs = pst.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        rs.getString("class")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= SEARCH =================
    private void searchStudents() {

        String text = searchField.getText();

        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM students WHERE name LIKE ?"
            );

            pst.setString(1, "%" + text + "%");

            ResultSet rs = pst.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        rs.getString("class")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new TeacherDashboardUI().setVisible(true);
    }
}
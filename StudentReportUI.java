package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentReportUI extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public StudentReportUI() {

        setTitle("Student Reports - Smart Attendance System");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // ================= TOP PANEL =================
        JPanel top = new JPanel();
        top.setLayout(null);
        top.setBounds(0, 0, 850, 60);
        top.setBackground(new Color(45, 45, 45));
        add(top);

        JLabel title = new JLabel("STUDENT REPORTS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(20, 15, 300, 30);
        top.add(title);

        // ================= SEARCH =================
        JTextField searchField = new JTextField();
        searchField.setBounds(20, 80, 300, 30);
        add(searchField);

        JButton searchBtn = new JButton("Search Student");
        searchBtn.setBounds(330, 80, 150, 30);
        add(searchBtn);

        // ================= TABLE =================
        String[] columns = {"ID", "Name", "Attendance %", "Avg Marks", "Behavior"};

        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 130, 800, 250);
        add(scrollPane);

        // ================= BUTTONS =================

        JButton refreshBtn = new JButton("Load Reports");
        refreshBtn.setBounds(20, 400, 150, 40);
        add(refreshBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(180, 400, 120, 40);
        add(backBtn);

        // ================= LOAD DATA FROM DB =================

        refreshBtn.addActionListener(e -> loadReports());

        // auto load on open
        loadReports();

        // ================= SEARCH =================

        searchBtn.addActionListener(e -> {

            String text = searchField.getText().trim().toLowerCase();

            boolean found = false;

            for (int i = 0; i < model.getRowCount(); i++) {

                String name = model.getValueAt(i, 1).toString().toLowerCase();
                String id = model.getValueAt(i, 0).toString();

                if (name.contains(text) || id.equals(text)) {

                    table.setRowSelectionInterval(i, i);
                    found = true;
                    break;
                }
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        });

        // ================= BACK =================

        backBtn.addActionListener(e -> {
            this.dispose();
            new AdminDashboardUI().setVisible(true);
        });
    }

    // ================= LOAD REPORTS =================

    public void loadReports() {

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT * FROM students";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {

                int studentId = rs.getInt("id");

                double attendance = getAttendancePercentage(studentId);
                double marks = getAverageMarks(studentId);

                model.addRow(new Object[]{
                        studentId,
                        rs.getString("name"),
                        attendance + "%",
                        marks,
                        "Good"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= ATTENDANCE % =================

    public double getAttendancePercentage(int studentId) {

        double percentage = 0;

        try {
            Connection conn = db.DBConnection.getConnection();

            String totalSql = "SELECT COUNT(*) FROM attendance WHERE student_id=?";
            PreparedStatement pst1 = conn.prepareStatement(totalSql);
            pst1.setInt(1, studentId);
            ResultSet rs1 = pst1.executeQuery();

            int total = 0;
            if (rs1.next()) total = rs1.getInt(1);

            String presentSql = "SELECT COUNT(*) FROM attendance WHERE student_id=? AND status='PRESENT'";
            PreparedStatement pst2 = conn.prepareStatement(presentSql);
            pst2.setInt(1, studentId);
            ResultSet rs2 = pst2.executeQuery();

            int present = 0;
            if (rs2.next()) present = rs2.getInt(1);

            if (total > 0) {
                percentage = (present * 100.0) / total;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return percentage;
    }

    // ================= AVERAGE MARKS =================

    public double getAverageMarks(int studentId) {

        double avg = 0;

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT AVG(marks) FROM marks WHERE student_id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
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

    public static void main(String[] args) {
        new StudentReportUI().setVisible(true);
    }
}
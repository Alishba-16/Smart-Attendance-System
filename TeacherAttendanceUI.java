package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TeacherAttendanceUI extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JTextField dateField; // 🔹 Manual Date Input

    public TeacherAttendanceUI() {

        setTitle("Mark Attendance - Teacher Panel");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel top = new JPanel();
        top.setLayout(null);
        top.setBounds(0, 0, 800, 60);
        top.setBackground(new Color(45, 45, 45));
        add(top);

        JLabel title = new JLabel("MARK ATTENDANCE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(20, 15, 300, 30);
        top.add(title);

        // 🔹 DATE LABEL
        JLabel dateLabel = new JLabel("Enter Date:");
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setBounds(450, 15, 100, 30);
        top.add(dateLabel);

        // 🔹 DATE FIELD
        dateField = new JTextField();
        dateField.setBounds(550, 15, 150, 30);
        dateField.setToolTipText("Format: YYYY-MM-DD");
        top.add(dateField);

        String[] columns = {"ID", "Name", "Roll No", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        String[] statusOptions = {"Select", "Present", "Absent"};
        JComboBox<String> comboBox = new JComboBox<>(statusOptions);
        table.getColumnModel().getColumn(3)
                .setCellEditor(new DefaultCellEditor(comboBox));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 80, 700, 250);
        add(scrollPane);

        JButton saveBtn = new JButton("Save Attendance");
        saveBtn.setBounds(200, 360, 150, 40);
        add(saveBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(400, 360, 150, 40);
        add(clearBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(600, 360, 100, 40);
        add(backBtn);

        loadStudents();

        // ================= SAVE BUTTON =================
        saveBtn.addActionListener(e -> {

            String selectedDate = dateField.getText().trim();

            // 🔴 VALIDATION
            if (selectedDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter date!");
                return;
            }

            // Optional format check (basic)
            if (!selectedDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
                return;
            }

            try {
                Connection conn = db.DBConnection.getConnection();

                String insertSql = "INSERT INTO attendance(student_id, date, status) VALUES (?, ?, ?)";
                String checkSql = "SELECT id FROM attendance WHERE student_id=? AND date=?";

                PreparedStatement insertPst = conn.prepareStatement(insertSql);
                PreparedStatement checkPst = conn.prepareStatement(checkSql);

                boolean allMarked = true;

                for (int i = 0; i < model.getRowCount(); i++) {

                    String status = model.getValueAt(i, 3).toString();

                    if (status.equals("Select")) {
                        allMarked = false;
                        break;
                    }

                    int studentId = (int) model.getValueAt(i, 0);

                    // 🔴 DUPLICATE CHECK
                    checkPst.setInt(1, studentId);
                    checkPst.setString(2, selectedDate);

                    ResultSet rs = checkPst.executeQuery();

                    if (rs.next()) {
                        continue;
                    }

                    insertPst.setInt(1, studentId);
                    insertPst.setString(2, selectedDate);
                    insertPst.setString(3, status);

                    insertPst.addBatch();
                }

                if (!allMarked) {
                    JOptionPane.showMessageDialog(this, "Please mark all students!");
                    return;
                }

                insertPst.executeBatch();

                JOptionPane.showMessageDialog(this, "Attendance Saved Successfully!");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error!");
            }
        });

        clearBtn.addActionListener(e -> {
            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt("Select", i, 3);
            }
        });

        backBtn.addActionListener(e -> {
            this.dispose();
            new TeacherDashboardUI().setVisible(true);
        });
    }

    private void loadStudents() {

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT id, name, roll_no FROM students";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        "Select"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new TeacherAttendanceUI().setVisible(true);
    }
}
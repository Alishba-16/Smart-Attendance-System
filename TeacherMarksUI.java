package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TeacherMarksUI extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JLabel avgLabel;
    private JComboBox<String> subjectBox;

    public TeacherMarksUI() {

        setTitle("Marks Entry - Teacher Panel");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // ================= TOP =================
        JPanel top = new JPanel();
        top.setLayout(null);
        top.setBounds(0, 0, 800, 60);
        top.setBackground(new Color(45, 45, 45));
        add(top);

        JLabel title = new JLabel("ADD MARKS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(20, 15, 200, 30);
        top.add(title);

        // ================= SUBJECT =================
        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setBounds(20, 80, 100, 25);
        add(subjectLabel);

        subjectBox = new JComboBox<>();
        subjectBox.setBounds(80, 80, 200, 25);
        add(subjectBox);

        loadSubjects(); // 🔥 DB driven subjects

        // ================= TABLE =================
        String[] columns = {"ID", "Name", "Roll No", "Marks"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 120, 700, 250);
        add(scrollPane);

        // ================= AVG =================
        avgLabel = new JLabel("Average Marks: 0");
        avgLabel.setBounds(50, 380, 300, 25);
        avgLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(avgLabel);

        // ================= BUTTONS =================
        JButton saveBtn = new JButton("Save Marks");
        saveBtn.setBounds(200, 420, 150, 40);
        add(saveBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(370, 420, 150, 40);
        add(clearBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(540, 420, 100, 40);
        add(backBtn);

        // ================= LOAD STUDENTS =================
        loadMarks();

        subjectBox.addActionListener(e -> loadMarks());

        // ================= SAVE =================
        saveBtn.addActionListener(e -> {

            try {
                Connection conn = db.DBConnection.getConnection();

                String selected = subjectBox.getSelectedItem().toString();
                int subjectId = Integer.parseInt(selected.split(" - ")[0]);

                String checkSql = "SELECT * FROM marks WHERE student_id=? AND subject_id=?";
                String insertSql = "INSERT INTO marks(student_id, subject_id, marks) VALUES (?, ?, ?)";
                String updateSql = "UPDATE marks SET marks=? WHERE student_id=? AND subject_id=?";

                PreparedStatement checkPst = conn.prepareStatement(checkSql);
                PreparedStatement insertPst = conn.prepareStatement(insertSql);
                PreparedStatement updatePst = conn.prepareStatement(updateSql);

                int total = 0;
                int count = model.getRowCount();

                boolean valid = true;

                for (int i = 0; i < model.getRowCount(); i++) {

                    int studentId = Integer.parseInt(model.getValueAt(i, 0).toString());
                    int marks;

                    try {
                        marks = Integer.parseInt(model.getValueAt(i, 3).toString());

                        if (marks < 0 || marks > 100) {
                            valid = false;
                            break;
                        }

                    } catch (Exception ex) {
                        valid = false;
                        break;
                    }

                    total += marks;

                    // 🔥 SAFE CHECK (prevents FK crash)
                    checkPst.setInt(1, studentId);
                    checkPst.setInt(2, subjectId);

                    ResultSet rs = checkPst.executeQuery();

                    if (rs.next()) {
                        updatePst.setInt(1, marks);
                        updatePst.setInt(2, studentId);
                        updatePst.setInt(3, subjectId);
                        updatePst.addBatch();
                    } else {
                        insertPst.setInt(1, studentId);
                        insertPst.setInt(2, subjectId);
                        insertPst.setInt(3, marks);
                        insertPst.addBatch();
                    }
                }

                if (!valid) {
                    JOptionPane.showMessageDialog(this, "Marks must be 0-100!");
                    return;
                }

                insertPst.executeBatch();
                updatePst.executeBatch();

                double avg = (count > 0) ? (double) total / count : 0;

                avgLabel.setText("Average Marks: " + String.format("%.2f", avg));

                JOptionPane.showMessageDialog(this, "Marks Saved Successfully!");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // ================= CLEAR =================
        clearBtn.addActionListener(e -> {
            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(0, i, 3);
            }
            avgLabel.setText("Average Marks: 0");
        });

        // ================= BACK =================
        backBtn.addActionListener(e -> {
            this.dispose();
            new TeacherDashboardUI().setVisible(true);
        });
    }

    // ================= LOAD SUBJECTS FROM DB =================
    private void loadSubjects() {

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT id, subject_name FROM subjects";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            subjectBox.removeAllItems();

            while (rs.next()) {
                subjectBox.addItem(rs.getInt("id") + " - " + rs.getString("subject_name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LOAD STUDENTS =================
    public void loadMarks() {

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT s.id, s.name, s.roll_no, 0 AS marks FROM students s";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        rs.getInt("marks")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new TeacherMarksUI().setVisible(true);
    }
}
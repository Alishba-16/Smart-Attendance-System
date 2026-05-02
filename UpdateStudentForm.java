package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UpdateStudentForm extends JFrame {

    private JTextField nameField;
    private JTextField rollField;
    private JTextField classField;

    private int studentId; // 🔥 IMPORTANT

    public UpdateStudentForm(int studentId) {

        this.studentId = studentId;

        setTitle("Update Student - Smart Attendance System");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(0, 0, 400, 300);
        panel.setBackground(new Color(30, 30, 30));
        add(panel);

        JLabel title = new JLabel("UPDATE STUDENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(120, 10, 200, 30);
        panel.add(title);

        // Name
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(40, 60, 100, 25);
        panel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(120, 60, 200, 25);
        panel.add(nameField);

        // Roll No
        JLabel rollLabel = new JLabel("Roll No:");
        rollLabel.setForeground(Color.WHITE);
        rollLabel.setBounds(40, 100, 100, 25);
        panel.add(rollLabel);

        rollField = new JTextField();
        rollField.setBounds(120, 100, 200, 25);
        panel.add(rollField);

        // Class
        JLabel classLabel = new JLabel("Class:");
        classLabel.setForeground(Color.WHITE);
        classLabel.setBounds(40, 140, 100, 25);
        panel.add(classLabel);

        classField = new JTextField();
        classField.setBounds(120, 140, 200, 25);
        panel.add(classField);

        JButton updateBtn = new JButton("Update");
        updateBtn.setBounds(120, 190, 90, 30);
        panel.add(updateBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(230, 190, 90, 30);
        panel.add(clearBtn);

        // 🔥 LOAD DATA FROM DB
        loadStudentData();

        // ================= UPDATE ACTION =================
        updateBtn.addActionListener(e -> {

            String name = nameField.getText();
            String roll = rollField.getText();
            String className = classField.getText();

            if (name.isEmpty() || roll.isEmpty() || className.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try {
                Connection conn = db.DBConnection.getConnection();

                String sql = "UPDATE students SET name=?, roll_no=?, class=? WHERE id=?";
                PreparedStatement pst = conn.prepareStatement(sql);

                pst.setString(1, name);
                pst.setString(2, roll);
                pst.setString(3, className);
                pst.setInt(4, studentId);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Student Updated Successfully!");

                this.dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error!");
            }
        });

        // ================= CLEAR =================
        clearBtn.addActionListener(e -> {
            nameField.setText("");
            rollField.setText("");
            classField.setText("");
        });
    }

    // ================= LOAD EXISTING DATA =================
    private void loadStudentData() {

        try {
            Connection conn = db.DBConnection.getConnection();

            String sql = "SELECT * FROM students WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                rollField.setText(rs.getString("roll_no"));
                classField.setText(rs.getString("class"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new UpdateStudentForm(1).setVisible(true);
    }
}
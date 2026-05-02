package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddStudentForm extends JFrame {

    private JTextField idField;        // 🔥 NEW
    private JTextField nameField;
    private JTextField rollField;
    private JTextField classField;

    public AddStudentForm() {

        setTitle("Add Student - Smart Attendance System");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(0, 0, 400, 350);
        panel.setBackground(new Color(30, 30, 30));
        add(panel);

        JLabel title = new JLabel("ADD STUDENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(130, 10, 200, 30);
        panel.add(title);

        // 🔥 STUDENT ID FIELD
        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setForeground(Color.WHITE);
        idLabel.setBounds(40, 50, 100, 25);
        panel.add(idLabel);

        idField = new JTextField();
        idField.setBounds(120, 50, 200, 25);
        panel.add(idField);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(40, 85, 100, 25);
        panel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(120, 85, 200, 25);
        panel.add(nameField);

        JLabel rollLabel = new JLabel("Roll No:");
        rollLabel.setForeground(Color.WHITE);
        rollLabel.setBounds(40, 120, 100, 25);
        panel.add(rollLabel);

        rollField = new JTextField();
        rollField.setBounds(120, 120, 200, 25);
        panel.add(rollField);

        JLabel classLabel = new JLabel("Class:");
        classLabel.setForeground(Color.WHITE);
        classLabel.setBounds(40, 155, 100, 25);
        panel.add(classLabel);

        classField = new JTextField();
        classField.setBounds(120, 155, 200, 25);
        panel.add(classField);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(120, 210, 90, 30);
        panel.add(saveBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(230, 210, 90, 30);
        panel.add(clearBtn);

        // ================= SAVE BUTTON =================
        saveBtn.addActionListener(e -> {

            String idText = idField.getText();
            String name = nameField.getText();
            String roll = rollField.getText();
            String className = classField.getText();

            if (idText.isEmpty() || name.isEmpty() || roll.isEmpty() || className.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try {
                int id = Integer.parseInt(idText);

                Connection conn = db.DBConnection.getConnection();

                // 🔴 STEP 1: CHECK DUPLICATE ID
                String checkSql = "SELECT id FROM users WHERE id=?";
                PreparedStatement checkPst = conn.prepareStatement(checkSql);
                checkPst.setInt(1, id);

                ResultSet rs = checkPst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this,
                            "Student ID already exists! Please use another.");
                    return;
                }

                // 🔵 STEP 2: INSERT INTO USERS (LOGIN PURPOSE)
                String userSql = "INSERT INTO users(id, username, password, role) VALUES (?, ?, ?, 'STUDENT')";
                PreparedStatement pst1 = conn.prepareStatement(userSql);

                pst1.setInt(1, id);
                pst1.setString(2, roll);     // username = roll no
                pst1.setString(3, "123");    // default password
                pst1.executeUpdate();

                // 🔵 STEP 3: INSERT INTO STUDENTS TABLE
                String sql = "INSERT INTO students(id, user_id, name, roll_no, class) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pst2 = conn.prepareStatement(sql);

                pst2.setInt(1, id);
                pst2.setInt(2, id);
                pst2.setString(3, name);
                pst2.setString(4, roll);
                pst2.setString(5, className);

                pst2.executeUpdate();

                JOptionPane.showMessageDialog(this, "Student Added Successfully!");

                idField.setText("");
                nameField.setText("");
                rollField.setText("");
                classField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID must be a number!");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving student!");
            }
        });

        clearBtn.addActionListener(e -> {
            idField.setText("");
            nameField.setText("");
            rollField.setText("");
            classField.setText("");
        });
    }

    public static void main(String[] args) {
        new AddStudentForm().setVisible(true);
    }
}
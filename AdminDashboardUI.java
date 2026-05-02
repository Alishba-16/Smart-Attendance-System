package ui;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class AdminDashboardUI extends JFrame {

    private JTable table;
    private JTextField searchField;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    public AdminDashboardUI() {

        setTitle("Admin Dashboard - Smart Attendance System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color dark = new Color(20, 20, 20);
        Color mid = new Color(35, 35, 35);
        Color light = new Color(240, 240, 240);

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(dark);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setLayout(new GridLayout(8, 1, 0, 8));

        JLabel logo = new JLabel(" ADMIN PANEL", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sidebar.add(logo);

        JButton addBtn = menuButton("Add Student");
        JButton updateBtn = menuButton("Update Student");
        JButton deleteBtn = menuButton("Delete Student");
        JButton searchBtn = menuButton("Search");
        JButton loadBtn = menuButton("Load Students");
        JButton logoutBtn = menuButton("Logout");

        sidebar.add(addBtn);
        sidebar.add(updateBtn);
        sidebar.add(deleteBtn);
        sidebar.add(searchBtn);
        sidebar.add(loadBtn);
        sidebar.add(new JLabel()); // spacer
        sidebar.add(logoutBtn);

        // ================= HEADER =================
        JPanel header = new JPanel();
        header.setBackground(mid);
        header.setPreferredSize(new Dimension(1100, 70));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("  ADMIN DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel user = new JLabel("Welcome Admin   ");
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

        main.add(searchField);

        // 🔹 TABLE
        String[] columns = {"ID", "Name", "Roll No", "Class"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 100, 820, 450);

        main.add(scrollPane);

        // ================= SORTER =================
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // ================= LOAD DATA =================
        loadStudents();

        // ================= BUTTON ACTIONS =================

        logoutBtn.addActionListener(e -> {
            this.dispose();
            new LoginUI().setVisible(true);
        });

        addBtn.addActionListener(e -> {
            new AddStudentForm().setVisible(true);
        });

        updateBtn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select student first!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);
            new UpdateStudentForm(id).setVisible(true);
        });

        deleteBtn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select student first!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {

                try {
                    Connection conn = db.DBConnection.getConnection();

                    PreparedStatement pst = conn.prepareStatement(
                            "DELETE FROM students WHERE id=?");

                    pst.setInt(1, id);
                    pst.executeUpdate();

                    model.removeRow(row);

                    JOptionPane.showMessageDialog(this, "Deleted!");

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        loadBtn.addActionListener(e -> {
            loadStudents();
        });

        searchBtn.addActionListener(e -> {

            String text = searchField.getText();

            if (text.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        // ================= ADD TO FRAME =================
        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(main, BorderLayout.CENTER);
    }

    // ================= MENU BUTTON STYLE =================
    private JButton menuButton(String text) {

        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBorderPainted(false);

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

    // ================= LOAD STUDENTS =================
    public void loadStudents() {

        try {
            Connection conn = db.DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement("SELECT * FROM students");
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
        new AdminDashboardUI().setVisible(true);
    }
}
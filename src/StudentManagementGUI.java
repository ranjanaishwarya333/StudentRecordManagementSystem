import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentManagementGUI extends JFrame {
    private JTextField rollField, nameField, courseField, marksField, searchField;
    private JTable table;
    private DefaultTableModel model;
    private StudentDAO studentDAO;

    public StudentManagementGUI() {
        studentDAO = new StudentDAO();

        setTitle("Student Record Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titleLabel = new JLabel("Student Record Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        formPanel.add(new JLabel("Roll No:"));
        rollField = new JTextField();
        formPanel.add(rollField);

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Course:"));
        courseField = new JTextField();
        formPanel.add(courseField);

        formPanel.add(new JLabel("Marks:"));
        marksField = new JTextField();
        formPanel.add(marksField);

        formPanel.add(new JLabel("Search/Delete Roll No:"));
        searchField = new JTextField();
        formPanel.add(searchField);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 6, 10, 10));

        JButton addButton = new JButton("Add");
        JButton displayButton = new JButton("Display");
        JButton searchButton = new JButton("Search");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Roll No", "Name", "Course", "Marks"});
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> addStudent());
        displayButton.addActionListener(e -> displayStudents());
        searchButton.addActionListener(e -> searchStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearFields());

        displayStudents();
    }

    private void addStudent() {
        try {
            if (rollField.getText().isEmpty() || nameField.getText().isEmpty()
                    || courseField.getText().isEmpty() || marksField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            int rollNo = Integer.parseInt(rollField.getText());
            String name = nameField.getText();
            String course = courseField.getText();
            double marks = Double.parseDouble(marksField.getText());

            if (rollNo <= 0 || marks < 0) {
                JOptionPane.showMessageDialog(this, "Roll No and Marks must be valid positive values.");
                return;
            }

            Student student = new Student(rollNo, name, course, marks);
            studentDAO.addStudent(student);

            JOptionPane.showMessageDialog(this, "Student added successfully.");
            clearFields();
            displayStudents();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Roll No must be a number and Marks must be numeric.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error while adding student: " + e.getMessage());
        }
    }

    private void displayStudents() {
        model.setRowCount(0);

        String query = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("roll_no"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getDouble("marks")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error displaying students: " + e.getMessage());
        }
    }

    private void searchStudent() {
        model.setRowCount(0);

        try {
            if (searchField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter roll number to search.");
                return;
            }

            int rollNo = Integer.parseInt(searchField.getText());

            String query = "SELECT * FROM students WHERE roll_no = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, rollNo);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("roll_no"),
                            rs.getString("name"),
                            rs.getString("course"),
                            rs.getDouble("marks")
                    });
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.");
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Roll No must be a number.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error while searching student: " + e.getMessage());
        }
    }

    private void updateStudent() {
        try {
            if (rollField.getText().isEmpty() || nameField.getText().isEmpty()
                    || courseField.getText().isEmpty() || marksField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill Roll No, Name, Course and Marks to update.");
                return;
            }

            int rollNo = Integer.parseInt(rollField.getText());
            String name = nameField.getText();
            String course = courseField.getText();
            double marks = Double.parseDouble(marksField.getText());

            if (rollNo <= 0 || marks < 0) {
                JOptionPane.showMessageDialog(this, "Roll No and Marks must be valid positive values.");
                return;
            }

            Student student = new Student(rollNo, name, course, marks);
            studentDAO.updateStudent(student);

            JOptionPane.showMessageDialog(this, "Student updated successfully.");
            clearFields();
            displayStudents();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Roll No must be a number and Marks must be numeric.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error while updating student: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        try {
            if (searchField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter roll number to delete.");
                return;
            }

            int rollNo = Integer.parseInt(searchField.getText());

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this student?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                studentDAO.deleteStudent(rollNo);
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
                clearFields();
                displayStudents();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Roll No must be a number.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error while deleting student: " + e.getMessage());
        }
    }

    private void clearFields() {
        rollField.setText("");
        nameField.setText("");
        courseField.setText("");
        marksField.setText("");
        searchField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentManagementGUI gui = new StudentManagementGUI();
            gui.setVisible(true);
        });
    }
}
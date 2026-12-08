package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import controller.StudentController;
import model.InvalidStudentException;
import model.PostgraduateStudent;
import model.Student;
import model.UndergraduateStudent;

public class StudentFrame extends JFrame {
    private static final String[] COLUMNS = {"ID", "Name", "Type", "Detail", "Base Fee"};

    private final StudentController controller;

    private JComboBox<String> typeComboBox;
    private JTextField idField;
    private JTextField nameField;
    private JTextField baseFeeField;
    private JTextField detailField;
    private JLabel detailLabel;

    private JButton addButton;
    private JButton updateButton;
    private JButton calculateFeeButton;
    private JButton deleteButton;
    private JButton clearButton;

    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JLabel statusLabel;

    public StudentFrame(StudentController controller) {
        super("Student Management System");
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildFormWrapper(), BorderLayout.WEST);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        attachListeners();
        updateDetailLabel();
        refreshTable();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(titleLabel);
        return panel;
    }

    private JPanel buildFormWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBorder(BorderFactory.createTitledBorder("Student Details"));

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        typeComboBox = new JComboBox<>(new String[]{"Undergraduate", "Postgraduate"});
        idField = new JTextField(15);
        nameField = new JTextField(15);
        baseFeeField = new JTextField(15);
        detailLabel = new JLabel("Credits (1-24):");
        detailField = new JTextField(15);

        fieldsPanel.add(new JLabel("Type:"));
        fieldsPanel.add(typeComboBox);

        fieldsPanel.add(new JLabel("Student ID:"));
        fieldsPanel.add(idField);

        fieldsPanel.add(new JLabel("Full Name:"));
        fieldsPanel.add(nameField);

        fieldsPanel.add(new JLabel("Base Fee:"));
        fieldsPanel.add(baseFeeField);

        fieldsPanel.add(detailLabel);
        fieldsPanel.add(detailField);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);

        wrapper.add(fieldsPanel, BorderLayout.NORTH);
        wrapper.add(buttonPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        statusLabel = new JLabel("Ready");

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        calculateFeeButton = new JButton("Calculate Fee");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");

        rightButtons.add(calculateFeeButton);
        rightButtons.add(deleteButton);
        rightButtons.add(clearButton);

        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(rightButtons, BorderLayout.EAST);
        return panel;
    }

    private void attachListeners() {
        typeComboBox.addActionListener(e -> updateDetailLabel());
        addButton.addActionListener(e -> onAddStudent());
        updateButton.addActionListener(e -> onUpdateStudent());
        calculateFeeButton.addActionListener(e -> onCalculateFee());
        deleteButton.addActionListener(e -> onDeleteStudent());
        clearButton.addActionListener(e -> onClearForm());

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });
    }

    private void updateDetailLabel() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        if ("Postgraduate".equals(selectedType)) {
            detailLabel.setText("Research Fee:");
        } else {
            detailLabel.setText("Credits (1-24):");
        }
    }

    private void onAddStudent() {
        try {
            String type = (String) typeComboBox.getSelectedItem();
            controller.addStudent(
                    type,
                    idField.getText(),
                    nameField.getText(),
                    baseFeeField.getText(),
                    detailField.getText()
            );
            refreshTable();
            clearInputs();
            statusLabel.setText("Student added successfully.");
            JOptionPane.showMessageDialog(this, "Student added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidStudentException ex) {
            statusLabel.setText("Error adding student.");
            showErrorDialog(ex.getMessage());
        }
    }

    private void onUpdateStudent() {
        try {
            controller.updateStudent(
                    idField.getText(),
                    nameField.getText(),
                    baseFeeField.getText(),
                    detailField.getText()
            );
            refreshTable();
            statusLabel.setText("Student updated successfully.");
            JOptionPane.showMessageDialog(this, "Student updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidStudentException ex) {
            statusLabel.setText("Error updating student.");
            showErrorDialog(ex.getMessage());
        }
    }

    private void onCalculateFee() {
        try {
            String studentId = getSelectedStudentId();
            double totalFee = controller.getStudentTotalFee(studentId);
            statusLabel.setText("Total fee calculated for " + studentId + ".");
            JOptionPane.showMessageDialog(
                    this,
                    String.format("Total Semester Fee for %s: $%.2f", studentId, totalFee),
                    "Total Fee",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (InvalidStudentException ex) {
            statusLabel.setText("Unable to calculate fee.");
            showErrorDialog(ex.getMessage());
        }
    }

    private void onDeleteStudent() {
        try {
            String studentId = getSelectedStudentId();
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete student '" + studentId + "'?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice == JOptionPane.YES_OPTION) {
                controller.deleteStudent(studentId);
                refreshTable();
                onClearForm();
                statusLabel.setText("Student '" + studentId + "' deleted.");
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (InvalidStudentException ex) {
            statusLabel.setText("Unable to delete student.");
            showErrorDialog(ex.getMessage());
        }
    }

    private void onClearForm() {
        clearInputs();
        studentTable.clearSelection();
        idField.setEnabled(true);
        typeComboBox.setEnabled(true);
        updateDetailLabel();
        statusLabel.setText("Ready");
    }

    private void loadSelectedRowIntoForm() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        try {
            Student student = controller.findStudentById(id);
            idField.setText(student.getStudentId());
            nameField.setText(student.getName());
            baseFeeField.setText(String.valueOf(student.getBaseFee()));

            if (student instanceof UndergraduateStudent) {
                typeComboBox.setSelectedItem("Undergraduate");
                updateDetailLabel();
                detailField.setText(String.valueOf(((UndergraduateStudent) student).getCreditsRegistered()));
            } else if (student instanceof PostgraduateStudent) {
                typeComboBox.setSelectedItem("Postgraduate");
                updateDetailLabel();
                detailField.setText(String.valueOf(((PostgraduateStudent) student).getResearchFee()));
            }

            idField.setEnabled(false);
            typeComboBox.setEnabled(false);
            statusLabel.setText("Selected student: " + student.getStudentId());
        } catch (InvalidStudentException ex) {
            showErrorDialog(ex.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Student> students = controller.getStudents();
        for (Student s : students) {
            String type;
            if (s instanceof UndergraduateStudent) {
                type = "Undergraduate";
            } else if (s instanceof PostgraduateStudent) {
                type = "Postgraduate";
            } else {
                type = "Unknown";
            }

            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getName(),
                    type,
                    s.getAdditionalDetails(),
                    s.getBaseFee()
            });
        }
    }

    private void clearInputs() {
        idField.setText("");
        nameField.setText("");
        baseFeeField.setText("");
        detailField.setText("");
        typeComboBox.setSelectedIndex(0);
    }

    private String getSelectedStudentId() throws InvalidStudentException {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            throw new InvalidStudentException("Please select a student row from the table first.");
        }
        return String.valueOf(tableModel.getValueAt(selectedRow, 0));
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / Operation Error", JOptionPane.ERROR_MESSAGE);
    }
}
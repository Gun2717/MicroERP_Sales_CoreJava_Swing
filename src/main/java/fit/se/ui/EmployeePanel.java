package fit.se.ui;

import fit.se.model.Employee;
import fit.se.service.EmployeeService;
import fit.se.util.ValidationUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeePanel extends JPanel {
    private EmployeeService employeeService;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JTextField txtUsername, txtFullName, txtPhone, txtEmail;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    public EmployeePanel() throws Exception {
        this.employeeService = new EmployeeService();
        initComponents();
        loadEmployees();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);

        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin nhân viên"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        panel.add(txtUsername, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 3;
        txtPassword = new JPasswordField(20);
        panel.add(txtPassword, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Họ tên:"), gbc);
        gbc.gridx = 1;
        txtFullName = new JTextField(20);
        panel.add(txtFullName, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Vai trò:"), gbc);
        gbc.gridx = 3;
        cbRole = new JComboBox<>(new String[]{"staff", "admin"});
        panel.add(cbRole, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Số ĐT:"), gbc);
        gbc.gridx = 1;
        txtPhone = new JTextField(20);
        panel.add(txtPhone, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAdd = new JButton("➕ Thêm");
        btnUpdate = new JButton("✏️ Cập nhật");
        btnDelete = new JButton("🗑️ Xóa");
        btnClear = new JButton("🔄 Làm mới");

        btnAdd.addActionListener(e -> addEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearForm());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 4;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Danh sách nhân viên"));

        String[] columns = {"ID", "Username", "Họ tên", "Vai trò", "Số ĐT", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setRowHeight(25);

        employeeTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        employeeTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        employeeTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        employeeTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        employeeTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        employeeTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    public void loadEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            tableModel.setRowCount(0);

            for (Employee emp : employees) {
                Object[] row = {
                        emp.getId(),
                        emp.getUsername(),
                        emp.getFullName(),
                        emp.getRole(),
                        emp.getPhone(),
                        emp.getEmail()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void addEmployee() {
        try {
            if (!validateInput()) {
                return;
            }

            Employee employee = new Employee();
            employee.setUsername(txtUsername.getText().trim());
            employee.setPassword(new String(txtPassword.getPassword()));
            employee.setFullName(txtFullName.getText().trim());
            employee.setRole((String) cbRole.getSelectedItem());
            employee.setPhone(txtPhone.getText().trim());
            employee.setEmail(txtEmail.getText().trim());

            if (employeeService.addEmployee(employee)) {
                showInfo("Thêm nhân viên thành công!");
                loadEmployees();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void updateEmployee() {
        try {
            int selectedRow = employeeTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn nhân viên cần cập nhật!");
                return;
            }

            if (!validateInput()) {
                return;
            }

            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Employee employee = new Employee();
            employee.setId(id);
            employee.setUsername(txtUsername.getText().trim());
            employee.setPassword(new String(txtPassword.getPassword()));
            employee.setFullName(txtFullName.getText().trim());
            employee.setRole((String) cbRole.getSelectedItem());
            employee.setPhone(txtPhone.getText().trim());
            employee.setEmail(txtEmail.getText().trim());

            if (employeeService.updateEmployee(employee)) {
                showInfo("Cập nhật nhân viên thành công!");
                loadEmployees();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void deleteEmployee() {
        try {
            int selectedRow = employeeTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn nhân viên cần xóa!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa nhân viên này?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                if (employeeService.deleteEmployee(id)) {
                    showInfo("Xóa nhân viên thành công!");
                    loadEmployees();
                    clearForm();
                }
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void fillFormFromTable() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtUsername.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtFullName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            cbRole.setSelectedItem(tableModel.getValueAt(selectedRow, 3).toString());

            Object phone = tableModel.getValueAt(selectedRow, 4);
            txtPhone.setText(phone != null ? phone.toString() : "");

            Object email = tableModel.getValueAt(selectedRow, 5);
            txtEmail.setText(email != null ? email.toString() : "");

            txtPassword.setText("");
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cbRole.setSelectedIndex(0);
        employeeTable.clearSelection();
    }

    private boolean validateInput() {
        if (ValidationUtil.isEmpty(txtUsername.getText())) {
            showWarning("Vui lòng nhập username!");
            txtUsername.requestFocus();
            return false;
        }
        if (txtPassword.getPassword().length == 0) {
            showWarning("Vui lòng nhập password!");
            txtPassword.requestFocus();
            return false;
        }
        if (ValidationUtil.isEmpty(txtFullName.getText())) {
            showWarning("Vui lòng nhập họ tên!");
            txtFullName.requestFocus();
            return false;
        }
        if (!ValidationUtil.isEmpty(txtPhone.getText()) &&
                !ValidationUtil.isValidPhone(txtPhone.getText())) {
            showWarning("Số điện thoại không hợp lệ!");
            txtPhone.requestFocus();
            return false;
        }
        if (!ValidationUtil.isEmpty(txtEmail.getText()) &&
                !ValidationUtil.isValidEmail(txtEmail.getText())) {
            showWarning("Email không hợp lệ!");
            txtEmail.requestFocus();
            return false;
        }
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }
}

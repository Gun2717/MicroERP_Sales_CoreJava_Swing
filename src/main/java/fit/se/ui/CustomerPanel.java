package fit.se.ui;

import fit.se.model.Customer;
import fit.se.service.CustomerService;
import fit.se.util.ValidationUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private CustomerService customerService;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtPhone, txtEmail, txtAddress, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;

    public CustomerPanel() throws Exception {
        this.customerService = new CustomerService();
        initComponents();
        loadCustomers();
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
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Họ tên:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        txtName = new JTextField(30);
        panel.add(txtName, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        panel.add(new JLabel("Số ĐT:"), gbc);
        gbc.gridx = 4;
        txtPhone = new JTextField(15);
        panel.add(txtPhone, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        txtEmail = new JTextField(30);
        panel.add(txtEmail, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        panel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 4;
        txtAddress = new JTextField(30);
        panel.add(txtAddress, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAdd = new JButton("➕ Thêm");
        btnUpdate = new JButton("✏️ Cập nhật");
        btnDelete = new JButton("🗑️ Xóa");
        btnClear = new JButton("🔄 Làm mới");

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 5;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Danh sách khách hàng"));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("🔍 Tìm kiếm:"));
        txtSearch = new JTextField(25);
        txtSearch.addActionListener(e -> searchCustomers());
        btnSearch = new JButton("Tìm");
        btnSearch.addActionListener(e -> searchCustomers());
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        panel.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Họ tên", "Số điện thoại", "Email", "Địa chỉ"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setRowHeight(25);
        customerTable.getTableHeader().setReorderingAllowed(false);

        customerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        customerTable.getColumnModel().getColumn(4).setPreferredWidth(250);

        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(customerTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    public void loadCustomers() {
        try {
            List<Customer> customers = customerService.getAllCustomers();
            tableModel.setRowCount(0);

            for (Customer customer : customers) {
                Object[] row = {
                        customer.getId(),
                        customer.getName(),
                        customer.getPhone(),
                        customer.getEmail(),
                        customer.getAddress()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void addCustomer() {
        try {
            if (!validateInput()) {
                return;
            }

            Customer customer = new Customer();
            customer.setName(txtName.getText().trim());
            customer.setPhone(txtPhone.getText().trim());
            customer.setEmail(txtEmail.getText().trim());
            customer.setAddress(txtAddress.getText().trim());

            if (customerService.addCustomer(customer)) {
                showInfo("Thêm khách hàng thành công!");
                loadCustomers();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void updateCustomer() {
        try {
            int selectedRow = customerTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn khách hàng cần cập nhật!");
                return;
            }

            if (!validateInput()) {
                return;
            }

            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Customer customer = new Customer();
            customer.setId(id);
            customer.setName(txtName.getText().trim());
            customer.setPhone(txtPhone.getText().trim());
            customer.setEmail(txtEmail.getText().trim());
            customer.setAddress(txtAddress.getText().trim());

            if (customerService.updateCustomer(customer)) {
                showInfo("Cập nhật khách hàng thành công!");
                loadCustomers();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void deleteCustomer() {
        try {
            int selectedRow = customerTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn khách hàng cần xóa!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa khách hàng này?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                if (customerService.deleteCustomer(id)) {
                    showInfo("Xóa khách hàng thành công!");
                    loadCustomers();
                    clearForm();
                }
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void searchCustomers() {
        try {
            String keyword = txtSearch.getText().trim();
            if (keyword.isEmpty()) {
                loadCustomers();
                return;
            }

            List<Customer> customers = customerService.searchCustomers(keyword);
            tableModel.setRowCount(0);

            for (Customer customer : customers) {
                Object[] row = {
                        customer.getId(),
                        customer.getName(),
                        customer.getPhone(),
                        customer.getEmail(),
                        customer.getAddress()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    private void fillFormFromTable() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPhone.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtAddress.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtSearch.setText("");
        customerTable.clearSelection();
    }

    private boolean validateInput() {
        if (ValidationUtil.isEmpty(txtName.getText())) {
            showWarning("Vui lòng nhập họ tên!");
            txtName.requestFocus();
            return false;
        }
        if (ValidationUtil.isEmpty(txtPhone.getText())) {
            showWarning("Vui lòng nhập số điện thoại!");
            txtPhone.requestFocus();
            return false;
        }
        if (!ValidationUtil.isValidPhone(txtPhone.getText())) {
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

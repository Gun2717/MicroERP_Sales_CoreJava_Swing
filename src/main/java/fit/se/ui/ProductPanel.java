package fit.se.ui;

import fit.se.model.Product;
import fit.se.service.ProductService;
import fit.se.util.ValidationUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductPanel extends JPanel {
    private ProductService productService;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtCategory, txtPrice, txtStock, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;
    private JComboBox<String> cbCategory;

    public ProductPanel() throws Exception {
        this.productService = new ProductService();
        initComponents();
        loadProducts();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel nhập liệu
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);

        // Bảng hiển thị
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Tên sản phẩm:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        txtName = new JTextField(30);
        panel.add(txtName, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        panel.add(new JLabel("Danh mục:"), gbc);
        gbc.gridx = 4;
        txtCategory = new JTextField(15);
        panel.add(txtCategory, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("Giá (VNĐ):"), gbc);
        gbc.gridx = 1;
        txtPrice = new JTextField(15);
        panel.add(txtPrice, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Tồn kho:"), gbc);
        gbc.gridx = 3;
        txtStock = new JTextField(10);
        panel.add(txtStock, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAdd = new JButton("➕ Thêm");
        btnUpdate = new JButton("✏️ Cập nhật");
        btnDelete = new JButton("🗑️ Xóa");
        btnClear = new JButton("🔄 Làm mới");

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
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
        panel.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("🔍 Tìm kiếm:"));
        txtSearch = new JTextField(25);
        txtSearch.addActionListener(e -> searchProducts());
        btnSearch = new JButton("Tìm");
        btnSearch.addActionListener(e -> searchProducts());
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        panel.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Tên sản phẩm", "Danh mục", "Giá (VNĐ)", "Tồn kho"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setRowHeight(25);
        productTable.getTableHeader().setReorderingAllowed(false);

        // Set column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(productTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    public void loadProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            tableModel.setRowCount(0);

            for (Product product : products) {
                Object[] row = {
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        String.format("%,.0f", product.getPrice()),
                        product.getStock()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void addProduct() {
        try {
            if (!validateInput()) {
                return;
            }

            Product product = new Product();
            product.setName(txtName.getText().trim());
            product.setCategory(txtCategory.getText().trim());
            product.setPrice(new BigDecimal(txtPrice.getText().trim()));
            product.setStock(Integer.parseInt(txtStock.getText().trim()));

            if (productService.addProduct(product)) {
                showInfo("Thêm sản phẩm thành công!");
                loadProducts();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void updateProduct() {
        try {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn sản phẩm cần cập nhật!");
                return;
            }

            if (!validateInput()) {
                return;
            }

            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Product product = new Product();
            product.setId(id);
            product.setName(txtName.getText().trim());
            product.setCategory(txtCategory.getText().trim());
            product.setPrice(new BigDecimal(txtPrice.getText().trim()));
            product.setStock(Integer.parseInt(txtStock.getText().trim()));

            if (productService.updateProduct(product)) {
                showInfo("Cập nhật sản phẩm thành công!");
                loadProducts();
                clearForm();
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        try {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Vui lòng chọn sản phẩm cần xóa!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa sản phẩm này?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                if (productService.deleteProduct(id)) {
                    showInfo("Xóa sản phẩm thành công!");
                    loadProducts();
                    clearForm();
                }
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void searchProducts() {
        try {
            String keyword = txtSearch.getText().trim();
            if (keyword.isEmpty()) {
                loadProducts();
                return;
            }

            List<Product> products = productService.searchProducts(keyword);
            tableModel.setRowCount(0);

            for (Product product : products) {
                Object[] row = {
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        String.format("%,.0f", product.getPrice()),
                        product.getStock()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    private void fillFormFromTable() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtCategory.setText(tableModel.getValueAt(selectedRow, 2).toString());
            String priceStr = tableModel.getValueAt(selectedRow, 3).toString().replace(",", "");
            txtPrice.setText(priceStr);
            txtStock.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtCategory.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        txtSearch.setText("");
        productTable.clearSelection();
    }

    private boolean validateInput() {
        if (ValidationUtil.isEmpty(txtName.getText())) {
            showWarning("Vui lòng nhập tên sản phẩm!");
            txtName.requestFocus();
            return false;
        }
        if (ValidationUtil.isEmpty(txtPrice.getText())) {
            showWarning("Vui lòng nhập giá!");
            txtPrice.requestFocus();
            return false;
        }
        if (!ValidationUtil.isValidPrice(txtPrice.getText())) {
            showWarning("Giá không hợp lệ!");
            txtPrice.requestFocus();
            return false;
        }
        if (ValidationUtil.isEmpty(txtStock.getText())) {
            showWarning("Vui lòng nhập số lượng tồn kho!");
            txtStock.requestFocus();
            return false;
        }
        if (!ValidationUtil.isValidInteger(txtStock.getText())) {
            showWarning("Số lượng tồn kho không hợp lệ!");
            txtStock.requestFocus();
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

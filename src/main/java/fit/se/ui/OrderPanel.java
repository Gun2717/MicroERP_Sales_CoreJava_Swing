package fit.se.ui;

import fit.se.model.*;
import fit.se.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderPanel extends JPanel {
    private OrderService orderService;
    private CustomerService customerService;
    private ProductService productService;

    private JTable orderTable, orderDetailTable;
    private DefaultTableModel orderTableModel, detailTableModel;
    private JComboBox<String> cbCustomer, cbProduct;
    private JSpinner spinQuantity;
    private JTextArea txtOrderDetails;
    private JLabel lblTotal;
    private JButton btnAddToCart, btnCreateOrder, btnViewDetail, btnCancel;

    private Order currentOrder;
    private List<Customer> customers;
    private List<Product> products;

    public OrderPanel() throws Exception {
        this.orderService = new OrderService();
        this.customerService = new CustomerService();
        this.productService = new ProductService();
        this.currentOrder = new Order();
        initComponents();
        loadData();
        loadOrders();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Split pane: Tạo đơn bên trái, Danh sách đơn bên phải
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(createOrderCreationPanel());
        splitPane.setRightComponent(createOrderListPanel());
        splitPane.setDividerLocation(500);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createOrderCreationPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Tạo đơn hàng mới"));

        // Form nhập
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Khách hàng
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        cbCustomer = new JComboBox<>();
        formPanel.add(cbCustomer, gbc);

        // Sản phẩm
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Sản phẩm:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        cbProduct = new JComboBox<>();
        formPanel.add(cbProduct, gbc);

        // Số lượng
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 1;
        spinQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        formPanel.add(spinQuantity, gbc);

        // Button thêm vào giỏ
        gbc.gridx = 2;
        btnAddToCart = new JButton("🛒 Thêm vào giỏ");
        btnAddToCart.addActionListener(e -> addToCart());
        formPanel.add(btnAddToCart, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        // Giỏ hàng (Detail table)
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Giỏ hàng"));

        String[] columns = {"Sản phẩm", "Đơn giá", "SL", "Thành tiền"};
        detailTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderDetailTable = new JTable(detailTableModel);
        orderDetailTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(orderDetailTable);
        cartPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel: Total và buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());

        lblTotal = new JLabel("Tổng tiền: 0 VNĐ");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        bottomPanel.add(lblTotal, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnCreateOrder = new JButton("✅ Tạo đơn hàng");
        btnCreateOrder.setPreferredSize(new Dimension(140, 30));
        btnCreateOrder.addActionListener(e -> createOrder());

        JButton btnClearCart = new JButton("🗑️ Xóa giỏ");
        btnClearCart.addActionListener(e -> clearCart());

        buttonPanel.add(btnClearCart);
        buttonPanel.add(btnCreateOrder);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        cartPanel.add(bottomPanel, BorderLayout.SOUTH);
        panel.add(cartPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrderListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Danh sách đơn hàng"));

        // Table
        String[] columns = {"ID", "Khách hàng", "Tổng tiền", "Ngày đặt", "Trạng thái"};
        orderTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderTableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setRowHeight(25);

        orderTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(orderTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnViewDetail = new JButton("👁️ Xem chi tiết");
        btnViewDetail.addActionListener(e -> viewOrderDetail());

        btnCancel = new JButton("❌ Hủy đơn");
        btnCancel.addActionListener(e -> cancelOrder());

        buttonPanel.add(btnViewDetail);
        buttonPanel.add(btnCancel);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        try {
            // Load customers
            customers = customerService.getAllCustomers();
            cbCustomer.removeAllItems();
            for (Customer customer : customers) {
                cbCustomer.addItem(customer.getId() + " - " + customer.getName());
            }

            // Load products
            products = productService.getAllProducts();
            cbProduct.removeAllItems();
            for (Product product : products) {
                cbProduct.addItem(product.getId() + " - " + product.getName() +
                        " (" + String.format("%,.0f", product.getPrice()) + " đ)");
            }
        } catch (Exception e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    public void loadOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            orderTableModel.setRowCount(0);

            for (Order order : orders) {
                String customerName = order.getCustomer() != null ?
                        order.getCustomer().getName() : "N/A";
                Object[] row = {
                        order.getId(),
                        customerName,
                        String.format("%,.0f", order.getTotalAmount()),
                        order.getOrderDate().toString().substring(0, 16),
                        order.getStatus()
                };
                orderTableModel.addRow(row);
            }
        } catch (Exception e) {
            showError("Lỗi tải đơn hàng: " + e.getMessage());
        }
    }

    private void addToCart() {
        try {
            if (cbCustomer.getSelectedIndex() == -1) {
                showWarning("Vui lòng chọn khách hàng!");
                return;
            }
            if (cbProduct.getSelectedIndex() == -1) {
                showWarning("Vui lòng chọn sản phẩm!");
                return;
            }

            // Get selected customer
            int customerIndex = cbCustomer.getSelectedIndex();
            Customer selectedCustomer = customers.get(customerIndex);
            currentOrder.setCustomer(selectedCustomer);

            // Get selected product
            int productIndex = cbProduct.getSelectedIndex();
            Product selectedProduct = products.get(productIndex);
            int quantity = (Integer) spinQuantity.getValue();

            // Check stock
            if (selectedProduct.getStock() < quantity) {
                showWarning("Không đủ hàng trong kho!\nTồn kho hiện tại: " +
                        selectedProduct.getStock());
                return;
            }

            // Add to cart
            OrderDetail detail = new OrderDetail(selectedProduct, quantity);
            currentOrder.addOrderDetail(detail);

            // Update table
            Object[] row = {
                    selectedProduct.getName(),
                    String.format("%,.0f", selectedProduct.getPrice()),
                    quantity,
                    String.format("%,.0f", detail.getSubtotal())
            };
            detailTableModel.addRow(row);

            // Update total
            updateTotal();

            showInfo("Đã thêm vào giỏ hàng!");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void createOrder() {
        try {
            if (currentOrder.getOrderDetails().isEmpty()) {
                showWarning("Giỏ hàng trống!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Xác nhận tạo đơn hàng với tổng tiền: " +
                            String.format("%,.0f", currentOrder.getTotalAmount()) + " VNĐ?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (orderService.createOrder(currentOrder)) {
                    showInfo("Tạo đơn hàng thành công!");
                    loadOrders();
                    clearCart();
                }
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void viewOrderDetail() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Vui lòng chọn đơn hàng!");
            return;
        }

        try {
            int orderId = (int) orderTableModel.getValueAt(selectedRow, 0);
            orderService.getOrderById(orderId).ifPresent(order -> {
                StringBuilder details = new StringBuilder();
                details.append("ĐƠN HÀNG #").append(order.getId()).append("\n\n");
                details.append("Khách hàng: ").append(order.getCustomer().getName()).append("\n");
                details.append("SĐT: ").append(order.getCustomer().getPhone()).append("\n");
                details.append("Ngày đặt: ").append(order.getOrderDate()).append("\n");
                details.append("Trạng thái: ").append(order.getStatus()).append("\n\n");
                details.append("CHI TIẾT:\n");
                details.append("─".repeat(50)).append("\n");

                for (OrderDetail detail : order.getOrderDetails()) {
                    details.append(String.format("%-30s x%3d  %,15.0f đ\n",
                            detail.getProduct().getName(),
                            detail.getQuantity(),
                            detail.getSubtotal()));
                }

                details.append("─".repeat(50)).append("\n");
                details.append(String.format("TỔNG CỘNG: %,20.0f VNĐ\n", order.getTotalAmount()));

                JTextArea textArea = new JTextArea(details.toString());
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(600, 400));

                JOptionPane.showMessageDialog(this, scrollPane,
                        "Chi tiết đơn hàng", JOptionPane.INFORMATION_MESSAGE);
            });
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void cancelOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Vui lòng chọn đơn hàng!");
            return;
        }

        try {
            int orderId = (int) orderTableModel.getValueAt(selectedRow, 0);
            String status = orderTableModel.getValueAt(selectedRow, 4).toString();

            if ("cancelled".equals(status)) {
                showWarning("Đơn hàng đã bị hủy trước đó!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn hủy đơn hàng này?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (orderService.updateOrderStatus(orderId, "cancelled")) {
                    showInfo("Đã hủy đơn hàng!");
                    loadOrders();
                }
            }
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }

    private void clearCart() {
        currentOrder = new Order();
        detailTableModel.setRowCount(0);
        updateTotal();
        cbCustomer.setSelectedIndex(-1);
        cbProduct.setSelectedIndex(-1);
        spinQuantity.setValue(1);
    }

    private void updateTotal() {
        currentOrder.calculateTotal();
        lblTotal.setText("Tổng tiền: " +
                String.format("%,.0f", currentOrder.getTotalAmount()) + " VNĐ");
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

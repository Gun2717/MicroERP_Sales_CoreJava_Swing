package fit.se.ui;

import fit.se.service.*;
import fit.se.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

public class ReportPanel extends JPanel {
    private OrderService orderService;
    private ProductService productService;
    private JLabel lblTotalOrders, lblTotalRevenue, lblTotalProducts;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbReportType;

    public ReportPanel() throws Exception {
        this.orderService = new OrderService();
        this.productService = new ProductService();
        initComponents();
        loadDashboard();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Dashboard panel (thống kê tổng quan)
        JPanel dashboardPanel = createDashboardPanel();
        add(dashboardPanel, BorderLayout.NORTH);

        // Report panel
        JPanel reportPanel = createReportPanel();
        add(reportPanel, BorderLayout.CENTER);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Thống kê tổng quan"));
        panel.setPreferredSize(new Dimension(0, 100));

        // Tổng đơn hàng
        JPanel orderPanel = createStatCard("📦 Tổng đơn hàng", "0");
        lblTotalOrders = (JLabel) ((JPanel) orderPanel.getComponent(1)).getComponent(0);
        panel.add(orderPanel);

        // Tổng doanh thu
        JPanel revenuePanel = createStatCard("💰 Tổng doanh thu", "0 VNĐ");
        lblTotalRevenue = (JLabel) ((JPanel) revenuePanel.getComponent(1)).getComponent(0);
        panel.add(revenuePanel);

        // Tổng sản phẩm
        JPanel productPanel = createStatCard("📊 Tổng sản phẩm", "0");
        lblTotalProducts = (JLabel) ((JPanel) productPanel.getComponent(1)).getComponent(0);
        panel.add(productPanel);

        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        panel.add(lblTitle, BorderLayout.NORTH);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        valuePanel.setBackground(new Color(240, 248, 255));
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", Font.BOLD, 20));
        lblValue.setForeground(new Color(0, 100, 200));
        valuePanel.add(lblValue);
        panel.add(valuePanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Báo cáo chi tiết"));

        // Top panel: Chọn loại báo cáo
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Loại báo cáo:"));

        cbReportType = new JComboBox<>(new String[]{
                "Sản phẩm bán chạy",
                "Đơn hàng gần đây",
                "Sản phẩm tồn kho thấp"
        });
        cbReportType.addActionListener(e -> loadReport());
        topPanel.add(cbReportType);

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.addActionListener(e -> {
            loadDashboard();
            loadReport();
        });
        topPanel.add(btnRefresh);

        panel.add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"STT", "Thông tin", "Giá trị"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(25);
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(350);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadDashboard() {
        try {
            // Tổng đơn hàng
            List<Order> orders = orderService.getAllOrders();
            lblTotalOrders.setText(String.valueOf(orders.size()));

            // Tổng doanh thu (chỉ tính đơn completed)
            BigDecimal totalRevenue = orders.stream()
                    .filter(o -> "completed".equals(o.getStatus()))
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotalRevenue.setText(String.format("%,.0f VNĐ", totalRevenue));

            // Tổng sản phẩm
            List<Product> products = productService.getAllProducts();
            lblTotalProducts.setText(String.valueOf(products.size()));

        } catch (Exception e) {
            showError("Lỗi tải dashboard: " + e.getMessage());
        }
    }

    private void loadReport() {
        try {
            tableModel.setRowCount(0);
            String reportType = (String) cbReportType.getSelectedItem();

            switch (reportType) {
                case "Sản phẩm bán chạy":
                    loadTopSellingProducts();
                    break;
                case "Đơn hàng gần đây":
                    loadRecentOrders();
                    break;
                case "Sản phẩm tồn kho thấp":
                    loadLowStockProducts();
                    break;
            }
        } catch (Exception e) {
            showError("Lỗi tải báo cáo: " + e.getMessage());
        }
    }

    private void loadTopSellingProducts() throws Exception {
        // Đếm số lượng bán của mỗi sản phẩm
        Map<Integer, Integer> productSales = new HashMap<>();
        Map<Integer, String> productNames = new HashMap<>();

        List<Order> orders = orderService.getAllOrders();
        for (Order order : orders) {
            if ("completed".equals(order.getStatus())) {
                for (OrderDetail detail : order.getOrderDetails()) {
                    int productId = detail.getProductId();
                    productSales.put(productId,
                            productSales.getOrDefault(productId, 0) + detail.getQuantity());
                    if (detail.getProduct() != null) {
                        productNames.put(productId, detail.getProduct().getName());
                    }
                }
            }
        }

        // Sắp xếp theo số lượng bán
        List<Map.Entry<Integer, Integer>> sortedList = new ArrayList<>(productSales.entrySet());
        sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // Hiển thị top 10
        int count = 0;
        for (Map.Entry<Integer, Integer> entry : sortedList) {
            if (count >= 10) break;
            Object[] row = {
                    ++count,
                    productNames.get(entry.getKey()),
                    entry.getValue() + " sản phẩm"
            };
            tableModel.addRow(row);
        }

        if (sortedList.isEmpty()) {
            tableModel.addRow(new Object[]{"-", "Chưa có dữ liệu", "-"});
        }
    }

    private void loadRecentOrders() throws Exception {
        List<Order> orders = orderService.getAllOrders();

        // Lấy 10 đơn gần nhất
        int count = 0;
        for (Order order : orders) {
            if (count >= 10) break;
            String customerName = order.getCustomer() != null ?
                    order.getCustomer().getName() : "N/A";
            Object[] row = {
                    ++count,
                    String.format("#%d - %s (%s)",
                            order.getId(), customerName, order.getStatus()),
                    String.format("%,.0f VNĐ", order.getTotalAmount())
            };
            tableModel.addRow(row);
        }

        if (orders.isEmpty()) {
            tableModel.addRow(new Object[]{"-", "Chưa có đơn hàng", "-"});
        }
    }

    private void loadLowStockProducts() throws Exception {
        List<Product> products = productService.getAllProducts();

        // Lọc sản phẩm có tồn kho < 10
        List<Product> lowStock = new ArrayList<>();
        for (Product product : products) {
            if (product.getStock() < 10) {
                lowStock.add(product);
            }
        }

        // Sắp xếp theo tồn kho tăng dần
        lowStock.sort(Comparator.comparingInt(Product::getStock));

        int count = 0;
        for (Product product : lowStock) {
            Object[] row = {
                    ++count,
                    product.getName(),
                    product.getStock() + " (⚠️ Cần nhập thêm)"
            };
            tableModel.addRow(row);
        }

        if (lowStock.isEmpty()) {
            tableModel.addRow(new Object[]{"-", "Tất cả sản phẩm đều đủ hàng", "✅"});
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

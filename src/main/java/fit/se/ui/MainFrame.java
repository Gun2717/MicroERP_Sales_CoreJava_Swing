package fit.se.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private ProductPanel productPanel;
    private CustomerPanel customerPanel;
    private OrderPanel orderPanel;
    private ReportPanel reportPanel;

    public MainFrame() {
        initComponents();
        setTitle("Hệ Thống Quản Lý Bán Hàng");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Icon và menu bar
        createMenuBar();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        try {
            productPanel = new ProductPanel();
            customerPanel = new CustomerPanel();
            orderPanel = new OrderPanel();
            reportPanel = new ReportPanel();

            tabbedPane.addTab("📦 Sản phẩm", productPanel);
            tabbedPane.addTab("👥 Khách hàng", customerPanel);
            tabbedPane.addTab("🛒 Đơn hàng", orderPanel);
            tabbedPane.addTab("📊 Báo cáo", reportPanel);

            add(tabbedPane);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khởi tạo: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Thoát");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        // Help menu
        JMenu helpMenu = new JMenu("Trợ giúp");
        JMenuItem aboutItem = new JMenuItem("Về chúng tôi");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Hệ Thống Quản Lý Bán Hàng\nVersion 1.0\n\n" +
                        "Developed with Java Swing & MariaDB",
                "Về chúng tôi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshAllPanels() {
        try {
            productPanel.loadProducts();
            customerPanel.loadCustomers();
            orderPanel.loadOrders();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

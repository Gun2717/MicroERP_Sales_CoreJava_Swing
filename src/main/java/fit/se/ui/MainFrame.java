package fit.se.ui;

import fit.se.model.Employee;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private ProductPanel productPanel;
    private CustomerPanel customerPanel;
    private OrderPanel orderPanel;
    private ReportPanel reportPanel;
    private EmployeePanel employeePanel;
    private Employee currentEmployee;

    public MainFrame(Employee employee) {
        this.currentEmployee = employee;
        initComponents();
        setTitle("Hệ Thống Quản Lý Bán Hàng - " + employee.getFullName());
        setSize(1300, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        createMenuBar();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        try {
            productPanel = new ProductPanel();
            customerPanel = new CustomerPanel();
            orderPanel = new OrderPanel(currentEmployee);
            reportPanel = new ReportPanel();

            tabbedPane.addTab("📦 Sản phẩm", productPanel);
            tabbedPane.addTab("👥 Khách hàng", customerPanel);
            tabbedPane.addTab("🛒 Đơn hàng", orderPanel);
            tabbedPane.addTab("📊 Báo cáo", reportPanel);

            // Chỉ admin mới thấy tab quản lý nhân viên
            if (currentEmployee.isAdmin()) {
                employeePanel = new EmployeePanel();
                tabbedPane.addTab("👨‍💼 Nhân viên", employeePanel);
            }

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

        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Đăng xuất");
        logoutItem.addActionListener(e -> logout());
        JMenuItem exitItem = new JMenuItem("Thoát");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Trợ giúp");
        JMenuItem aboutItem = new JMenuItem("Về chúng tôi");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn đăng xuất?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Hệ Thống Quản Lý Bán Hàng\nVersion 1.0\n\n" +
                        "Developed with Java Swing & MariaDB\n" +
                        "User: " + currentEmployee.getFullName() + " (" + currentEmployee.getRole() + ")",
                "Về chúng tôi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshAllPanels() {
        try {
            productPanel.loadProducts();
            customerPanel.loadCustomers();
            orderPanel.loadOrders();
            if (employeePanel != null) {
                employeePanel.loadEmployees();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

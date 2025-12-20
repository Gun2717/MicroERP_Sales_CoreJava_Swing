package fit.se;

import fit.se.database.DatabaseConnection;
import fit.se.ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            if (dbConn.testConnection()) {
                System.out.println("✓ Kết nối database thành công!");
            } else {
                JOptionPane.showMessageDialog(null,
                        "Không thể kết nối database!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Lỗi: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

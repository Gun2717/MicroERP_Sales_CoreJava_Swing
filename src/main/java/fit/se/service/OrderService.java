package fit.se.service;

import fit.se.dao.OrderDAO;
import fit.se.model.Order;
import fit.se.model.OrderDetail;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrderService {
    private OrderDAO orderDAO;
    private ProductService productService;

    public OrderService() throws SQLException {
        this.orderDAO = new OrderDAO();
        this.productService = new ProductService();
    }

    public boolean createOrder(Order order) throws SQLException {
        validateOrder(order);

        // Kiểm tra tồn kho
        for (OrderDetail detail : order.getOrderDetails()) {
            Optional<com.salesmanagement.model.Product> product =
                    productService.getProductById(detail.getProductId());
            if (product.isPresent()) {
                if (product.get().getStock() < detail.getQuantity()) {
                    throw new IllegalStateException(
                            "Không đủ hàng trong kho cho sản phẩm: " + product.get().getName());
                }
            } else {
                throw new IllegalArgumentException("Sản phẩm không tồn tại");
            }
        }

        // Tạo đơn hàng
        boolean result = orderDAO.insert(order);

        // Giảm tồn kho
        if (result) {
            for (OrderDetail detail : order.getOrderDetails()) {
                productService.reduceStock(detail.getProductId(), detail.getQuantity());
            }
        }

        return result;
    }

    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        return orderDAO.updateStatus(orderId, status);
    }

    public boolean deleteOrder(int id) throws SQLException {
        return orderDAO.delete(id);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.findAll();
    }

    public Optional<Order> getOrderById(int id) throws SQLException {
        return orderDAO.findById(id);
    }

    private void validateOrder(Order order) {
        if (order.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Phải chọn khách hàng");
        }
        if (order.getOrderDetails() == null || order.getOrderDetails().isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }
    }
}

package fit.se.dao;

import fit.se.database.DatabaseConnection;
import fit.se.model.Order;
import fit.se.model.OrderDetail;
import fit.se.model.Customer;
import fit.se.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAO {
    private Connection connection;
    private CustomerDAO customerDAO;
    private ProductDAO productDAO;

    public OrderDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.customerDAO = new CustomerDAO();
        this.productDAO = new ProductDAO();
    }

    public boolean insert(Order order) throws SQLException {
        connection.setAutoCommit(false);
        try {
            // Insert order
            String orderSql = "INSERT INTO orders (customer_id, total_amount, status) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, order.getCustomerId());
                stmt.setBigDecimal(2, order.getTotalAmount());
                stmt.setString(3, order.getStatus());

                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        order.setId(rs.getInt(1));
                    }
                }
            }

            // Insert order details
            String detailSql = "INSERT INTO order_details (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(detailSql)) {
                for (OrderDetail detail : order.getOrderDetails()) {
                    stmt.setInt(1, order.getId());
                    stmt.setInt(2, detail.getProductId());
                    stmt.setInt(3, detail.getQuantity());
                    stmt.setBigDecimal(4, detail.getUnitPrice());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM orders WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Order> findAll() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(extractOrderFromResultSet(rs));
            }
        }
        return orders;
    }

    public Optional<Order> findById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractOrderFromResultSet(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<OrderDetail> findOrderDetails(int orderId) throws SQLException {
        List<OrderDetail> details = new ArrayList<>();
        String sql = "SELECT od.*, p.name, p.price FROM order_details od " +
                "LEFT JOIN products p ON od.product_id = p.id WHERE od.order_id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderDetail detail = new OrderDetail();
                    detail.setId(rs.getInt("id"));
                    detail.setOrderId(rs.getInt("order_id"));
                    detail.setProductId(rs.getInt("product_id"));
                    detail.setQuantity(rs.getInt("quantity"));
                    detail.setUnitPrice(rs.getBigDecimal("unit_price"));
                    detail.calculateSubtotal();

                    Product product = new Product();
                    product.setId(rs.getInt("product_id"));
                    product.setName(rs.getString("name"));
                    product.setPrice(rs.getBigDecimal("price"));
                    detail.setProduct(product);

                    details.add(detail);
                }
            }
        }
        return details;
    }

    private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
        order.setStatus(rs.getString("status"));

        // Load customer
        customerDAO.findById(order.getCustomerId()).ifPresent(order::setCustomer);

        // Load order details
        try {
            order.setOrderDetails(findOrderDetails(order.getId()));
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return order;
    }
}

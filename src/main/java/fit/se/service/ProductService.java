package fit.se.service;

import fit.se.dao.ProductDAO;
import fit.se.model.Product;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService {
    private ProductDAO productDAO;

    public ProductService() throws SQLException {
        this.productDAO = new ProductDAO();
    }

    public boolean addProduct(Product product) throws SQLException {
        validateProduct(product);
        return productDAO.insert(product);
    }

    public boolean updateProduct(Product product) throws SQLException {
        validateProduct(product);
        return productDAO.update(product);
    }

    public boolean deleteProduct(int id) throws SQLException {
        return productDAO.delete(id);
    }

    public List<Product> getAllProducts() throws SQLException {
        return productDAO.findAll();
    }

    public Optional<Product> getProductById(int id) throws SQLException {
        return productDAO.findById(id);
    }

    public List<Product> searchProducts(String keyword) throws SQLException {
        return productDAO.searchByName(keyword);
    }

    public List<String> getAllCategories() throws SQLException {
        return productDAO.getAllCategories();
    }

    public boolean reduceStock(int productId, int quantity) throws SQLException {
        Optional<Product> optProduct = productDAO.findById(productId);
        if (optProduct.isPresent()) {
            Product product = optProduct.get();
            if (product.getStock() >= quantity) {
                product.setStock(product.getStock() - quantity);
                return productDAO.update(product);
            } else {
                throw new IllegalStateException("Không đủ hàng trong kho");
            }
        }
        return false;
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (product.getPrice() == null || product.getPrice().doubleValue() <= 0) {
            throw new IllegalArgumentException("Giá phải lớn hơn 0");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm");
        }
    }
}

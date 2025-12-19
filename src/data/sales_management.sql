-- Tạo database
CREATE DATABASE IF NOT EXISTS sales_management
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sales_management;

-- Bảng sản phẩm
CREATE TABLE products (
                          id INT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          category VARCHAR(50),
                          price DECIMAL(10,2) NOT NULL,
                          stock INT DEFAULT 0,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          INDEX idx_name (name),
                          INDEX idx_category (category)
) ENGINE=InnoDB;

-- Bảng khách hàng
CREATE TABLE customers (
                           id INT PRIMARY KEY AUTO_INCREMENT,
                           name VARCHAR(100) NOT NULL,
                           phone VARCHAR(20),
                           email VARCHAR(100),
                           address TEXT,
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           INDEX idx_phone (phone)
) ENGINE=InnoDB;

-- Bảng đơn hàng
CREATE TABLE orders (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        customer_id INT,
                        total_amount DECIMAL(10,2),
                        order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        status VARCHAR(20) DEFAULT 'pending',
                        FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
                        INDEX idx_customer (customer_id),
                        INDEX idx_date (order_date),
                        INDEX idx_status (status)
) ENGINE=InnoDB;

-- Bảng chi tiết đơn hàng
CREATE TABLE order_details (
                               id INT PRIMARY KEY AUTO_INCREMENT,
                               order_id INT NOT NULL,
                               product_id INT,
                               quantity INT NOT NULL,
                               unit_price DECIMAL(10,2) NOT NULL,
                               FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                               FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL,
                               INDEX idx_order (order_id),
                               INDEX idx_product (product_id)
) ENGINE=InnoDB;

-- Dữ liệu mẫu
INSERT INTO products (name, category, price, stock) VALUES
                                                        ('Laptop Dell XPS 13', 'Laptop', 25000000, 10),
                                                        ('iPhone 15 Pro', 'Điện thoại', 28000000, 15),
                                                        ('Samsung Galaxy S24', 'Điện thoại', 22000000, 20),
                                                        ('MacBook Air M2', 'Laptop', 30000000, 8),
                                                        ('iPad Pro 12.9', 'Máy tính bảng', 25000000, 12),
                                                        ('AirPods Pro', 'Phụ kiện', 5500000, 30),
                                                        ('Chuột Logitech MX Master 3', 'Phụ kiện', 2200000, 25),
                                                        ('Bàn phím Keychron K2', 'Phụ kiện', 2000000, 18);

INSERT INTO customers (name, phone, email, address) VALUES
                                                        ('Nguyễn Văn A', '0901234567', 'nguyenvana@gmail.com', '123 Lê Lợi, Q1, HCM'),
                                                        ('Trần Thị B', '0912345678', 'tranthib@gmail.com', '456 Nguyễn Huệ, Q1, HCM'),
                                                        ('Lê Văn C', '0923456789', 'levanc@gmail.com', '789 Hai Bà Trưng, Q3, HCM'),
                                                        ('Phạm Thị D', '0934567890', 'phamthid@gmail.com', '321 Võ Văn Tần, Q3, HCM'),
                                                        ('Hoàng Văn E', '0945678901', 'hoangvane@gmail.com', '654 Điện Biên Phủ, Q10, HCM');

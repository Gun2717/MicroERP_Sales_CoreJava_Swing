package fit.se.service;

import fit.se.dao.CustomerDAO;
import fit.se.model.Customer;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CustomerService {
    private CustomerDAO customerDAO;

    public CustomerService() throws SQLException {
        this.customerDAO = new CustomerDAO();
    }

    public boolean addCustomer(Customer customer) throws SQLException {
        validateCustomer(customer);
        return customerDAO.insert(customer);
    }

    public boolean updateCustomer(Customer customer) throws SQLException {
        validateCustomer(customer);
        return customerDAO.update(customer);
    }

    public boolean deleteCustomer(int id) throws SQLException {
        return customerDAO.delete(id);
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.findAll();
    }

    public Optional<Customer> getCustomerById(int id) throws SQLException {
        return customerDAO.findById(id);
    }

    public List<Customer> searchCustomers(String keyword) throws SQLException {
        return customerDAO.searchByName(keyword);
    }

    private void validateCustomer(Customer customer) {
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống");
        }
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
    }
}

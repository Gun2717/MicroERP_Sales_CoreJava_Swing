package fit.se.service;

import fit.se.dao.EmployeeDAO;
import fit.se.model.Employee;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EmployeeService {
    private EmployeeDAO employeeDAO;

    public EmployeeService() throws SQLException {
        this.employeeDAO = new EmployeeDAO();
    }

    public Optional<Employee> login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username không được để trống");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password không được để trống");
        }
        return employeeDAO.login(username, password);
    }

    public boolean addEmployee(Employee employee) throws SQLException {
        validateEmployee(employee);
        return employeeDAO.insert(employee);
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        validateEmployee(employee);
        return employeeDAO.update(employee);
    }

    public boolean deleteEmployee(int id) throws SQLException {
        return employeeDAO.delete(id);
    }

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeDAO.findAll();
    }

    public Optional<Employee> getEmployeeById(int id) throws SQLException {
        return employeeDAO.findById(id);
    }

    private void validateEmployee(Employee employee) {
        if (employee.getUsername() == null || employee.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username không được để trống");
        }
        if (employee.getPassword() == null || employee.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password không được để trống");
        }
        if (employee.getFullName() == null || employee.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống");
        }
    }
}

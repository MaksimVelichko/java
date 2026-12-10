package com.example.timetracking.repository.jdbc;

import com.example.timetracking.model.Employee;
import com.example.timetracking.repository.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реализация репозитория сотрудников.
 */
public class JdbcEmployeeRepository implements Repository<Employee> {

    private final JdbcRepositorySupport jdbc;

    public JdbcEmployeeRepository(DatabaseManager db) {
        this.jdbc = new JdbcRepositorySupport(db);
    }

    @Override
    public Employee save(Employee entity) {
        String sql = "INSERT INTO employees (full_name, hourly_rate) VALUES (?, ?)";
        int id = jdbc.insertAndReturnId(sql, ps -> {
            ps.setString(1, entity.getFullName());
            ps.setBigDecimal(2, entity.getHourlyRate());
        });
        entity.setId(id);
        return entity;
    }

    @Override
    public Optional<Employee> findById(int id) {
        String sql = "SELECT id, full_name, hourly_rate FROM employees WHERE id = ?";
        return jdbc.queryOne(sql, ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public List<Employee> findAll() {
        String sql = "SELECT id, full_name, hourly_rate FROM employees ORDER BY id";
        return jdbc.queryList(sql, this::mapRow);
    }

    @Override
    public boolean update(Employee entity) {
        if (entity.getId() <= 0) {
            return false;
        }
        String sql = "UPDATE employees SET full_name = ?, hourly_rate = ? WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> {
            ps.setString(1, entity.getFullName());
            ps.setBigDecimal(2, entity.getHourlyRate());
            ps.setInt(3, entity.getId());
        });
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> ps.setInt(1, id));
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee employee = new Employee(
                rs.getString("full_name"),
                rs.getBigDecimal("hourly_rate"));
        employee.setId(rs.getInt("id"));
        return employee;
    }
}

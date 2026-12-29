package com.example.timetracking.repository.jdbc;

import com.example.timetracking.model.Absence;
import com.example.timetracking.repository.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реализация репозитория отсутствий.
 */
public class JdbcAbsenceRepository implements Repository<Absence> {

    private final JdbcRepositorySupport jdbc;

    public JdbcAbsenceRepository(DatabaseManager db) {
        this.jdbc = new JdbcRepositorySupport(db);
    }

    @Override
    public Absence save(Absence entity) {
        String sql = "INSERT INTO absences (employee_id, start_date, end_date, reason) VALUES (?, ?, ?, ?)";
        int id = jdbc.insertAndReturnId(sql, ps -> {
            ps.setInt(1, entity.getEmployeeId());
            ps.setDate(2, Date.valueOf(entity.getStartDate()));
            ps.setDate(3, Date.valueOf(entity.getEndDate()));
            ps.setString(4, entity.getReason());
        });
        entity.setId(id);
        return entity;
    }

    @Override
    public Optional<Absence> findById(int id) {
        String sql = "SELECT id, employee_id, start_date, end_date, reason FROM absences WHERE id = ?";
        return jdbc.queryOne(sql, ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public List<Absence> findAll() {
        String sql = "SELECT id, employee_id, start_date, end_date, reason FROM absences ORDER BY id";
        return jdbc.queryList(sql, this::mapRow);
    }

    @Override
    public boolean update(Absence entity) {
        if (entity.getId() <= 0) {
            return false;
        }
        String sql = "UPDATE absences SET employee_id = ?, start_date = ?, end_date = ?, reason = ? WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> {
            ps.setInt(1, entity.getEmployeeId());
            ps.setDate(2, Date.valueOf(entity.getStartDate()));
            ps.setDate(3, Date.valueOf(entity.getEndDate()));
            ps.setString(4, entity.getReason());
            ps.setInt(5, entity.getId());
        });
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM absences WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> ps.setInt(1, id));
    }

    private Absence mapRow(ResultSet rs) throws SQLException {
        Absence absence = new Absence(
                rs.getInt("employee_id"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getString("reason"));
        absence.setId(rs.getInt("id"));
        return absence;
    }
}

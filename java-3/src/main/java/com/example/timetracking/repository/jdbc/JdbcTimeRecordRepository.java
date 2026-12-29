package com.example.timetracking.repository.jdbc;

import com.example.timetracking.model.TimeRecord;
import com.example.timetracking.repository.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реализация репозитория записей учёта времени.
 */
public class JdbcTimeRecordRepository implements Repository<TimeRecord> {

    private final JdbcRepositorySupport jdbc;

    public JdbcTimeRecordRepository(DatabaseManager db) {
        this.jdbc = new JdbcRepositorySupport(db);
    }

    @Override
    public TimeRecord save(TimeRecord entity) {
        String sql = "INSERT INTO time_records (employee_id, record_date, hours) VALUES (?, ?, ?)";
        int id = jdbc.insertAndReturnId(sql, ps -> {
            ps.setInt(1, entity.getEmployeeId());
            ps.setDate(2, Date.valueOf(entity.getDate()));
            ps.setDouble(3, entity.getHours());
        });
        entity.setId(id);
        return entity;
    }

    @Override
    public Optional<TimeRecord> findById(int id) {
        String sql = "SELECT id, employee_id, record_date, hours FROM time_records WHERE id = ?";
        return jdbc.queryOne(sql, ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public List<TimeRecord> findAll() {
        String sql = "SELECT id, employee_id, record_date, hours FROM time_records ORDER BY id";
        return jdbc.queryList(sql, this::mapRow);
    }

    @Override
    public boolean update(TimeRecord entity) {
        if (entity.getId() <= 0) {
            return false;
        }
        String sql = "UPDATE time_records SET employee_id = ?, record_date = ?, hours = ? WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> {
            ps.setInt(1, entity.getEmployeeId());
            ps.setDate(2, Date.valueOf(entity.getDate()));
            ps.setDouble(3, entity.getHours());
            ps.setInt(4, entity.getId());
        });
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM time_records WHERE id = ?";
        return jdbc.executeUpdate(sql, ps -> ps.setInt(1, id));
    }

    private TimeRecord mapRow(ResultSet rs) throws SQLException {
        TimeRecord record = new TimeRecord(
                rs.getInt("employee_id"),
                rs.getDate("record_date").toLocalDate(),
                rs.getDouble("hours"));
        record.setId(rs.getInt("id"));
        return record;
    }
}

package com.example.timetracking.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Общие вспомогательные методы для выполнения JDBC-запросов без дублирования кода.
 */
final class JdbcRepositorySupport {

    @FunctionalInterface
    interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private final DatabaseManager db;

    JdbcRepositorySupport(DatabaseManager db) {
        this.db = db;
    }

    int insertAndReturnId(String sql, StatementBinder binder) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            binder.bind(ps);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new IllegalStateException("БД не вернула сгенерированный ID.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка вставки записи в БД.", e);
        }
    }

    <T> Optional<T> queryOne(String sql, StatementBinder binder, RowMapper<T> mapper) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper.map(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка чтения записи из БД.", e);
        }
    }

    <T> List<T> queryList(String sql, RowMapper<T> mapper) {
        List<T> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapper.map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка чтения списка записей из БД.", e);
        }
    }

    boolean executeUpdate(String sql, StatementBinder binder) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка обновления или удаления записи в БД.", e);
        }
    }
}

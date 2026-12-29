package com.example.timetracking.repository.jdbc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Управляет подключением к БД через JDBC и инициализацией схемы таблиц.
 */
public class DatabaseManager {

    private final String url;
    private final String user;
    private final String password;

    public DatabaseManager() {
        this("db.properties");
    }

    public DatabaseManager(String propertiesResource) {
        Properties props = loadProperties(propertiesResource);
        String driver = requireProperty(props, "jdbc.driver");
        this.url = requireProperty(props, "jdbc.url");
        this.user = props.getProperty("jdbc.user", "");
        this.password = props.getProperty("jdbc.password", "");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Не найден JDBC-драйвер: " + driver, e);
        }
    }

    /**
     * Открывает новое JDBC-соединение с базой данных.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Выполняет DDL-скрипт создания таблиц из ресурсов (schema.sql).
     */
    public void initSchema() {
        String sql = loadResourceText("schema.sql");
        String[] statements = sql.split(";");
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            for (String raw : statements) {
                String trimmed = raw.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка инициализации схемы БД.", e);
        }
    }

    /**
     * Удаляет все данные из таблиц в порядке, учитывающем внешние ключи.
     */
    public void clearAllData() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM time_records");
            statement.executeUpdate("DELETE FROM absences");
            statement.executeUpdate("DELETE FROM employees");
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка очистки таблиц БД.", e);
        }
    }

    private Properties loadProperties(String resourceName) {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Не найден файл настроек: " + resourceName);
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + resourceName, e);
        }
    }

    private String loadResourceText(String resourceName) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Не найден ресурс: " + resourceName);
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать ресурс " + resourceName, e);
        }
    }

    private String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Отсутствует обязательный параметр: " + key);
        }
        return value.trim();
    }
}

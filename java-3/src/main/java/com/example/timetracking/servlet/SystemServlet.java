package com.example.timetracking.servlet;

import com.example.timetracking.config.DemoDataSeeder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Служебный сервлет для проверки состояния сервера и управления демо-данными (/api/system/*).
 */
public class SystemServlet extends BaseJsonServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 1 && "health".equals(segments[0])) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("status", "UP");
                info.put("database", "H2 (JDBC)");
                info.put("employees", employeeService().findAll().size());
                info.put("absences", absenceService().findAll().size());
                info.put("timeRecords", timeRecordService().findAll().size());
                sendJson(resp, HttpServletResponse.SC_OK, info);
                return;
            }
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Маршрут не найден.");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 1 && "seed".equals(segments[0])) {
                boolean seeded = DemoDataSeeder.seedIfEmpty(
                        employeeService(), absenceService(), timeRecordService());
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("seeded", seeded);
                result.put("employees", employeeService().findAll().size());
                sendJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Маршрут не найден.");
        });
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 1 && "clear".equals(segments[0])) {
                databaseManager().clearAllData();
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("cleared", true);
                sendJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Маршрут не найден.");
        });
    }
}

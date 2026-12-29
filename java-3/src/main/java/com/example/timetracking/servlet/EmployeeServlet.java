package com.example.timetracking.servlet;

import com.example.timetracking.model.Employee;
import com.example.timetracking.model.TimeRecord;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP-сервлет управления сотрудниками (/api/employees/*).
 */
public class EmployeeServlet extends BaseJsonServlet {

    public static class EmployeeRequest {
        public String fullName;
        public BigDecimal hourlyRate;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 0) {
                sendJson(resp, HttpServletResponse.SC_OK, employeeService().findAll());
                return;
            }
            int id = parseId(segments[0]);
            if (segments.length == 1) {
                sendJson(resp, HttpServletResponse.SC_OK, employeeService().findById(id));
                return;
            }
            if (segments.length == 2) {
                switch (segments[1]) {
                    case "absences":
                        sendJson(resp, HttpServletResponse.SC_OK, absenceService().findByEmployee(id));
                        return;
                    case "time-records":
                        sendJson(resp, HttpServletResponse.SC_OK, buildRecordViews(id));
                        return;
                    case "report":
                        sendJson(resp, HttpServletResponse.SC_OK, buildReport(id));
                        return;
                    default:
                        break;
                }
            }
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Маршрут не найден.");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            if (pathSegments(req).length != 0) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Маршрут не найден.");
                return;
            }
            EmployeeRequest body = readBody(req, EmployeeRequest.class);
            Employee created = employeeService().create(body.fullName, body.hourlyRate);
            sendJson(resp, HttpServletResponse.SC_CREATED, created);
        });
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID сотрудника в пути.");
                return;
            }
            int id = parseId(segments[0]);
            EmployeeRequest body = readBody(req, EmployeeRequest.class);
            Employee updated = employeeService().update(id, body.fullName, body.hourlyRate);
            sendJson(resp, HttpServletResponse.SC_OK, updated);
        });
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID сотрудника в пути.");
                return;
            }
            int id = parseId(segments[0]);
            try {
                employeeService().delete(id);
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("deleted", true);
                result.put("id", id);
                sendJson(resp, HttpServletResponse.SC_OK, result);
            } catch (IllegalArgumentException e) {
                sendError(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
            }
        });
    }

    private List<Map<String, Object>> buildRecordViews(int employeeId) {
        List<TimeRecord> records = timeRecordService().findByEmployee(employeeId);
        List<Map<String, Object>> views = new ArrayList<>();
        for (TimeRecord record : records) {
            views.add(TimeRecordServlet.toView(record, timeRecordService().earnings(record)));
        }
        return views;
    }

    private Map<String, Object> buildReport(int employeeId) {
        Employee employee = employeeService().findById(employeeId);
        List<TimeRecord> records = timeRecordService().findByEmployee(employeeId);

        double totalHours = 0.0;
        BigDecimal totalEarnings = BigDecimal.ZERO.setScale(2);
        List<Map<String, Object>> recordViews = new ArrayList<>();

        for (TimeRecord record : records) {
            BigDecimal earnings = timeRecordService().earnings(record);
            totalHours += record.getHours();
            totalEarnings = totalEarnings.add(earnings);
            recordViews.add(TimeRecordServlet.toView(record, earnings));
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("employee", employee);
        report.put("records", recordViews);
        report.put("totalHours", totalHours);
        report.put("totalEarnings", totalEarnings);
        return report;
    }
}

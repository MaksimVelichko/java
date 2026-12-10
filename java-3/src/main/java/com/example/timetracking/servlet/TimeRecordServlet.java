package com.example.timetracking.servlet;

import com.example.timetracking.model.TimeRecord;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP-сервлет учёта рабочего времени (/api/time-records/*).
 */
public class TimeRecordServlet extends BaseJsonServlet {

    public static class TimeRecordRequest {
        public Integer employeeId;
        public LocalDate date;
        public Double hours;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 0) {
                String employeeIdParam = req.getParameter("employeeId");
                List<TimeRecord> records = (employeeIdParam != null && !employeeIdParam.trim().isEmpty())
                        ? timeRecordService().findByEmployee(parseId(employeeIdParam.trim()))
                        : timeRecordService().findAll();
                List<Map<String, Object>> views = new ArrayList<>();
                for (TimeRecord record : records) {
                    views.add(toView(record, timeRecordService().earnings(record)));
                }
                sendJson(resp, HttpServletResponse.SC_OK, views);
                return;
            }
            if (segments.length == 1) {
                int id = parseId(segments[0]);
                TimeRecord record = timeRecordService().findById(id);
                sendJson(resp, HttpServletResponse.SC_OK,
                        toView(record, timeRecordService().earnings(record)));
                return;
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
            TimeRecordRequest body = readBody(req, TimeRecordRequest.class);
            int employeeId = requirePositiveInt(body.employeeId, "employeeId");
            double hours = requireHours(body.hours);
            TimeRecord created = timeRecordService().create(employeeId, body.date, hours);
            sendJson(resp, HttpServletResponse.SC_CREATED,
                    toView(created, timeRecordService().earnings(created)));
        });
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID записи в пути.");
                return;
            }
            int id = parseId(segments[0]);
            TimeRecordRequest body = readBody(req, TimeRecordRequest.class);
            int employeeId = requirePositiveInt(body.employeeId, "employeeId");
            double hours = requireHours(body.hours);
            TimeRecord updated = timeRecordService().update(id, employeeId, body.date, hours);
            sendJson(resp, HttpServletResponse.SC_OK,
                    toView(updated, timeRecordService().earnings(updated)));
        });
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID записи в пути.");
                return;
            }
            int id = parseId(segments[0]);
            timeRecordService().delete(id);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("deleted", true);
            result.put("id", id);
            sendJson(resp, HttpServletResponse.SC_OK, result);
        });
    }

    static Map<String, Object> toView(TimeRecord record, BigDecimal earnings) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", record.getId());
        view.put("employeeId", record.getEmployeeId());
        view.put("date", record.getDate());
        view.put("hours", record.getHours());
        view.put("earnings", earnings);
        return view;
    }

    private double requireHours(Double hours) {
        if (hours == null) {
            throw new IllegalArgumentException("Поле hours обязательно.");
        }
        return hours;
    }
}

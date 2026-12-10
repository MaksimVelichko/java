package com.example.timetracking.servlet;

import com.example.timetracking.model.Absence;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP-сервлет управления отсутствиями (/api/absences/*).
 */
public class AbsenceServlet extends BaseJsonServlet {

    public static class AbsenceRequest {
        public Integer employeeId;
        public LocalDate startDate;
        public LocalDate endDate;
        public String reason;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length == 0) {
                String employeeIdParam = req.getParameter("employeeId");
                List<Absence> result = (employeeIdParam != null && !employeeIdParam.trim().isEmpty())
                        ? absenceService().findByEmployee(parseId(employeeIdParam.trim()))
                        : absenceService().findAll();
                sendJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }
            if (segments.length == 1) {
                int id = parseId(segments[0]);
                sendJson(resp, HttpServletResponse.SC_OK, absenceService().findById(id));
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
            AbsenceRequest body = readBody(req, AbsenceRequest.class);
            int employeeId = requirePositiveInt(body.employeeId, "employeeId");
            Absence created = absenceService().create(
                    employeeId, body.startDate, body.endDate, body.reason);
            sendJson(resp, HttpServletResponse.SC_CREATED, created);
        });
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID отсутствия в пути.");
                return;
            }
            int id = parseId(segments[0]);
            AbsenceRequest body = readBody(req, AbsenceRequest.class);
            int employeeId = requirePositiveInt(body.employeeId, "employeeId");
            Absence updated = absenceService().update(
                    id, employeeId, body.startDate, body.endDate, body.reason);
            sendJson(resp, HttpServletResponse.SC_OK, updated);
        });
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(resp, () -> {
            String[] segments = pathSegments(req);
            if (segments.length != 1) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Укажите ID отсутствия в пути.");
                return;
            }
            int id = parseId(segments[0]);
            absenceService().delete(id);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("deleted", true);
            result.put("id", id);
            sendJson(resp, HttpServletResponse.SC_OK, result);
        });
    }
}

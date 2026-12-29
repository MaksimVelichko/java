package com.example.timetracking.servlet;

import com.example.timetracking.config.AppContextListener;
import com.example.timetracking.repository.jdbc.DatabaseManager;
import com.example.timetracking.service.AbsenceService;
import com.example.timetracking.service.EmployeeService;
import com.example.timetracking.service.TimeRecordService;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Базовый сервлет с общими методами разбора JSON, параметров пути и обработки ошибок.
 */
public abstract class BaseJsonServlet extends HttpServlet {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter RU_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    protected static final ObjectMapper MAPPER = createMapper();

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule dateModule = new SimpleModule();
        dateModule.addSerializer(LocalDate.class, new StdSerializer<>(LocalDate.class) {
            @Override
            public void serialize(LocalDate value, JsonGenerator gen, SerializerProvider provider)
                    throws IOException {
                gen.writeString(value.format(ISO_DATE));
            }
        });
        dateModule.addDeserializer(LocalDate.class, new StdDeserializer<>(LocalDate.class) {
            @Override
            public LocalDate deserialize(JsonParser p, DeserializationContext ctxt)
                    throws IOException {
                String text = p.getValueAsString();
                if (text == null || text.trim().isEmpty()) {
                    return null;
                }
                return parseDate(text.trim());
            }
        });
        mapper.registerModule(dateModule);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value, ISO_DATE);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(value, RU_DATE);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "Некорректный формат даты '" + value
                                + "'. Используйте yyyy-MM-dd или dd.MM.yyyy.");
            }
        }
    }

    @FunctionalInterface
    protected interface ServletAction {
        void execute() throws IOException;
    }

    protected void handle(HttpServletResponse resp, ServletAction action) throws IOException {
        try {
            action.execute();
        } catch (NoSuchElementException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    protected <T> T readBody(HttpServletRequest req, Class<T> type) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        try {
            return MAPPER.readValue(req.getInputStream(), type);
        } catch (JsonProcessingException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) cause;
            }
            throw new IllegalArgumentException("Некорректный JSON в теле запроса: " + e.getOriginalMessage());
        }
    }

    protected void sendJson(HttpServletResponse resp, int status, Object payload) throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json; charset=UTF-8");
        MAPPER.writeValue(resp.getWriter(), payload);
    }

    protected void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("error", message);
        sendJson(resp, status, body);
    }

    protected String[] pathSegments(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return new String[0];
        }
        String trimmed = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isEmpty() ? new String[0] : trimmed.split("/");
    }

    protected int parseId(String raw) {
        try {
            int id = Integer.parseInt(raw);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID должен быть целым числом больше нуля.");
        }
    }

    protected int requirePositiveInt(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(
                    "Поле " + fieldName + " обязательно и должно быть больше нуля.");
        }
        return value;
    }

    protected DatabaseManager databaseManager() {
        return (DatabaseManager) getServletContext().getAttribute(AppContextListener.ATTR_DB);
    }

    protected EmployeeService employeeService() {
        return (EmployeeService) getServletContext().getAttribute(AppContextListener.ATTR_EMPLOYEE_SERVICE);
    }

    protected AbsenceService absenceService() {
        return (AbsenceService) getServletContext().getAttribute(AppContextListener.ATTR_ABSENCE_SERVICE);
    }

    protected TimeRecordService timeRecordService() {
        return (TimeRecordService) getServletContext().getAttribute(AppContextListener.ATTR_TIME_RECORD_SERVICE);
    }
}

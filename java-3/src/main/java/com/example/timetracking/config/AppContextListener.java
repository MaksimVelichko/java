package com.example.timetracking.config;

import com.example.timetracking.model.Absence;
import com.example.timetracking.model.Employee;
import com.example.timetracking.model.TimeRecord;
import com.example.timetracking.repository.Repository;
import com.example.timetracking.repository.jdbc.DatabaseManager;
import com.example.timetracking.repository.jdbc.JdbcAbsenceRepository;
import com.example.timetracking.repository.jdbc.JdbcEmployeeRepository;
import com.example.timetracking.repository.jdbc.JdbcTimeRecordRepository;
import com.example.timetracking.service.AbsenceService;
import com.example.timetracking.service.EmployeeService;
import com.example.timetracking.service.TimeRecordService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Инициализирует JDBC, схему БД, сервисы и демо-данные при старте контейнера сервлетов.
 */
public class AppContextListener implements ServletContextListener {

    public static final String ATTR_DB = "databaseManager";
    public static final String ATTR_EMPLOYEE_SERVICE = "employeeService";
    public static final String ATTR_ABSENCE_SERVICE = "absenceService";
    public static final String ATTR_TIME_RECORD_SERVICE = "timeRecordService";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        DatabaseManager db = new DatabaseManager();
        db.initSchema();

        Repository<Employee> employeeRepository = new JdbcEmployeeRepository(db);
        Repository<Absence> absenceRepository = new JdbcAbsenceRepository(db);
        Repository<TimeRecord> timeRecordRepository = new JdbcTimeRecordRepository(db);

        EmployeeService employeeService = new EmployeeService(
                employeeRepository, timeRecordRepository, absenceRepository);
        AbsenceService absenceService =
                new AbsenceService(absenceRepository, employeeRepository);
        TimeRecordService timeRecordService =
                new TimeRecordService(timeRecordRepository, employeeRepository);

        DemoDataSeeder.seedIfEmpty(employeeService, absenceService, timeRecordService);

        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute(ATTR_DB, db);
        ctx.setAttribute(ATTR_EMPLOYEE_SERVICE, employeeService);
        ctx.setAttribute(ATTR_ABSENCE_SERVICE, absenceService);
        ctx.setAttribute(ATTR_TIME_RECORD_SERVICE, timeRecordService);
    }
}

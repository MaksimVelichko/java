package com.example.timetracking;

import com.example.timetracking.controller.ConsoleController;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Точка входа и сборка приложения (версия 2: JDBC + H2).
 *
 * <p>Вместо in-memory хранилища создаются JDBC-репозитории.
 * Контроллер и сервисы по-прежнему зависят только от интерфейса Repository.</p>
 */
public class Main {

    public static void main(String[] args) {
        // Инициализация БД и схемы таблиц.
        DatabaseManager db = new DatabaseManager();
        db.initSchema();

        // Слой данных (вторая версия — JDBC + БД H2 без JPA/ORM).
        Repository<Employee> employeeRepository = new JdbcEmployeeRepository(db);
        Repository<Absence> absenceRepository = new JdbcAbsenceRepository(db);
        Repository<TimeRecord> timeRecordRepository = new JdbcTimeRecordRepository(db);

        // Слой бизнес-логики.
        EmployeeService employeeService = new EmployeeService(
                employeeRepository, timeRecordRepository, absenceRepository);
        AbsenceService absenceService =
                new AbsenceService(absenceRepository, employeeRepository);
        TimeRecordService timeRecordService =
                new TimeRecordService(timeRecordRepository, employeeRepository);

        // Загружаем демо-данные только при первом запуске (когда БД пуста).
        if (employeeRepository.findAll().isEmpty()) {
            loadDemoData(employeeService, absenceService, timeRecordService);
        }

        // Слой представления.
        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleController controller = new ConsoleController(
                    scanner, employeeService, absenceService, timeRecordService);
            controller.run();
        }
    }

    private static void loadDemoData(EmployeeService employeeService,
                                     AbsenceService absenceService,
                                     TimeRecordService timeRecordService) {
        Employee ivan = employeeService.create(
                "Иван Петров", new BigDecimal("500.00"));
        Employee maria = employeeService.create(
                "Мария Сидорова", new BigDecimal("650.50"));
        employeeService.create("Алексей Смирнов", new BigDecimal("420.00"));

        LocalDate today = LocalDate.now();
        absenceService.create(ivan.getId(),
                today.plusDays(7), today.plusDays(9), "Отпуск");

        timeRecordService.create(ivan.getId(), today.minusDays(1), 8.0);
        timeRecordService.create(ivan.getId(), today, 7.5);
        timeRecordService.create(maria.getId(), today, 6.0);
    }
}

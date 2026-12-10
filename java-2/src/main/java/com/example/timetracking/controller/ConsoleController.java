package com.example.timetracking.controller;

import com.example.timetracking.model.Absence;
import com.example.timetracking.model.Employee;
import com.example.timetracking.model.TimeRecord;
import com.example.timetracking.service.AbsenceService;
import com.example.timetracking.service.EmployeeService;
import com.example.timetracking.service.TimeRecordService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Слой контроллера: весь ввод и вывод командной строки.
 *
 * <p>Контроллер не содержит бизнес-правил и не работает с хранилищем напрямую:
 * он читает команды, вызывает сервисы и печатает результат.</p>
 */
public class ConsoleController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String LINE =
            "------------------------------------------------------------------";

    private final Scanner scanner;
    private final EmployeeService employeeService;
    private final AbsenceService absenceService;
    private final TimeRecordService timeRecordService;

    public ConsoleController(Scanner scanner,
                             EmployeeService employeeService,
                             AbsenceService absenceService,
                             TimeRecordService timeRecordService) {
        this.scanner = scanner;
        this.employeeService = employeeService;
        this.absenceService = absenceService;
        this.timeRecordService = timeRecordService;
    }

    public void run() {
        System.out.println("==========================================");
        System.out.println("  Учёт рабочего времени");
        System.out.println("==========================================");

        while (true) {
            System.out.println();
            System.out.println("--- Главное меню ---");
            System.out.println("1. Сотрудники (CRUD)");
            System.out.println("2. Отсутствия (CRUD)");
            System.out.println("3. Учёт времени (CRUD)");
            System.out.println("0. Выход");

            String choice = readLine("Выберите пункт: ");
            if (choice == null || choice.equals("0")) {
                break;
            }

            switch (choice) {
                case "1":
                    employeeMenu();
                    break;
                case "2":
                    absenceMenu();
                    break;
                case "3":
                    timeMenu();
                    break;
                default:
                    System.out.println("Ошибка: неизвестный пункт меню.");
            }
        }

        System.out.println("До свидания!");
    }

    // ==================== Сотрудники ====================

    private void employeeMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Сотрудники ---");
            System.out.println("1. Список");
            System.out.println("2. Создать");
            System.out.println("3. Найти по ID");
            System.out.println("4. Изменить");
            System.out.println("5. Удалить");
            System.out.println("0. Назад");

            String choice = readLine("Выберите пункт: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1":
                    safely(this::showEmployees);
                    break;
                case "2":
                    safely(this::createEmployee);
                    break;
                case "3":
                    safely(this::findEmployee);
                    break;
                case "4":
                    safely(this::updateEmployee);
                    break;
                case "5":
                    safely(this::deleteEmployee);
                    break;
                default:
                    System.out.println("Ошибка: неизвестный пункт меню.");
            }
        }
    }

    private void showEmployees() {
        List<Employee> employees = employeeService.findAll();
        if (employees.isEmpty()) {
            System.out.println("Сотрудников нет.");
            return;
        }

        System.out.println(LINE);
        System.out.printf(Locale.ROOT, "%-4s %-25s %10s%n", "ID", "ФИО", "Ставка");
        System.out.println(LINE);
        for (Employee employee : employees) {
            System.out.printf(Locale.ROOT, "%-4d %-25s %10.2f%n",
                    employee.getId(),
                    employee.getFullName(),
                    employee.getHourlyRate());
        }
        System.out.println(LINE);
    }

    private void createEmployee() {
        String fullName = readText("ФИО: ");
        if (fullName == null) {
            return;
        }
        BigDecimal rate = readRate("Ставка, руб./ч: ");
        if (rate == null) {
            return;
        }

        Employee employee = employeeService.create(fullName, rate);
        System.out.println("Создан сотрудник ID " + employee.getId() + ".");
    }

    private void findEmployee() {
        Integer id = readId("ID сотрудника: ");
        if (id == null) {
            return;
        }

        Employee employee = employeeService.findById(id);
        System.out.println("ID: " + employee.getId());
        System.out.println("ФИО: " + employee.getFullName());
        System.out.printf(Locale.ROOT, "Ставка: %.2f руб./ч%n",
                employee.getHourlyRate());
    }

    private void updateEmployee() {
        Integer id = readId("ID сотрудника: ");
        if (id == null) {
            return;
        }

        Employee employee = employeeService.findById(id);
        System.out.println("Сейчас: " + employee.getFullName()
                + ", ставка " + employee.getHourlyRate());

        String fullName = readText("Новое ФИО: ");
        if (fullName == null) {
            return;
        }
        BigDecimal rate = readRate("Новая ставка, руб./ч: ");
        if (rate == null) {
            return;
        }

        employeeService.update(id, fullName, rate);
        System.out.println("Сотрудник обновлён.");
    }

    private void deleteEmployee() {
        Integer id = readId("ID сотрудника: ");
        if (id == null) {
            return;
        }

        Employee employee = employeeService.findById(id);
        System.out.println("Будет удалён: " + employee.getFullName() + ".");
        if (!confirm("Удалить? (y/n): ")) {
            System.out.println("Отменено.");
            return;
        }

        employeeService.delete(id);
        System.out.println("Сотрудник удалён.");
    }

    // ==================== Отсутствия ====================

    private void absenceMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Отсутствия ---");
            System.out.println("1. Список");
            System.out.println("2. Создать");
            System.out.println("3. Найти по ID");
            System.out.println("4. Изменить");
            System.out.println("5. Удалить");
            System.out.println("0. Назад");

            String choice = readLine("Выберите пункт: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1":
                    safely(this::showAbsences);
                    break;
                case "2":
                    safely(this::createAbsence);
                    break;
                case "3":
                    safely(this::findAbsence);
                    break;
                case "4":
                    safely(this::updateAbsence);
                    break;
                case "5":
                    safely(this::deleteAbsence);
                    break;
                default:
                    System.out.println("Ошибка: неизвестный пункт меню.");
            }
        }
    }

    private void showAbsences() {
        List<Absence> absences = absenceService.findAll();
        if (absences.isEmpty()) {
            System.out.println("Отсутствий нет.");
            return;
        }

        System.out.println(LINE);
        System.out.printf(Locale.ROOT, "%-4s %-25s %-12s %-12s %5s %s%n",
                "ID", "Сотрудник", "Начало", "Окончание", "Дней", "Причина");
        System.out.println(LINE);
        for (Absence absence : absences) {
            Employee employee = employeeService.findById(absence.getEmployeeId());
            System.out.printf(Locale.ROOT, "%-4d %-25s %-12s %-12s %5d %s%n",
                    absence.getId(),
                    employee.getFullName(),
                    absence.getStartDate().format(DATE_FORMAT),
                    absence.getEndDate().format(DATE_FORMAT),
                    absence.getDays(),
                    absence.getReason());
        }
        System.out.println(LINE);
    }

    private void createAbsence() {
        Integer employeeId = readId("ID сотрудника: ");
        if (employeeId == null) {
            return;
        }
        LocalDate startDate = readDate("Дата начала (дд.ММ.гггг): ");
        if (startDate == null) {
            return;
        }
        LocalDate endDate = readDate("Дата окончания (дд.ММ.гггг): ");
        if (endDate == null) {
            return;
        }
        String reason = readText("Причина: ");
        if (reason == null) {
            return;
        }

        Absence absence = absenceService.create(
                employeeId, startDate, endDate, reason);
        System.out.println("Создано отсутствие ID " + absence.getId() + ".");
    }

    private void findAbsence() {
        Integer id = readId("ID отсутствия: ");
        if (id == null) {
            return;
        }

        printAbsence(absenceService.findById(id));
    }

    private void updateAbsence() {
        Integer id = readId("ID отсутствия: ");
        if (id == null) {
            return;
        }

        Absence absence = absenceService.findById(id);
        Employee current = employeeService.findById(absence.getEmployeeId());
        System.out.println("Сейчас: " + current.getFullName()
                + ", " + absence.getStartDate().format(DATE_FORMAT)
                + " — " + absence.getEndDate().format(DATE_FORMAT)
                + ", " + absence.getReason());

        Integer employeeId = readId("Новый ID сотрудника: ");
        if (employeeId == null) {
            return;
        }
        LocalDate startDate = readDate("Новая дата начала (дд.ММ.гггг): ");
        if (startDate == null) {
            return;
        }
        LocalDate endDate = readDate("Новая дата окончания (дд.ММ.гггг): ");
        if (endDate == null) {
            return;
        }
        String reason = readText("Новая причина: ");
        if (reason == null) {
            return;
        }

        absenceService.update(id, employeeId, startDate, endDate, reason);
        System.out.println("Отсутствие обновлено.");
    }

    private void deleteAbsence() {
        Integer id = readId("ID отсутствия: ");
        if (id == null) {
            return;
        }

        printAbsence(absenceService.findById(id));
        if (!confirm("Удалить? (y/n): ")) {
            System.out.println("Отменено.");
            return;
        }

        absenceService.delete(id);
        System.out.println("Отсутствие удалено.");
    }

    private void printAbsence(Absence absence) {
        Employee employee = employeeService.findById(absence.getEmployeeId());
        System.out.println("ID: " + absence.getId());
        System.out.println("Сотрудник: " + employee.getFullName()
                + " (ID " + employee.getId() + ")");
        System.out.println("Начало: " + absence.getStartDate().format(DATE_FORMAT));
        System.out.println("Окончание: " + absence.getEndDate().format(DATE_FORMAT));
        System.out.println("Дней: " + absence.getDays());
        System.out.println("Причина: " + absence.getReason());
    }

    // ==================== Учёт времени ====================

    private void timeMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Учёт времени ---");
            System.out.println("1. Список");
            System.out.println("2. Создать");
            System.out.println("3. Найти по ID");
            System.out.println("4. Изменить");
            System.out.println("5. Удалить");
            System.out.println("6. Отчёт по сотруднику");
            System.out.println("0. Назад");

            String choice = readLine("Выберите пункт: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1":
                    safely(this::showTimeRecords);
                    break;
                case "2":
                    safely(this::createTimeRecord);
                    break;
                case "3":
                    safely(this::findTimeRecord);
                    break;
                case "4":
                    safely(this::updateTimeRecord);
                    break;
                case "5":
                    safely(this::deleteTimeRecord);
                    break;
                case "6":
                    safely(this::showReport);
                    break;
                default:
                    System.out.println("Ошибка: неизвестный пункт меню.");
            }
        }
    }

    private void showTimeRecords() {
        List<TimeRecord> records = timeRecordService.findAll();
        if (records.isEmpty()) {
            System.out.println("Записей нет.");
            return;
        }

        System.out.println(LINE);
        System.out.printf(Locale.ROOT, "%-4s %-25s %-12s %7s %10s%n",
                "ID", "Сотрудник", "Дата", "Часы", "Заработок");
        System.out.println(LINE);

        for (TimeRecord record : records) {
            Employee employee = employeeService.findById(record.getEmployeeId());
            System.out.printf(Locale.ROOT, "%-4d %-25s %-12s %7.2f %10.2f%n",
                    record.getId(),
                    employee.getFullName(),
                    record.getDate().format(DATE_FORMAT),
                    record.getHours(),
                    timeRecordService.earnings(record));
        }
        System.out.println(LINE);
    }

    private void createTimeRecord() {
        Integer employeeId = readId("ID сотрудника: ");
        if (employeeId == null) {
            return;
        }
        LocalDate date = readDate("Дата (дд.ММ.гггг): ");
        if (date == null) {
            return;
        }
        Double hours = readHours("Отработано часов: ");
        if (hours == null) {
            return;
        }

        TimeRecord record = timeRecordService.create(employeeId, date, hours);
        System.out.println("Создана запись ID " + record.getId() + ".");
    }

    private void findTimeRecord() {
        Integer id = readId("ID записи: ");
        if (id == null) {
            return;
        }

        printTimeRecord(timeRecordService.findById(id));
    }

    private void updateTimeRecord() {
        Integer id = readId("ID записи: ");
        if (id == null) {
            return;
        }

        TimeRecord record = timeRecordService.findById(id);
        System.out.println("Сейчас: сотрудник " + record.getEmployeeId()
                + ", " + record.getDate().format(DATE_FORMAT)
                + ", " + record.getHours() + " ч.");

        Integer employeeId = readId("Новый ID сотрудника: ");
        if (employeeId == null) {
            return;
        }
        LocalDate date = readDate("Новая дата (дд.ММ.гггг): ");
        if (date == null) {
            return;
        }
        Double hours = readHours("Новое количество часов: ");
        if (hours == null) {
            return;
        }

        timeRecordService.update(id, employeeId, date, hours);
        System.out.println("Запись обновлена.");
    }

    private void deleteTimeRecord() {
        Integer id = readId("ID записи: ");
        if (id == null) {
            return;
        }

        printTimeRecord(timeRecordService.findById(id));
        if (!confirm("Удалить? (y/n): ")) {
            System.out.println("Отменено.");
            return;
        }

        timeRecordService.delete(id);
        System.out.println("Запись удалена.");
    }

    private void showReport() {
        Integer employeeId = readId("ID сотрудника: ");
        if (employeeId == null) {
            return;
        }

        Employee employee = employeeService.findById(employeeId);
        List<TimeRecord> records = timeRecordService.findByEmployee(employeeId);

        System.out.println();
        System.out.println("Отчёт: " + employee.getFullName()
                + ", ставка " + employee.getHourlyRate() + " руб./ч");

        double totalHours = 0.0;
        BigDecimal totalEarnings = BigDecimal.ZERO.setScale(2);

        for (TimeRecord record : records) {
            BigDecimal earnings = timeRecordService.earnings(record);
            totalHours += record.getHours();
            totalEarnings = totalEarnings.add(earnings);

            System.out.printf(Locale.ROOT, "%s — %.2f ч — %.2f руб.%n",
                    record.getDate().format(DATE_FORMAT),
                    record.getHours(),
                    earnings);
        }

        System.out.printf(Locale.ROOT, "Итого: %.2f ч, %.2f руб.%n",
                totalHours, totalEarnings);
    }

    private void printTimeRecord(TimeRecord record) {
        Employee employee = employeeService.findById(record.getEmployeeId());
        System.out.println("ID: " + record.getId());
        System.out.println("Сотрудник: " + employee.getFullName()
                + " (ID " + employee.getId() + ")");
        System.out.println("Дата: " + record.getDate().format(DATE_FORMAT));
        System.out.printf(Locale.ROOT, "Часы: %.2f%n", record.getHours());
        System.out.printf(Locale.ROOT, "Заработок: %.2f руб.%n",
                timeRecordService.earnings(record));
    }

    // ==================== Ввод и вывод ====================

    /**
     * Выполняет действие и переводит ошибки бизнес-логики в текст для пользователя.
     */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | NoSuchElementException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    private String readText(String prompt) {
        String value = readLine(prompt);
        if (value == null) {
            return null;
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Значение не может быть пустым.");
        }
        return value;
    }

    /**
     * Возвращает null при конце ввода.
     */
    private Integer readId(String prompt) {
        String value = readLine(prompt);
        if (value == null) {
            return null;
        }
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "ID должен быть целым числом больше нуля.");
        }
    }

    private LocalDate readDate(String prompt) {
        String value = readLine(prompt);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Дата должна быть в формате дд.ММ.гггг, например 25.12.2026.");
        }
    }

    private BigDecimal readRate(String prompt) {
        String value = readLine(prompt);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ставка должна быть числом, например 500.00.");
        }
    }

    private Double readHours(String prompt) {
        String value = readLine(prompt);
        if (value == null) {
            return null;
        }
        try {
            return Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Часы должны быть числом, например 8 или 7.5.");
        }
    }

    private boolean confirm(String prompt) {
        String answer = readLine(prompt);
        if (answer == null) {
            return false;
        }
        return answer.equalsIgnoreCase("y")
                || answer.equalsIgnoreCase("yes")
                || answer.equalsIgnoreCase("д")
                || answer.equalsIgnoreCase("да");
    }
}

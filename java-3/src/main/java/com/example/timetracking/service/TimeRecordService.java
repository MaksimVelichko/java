package com.example.timetracking.service;

import com.example.timetracking.model.Employee;
import com.example.timetracking.model.TimeRecord;
import com.example.timetracking.repository.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Бизнес-логика учёта времени: проверки, CRUD и расчёт заработка.
 */
public class TimeRecordService {

    private final Repository<TimeRecord> records;
    private final Repository<Employee> employees;

    public TimeRecordService(Repository<TimeRecord> records,
                             Repository<Employee> employees) {
        this.records = records;
        this.employees = employees;
    }

    public TimeRecord create(int employeeId, LocalDate date, double hours) {
        validate(employeeId, date, hours);
        return records.save(new TimeRecord(employeeId, date, hours));
    }

    public List<TimeRecord> findAll() {
        return records.findAll();
    }

    public TimeRecord findById(int id) {
        return records.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Запись с ID " + id + " не найдена."));
    }

    public List<TimeRecord> findByEmployee(int employeeId) {
        findEmployee(employeeId);

        List<TimeRecord> result = new ArrayList<>();
        for (TimeRecord record : records.findAll()) {
            if (record.getEmployeeId() == employeeId) {
                result.add(record);
            }
        }
        return result;
    }

    public TimeRecord update(int id, int employeeId, LocalDate date, double hours) {
        TimeRecord record = findById(id);
        validate(employeeId, date, hours);

        record.setEmployeeId(employeeId);
        record.setDate(date);
        record.setHours(hours);
        records.update(record);
        return record;
    }

    public void delete(int id) {
        findById(id);
        records.deleteById(id);
    }

    /**
     * Заработок за запись: часы × ставка, округление до копеек.
     */
    public BigDecimal earnings(TimeRecord record) {
        Employee employee = findEmployee(record.getEmployeeId());
        return BigDecimal.valueOf(record.getHours())
                .multiply(employee.getHourlyRate())
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Employee findEmployee(int employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Сотрудник с ID " + employeeId + " не найден."));
    }

    private void validate(int employeeId, LocalDate date, double hours) {
        findEmployee(employeeId);
        if (date == null) {
            throw new IllegalArgumentException("Дата обязательна.");
        }
        if (hours <= 0 || hours > 24) {
            throw new IllegalArgumentException(
                    "Количество часов должно быть больше 0 и не больше 24.");
        }
    }
}

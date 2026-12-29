package com.example.timetracking.service;

import com.example.timetracking.model.Absence;
import com.example.timetracking.model.Employee;
import com.example.timetracking.model.TimeRecord;
import com.example.timetracking.repository.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Бизнес-логика сотрудников: проверки и CRUD.
 */
public class EmployeeService {

    private final Repository<Employee> employees;
    private final Repository<TimeRecord> records;
    private final Repository<Absence> absences;

    public EmployeeService(Repository<Employee> employees,
                           Repository<TimeRecord> records,
                           Repository<Absence> absences) {
        this.employees = employees;
        this.records = records;
        this.absences = absences;
    }

    public Employee create(String fullName, BigDecimal hourlyRate) {
        validate(fullName, hourlyRate);
        return employees.save(new Employee(fullName.trim(), hourlyRate));
    }

    public List<Employee> findAll() {
        return employees.findAll();
    }

    public Employee findById(int id) {
        return employees.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Сотрудник с ID " + id + " не найден."));
    }

    public Employee update(int id, String fullName, BigDecimal hourlyRate) {
        Employee employee = findById(id);
        validate(fullName, hourlyRate);

        employee.setFullName(fullName.trim());
        employee.setHourlyRate(hourlyRate);
        employees.update(employee);
        return employee;
    }

    /**
     * Удалять сотрудника можно только без записей о работе и отсутствий.
     */
    public void delete(int id) {
        findById(id);
        if (hasRecords(id)) {
            throw new IllegalArgumentException(
                    "Нельзя удалить сотрудника: сначала удалите его записи о работе.");
        }
        if (hasAbsences(id)) {
            throw new IllegalArgumentException(
                    "Нельзя удалить сотрудника: сначала удалите его отсутствия.");
        }
        employees.deleteById(id);
    }

    private boolean hasRecords(int employeeId) {
        for (TimeRecord record : records.findAll()) {
            if (record.getEmployeeId() == employeeId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasAbsences(int employeeId) {
        for (Absence absence : absences.findAll()) {
            if (absence.getEmployeeId() == employeeId) {
                return true;
            }
        }
        return false;
    }

    private void validate(String fullName, BigDecimal hourlyRate) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО не может быть пустым.");
        }
        if (hourlyRate == null || hourlyRate.signum() <= 0) {
            throw new IllegalArgumentException("Ставка должна быть больше нуля.");
        }
    }
}

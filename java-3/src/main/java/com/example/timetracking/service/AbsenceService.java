package com.example.timetracking.service;

import com.example.timetracking.model.Absence;
import com.example.timetracking.model.Employee;
import com.example.timetracking.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Бизнес-логика отсутствий: проверки и CRUD.
 */
public class AbsenceService {

    private final Repository<Absence> absences;
    private final Repository<Employee> employees;

    public AbsenceService(Repository<Absence> absences,
                          Repository<Employee> employees) {
        this.absences = absences;
        this.employees = employees;
    }

    public Absence create(int employeeId, LocalDate startDate,
                          LocalDate endDate, String reason) {
        validate(employeeId, startDate, endDate, reason);
        return absences.save(new Absence(
                employeeId, startDate, endDate, reason.trim()));
    }

    public List<Absence> findAll() {
        return absences.findAll();
    }

    public Absence findById(int id) {
        return absences.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Отсутствие с ID " + id + " не найдено."));
    }

    public List<Absence> findByEmployee(int employeeId) {
        findEmployee(employeeId);

        List<Absence> result = new ArrayList<>();
        for (Absence absence : absences.findAll()) {
            if (absence.getEmployeeId() == employeeId) {
                result.add(absence);
            }
        }
        return result;
    }

    public Absence update(int id, int employeeId, LocalDate startDate,
                          LocalDate endDate, String reason) {
        Absence absence = findById(id);
        validate(employeeId, startDate, endDate, reason);

        absence.setEmployeeId(employeeId);
        absence.setStartDate(startDate);
        absence.setEndDate(endDate);
        absence.setReason(reason.trim());
        absences.update(absence);
        return absence;
    }

    public void delete(int id) {
        findById(id);
        absences.deleteById(id);
    }

    private Employee findEmployee(int employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Сотрудник с ID " + employeeId + " не найден."));
    }

    private void validate(int employeeId, LocalDate startDate,
                          LocalDate endDate, String reason) {
        findEmployee(employeeId);
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Даты начала и окончания обязательны.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Дата окончания не может быть раньше даты начала.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Причина не может быть пустой.");
        }
    }
}

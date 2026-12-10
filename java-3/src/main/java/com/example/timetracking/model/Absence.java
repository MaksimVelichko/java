package com.example.timetracking.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Отсутствие сотрудника: отпуск, больничный и т.п.
 * Ссылается на сотрудника по employeeId.
 */
public class Absence extends Entity {

    private int employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;

    public Absence(int employeeId, LocalDate startDate,
                   LocalDate endDate, String reason) {
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    /** Количество календарных дней включительно. */
    public long getDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}

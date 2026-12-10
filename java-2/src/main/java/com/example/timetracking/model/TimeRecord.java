package com.example.timetracking.model;

import java.time.LocalDate;

/**
 * Запись учёта времени: сколько часов сотрудник отработал в конкретный день.
 * Ссылается на сотрудника по employeeId.
 */
public class TimeRecord extends Entity {

    private int employeeId;
    private LocalDate date;
    private double hours;

    public TimeRecord(int employeeId, LocalDate date, double hours) {
        this.employeeId = employeeId;
        this.date = date;
        this.hours = hours;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getHours() {
        return hours;
    }

    public void setHours(double hours) {
        this.hours = hours;
    }
}

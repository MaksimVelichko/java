package com.example.timetracking.model;

import java.math.BigDecimal;

/**
 * Сотрудник: ФИО и почасовая ставка.
 */
public class Employee extends Entity {

    private String fullName;
    private BigDecimal hourlyRate;

    public Employee(String fullName, BigDecimal hourlyRate) {
        this.fullName = fullName;
        this.hourlyRate = hourlyRate;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
}

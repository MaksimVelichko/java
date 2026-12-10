package com.example.timetracking.config;

import com.example.timetracking.model.Employee;
import com.example.timetracking.service.AbsenceService;
import com.example.timetracking.service.EmployeeService;
import com.example.timetracking.service.TimeRecordService;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Заполняет пустую базу данных демонстрационными записями.
 */
public final class DemoDataSeeder {

    private DemoDataSeeder() {
    }

    public static boolean seedIfEmpty(EmployeeService employeeService,
                                      AbsenceService absenceService,
                                      TimeRecordService timeRecordService) {
        if (!employeeService.findAll().isEmpty()) {
            return false;
        }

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
        return true;
    }
}

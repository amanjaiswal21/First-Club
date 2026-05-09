package com.firstclub.membership.model;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class OrderSummary {

    private final String userId;
    private int monthlyOrderCount;
    private double monthlyOrderValue;
    private LocalDate month;

    public OrderSummary(String userId) {
        this.userId = userId;
        this.month = LocalDate.now().withDayOfMonth(1);
    }

    public void addOrder(double amount) {
        resetIfNewMonth();
        monthlyOrderCount++;
        monthlyOrderValue += amount;
    }

    private void resetIfNewMonth() {
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        if (!month.equals(currentMonth)) {
            month = currentMonth;
            monthlyOrderCount = 0;
            monthlyOrderValue = 0.0;
        }
    }
}

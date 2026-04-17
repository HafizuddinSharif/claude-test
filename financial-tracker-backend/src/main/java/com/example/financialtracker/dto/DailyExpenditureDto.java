package com.example.financialtracker.dto;

import java.math.BigDecimal;

public class DailyExpenditureDto {
    private String date;
    private BigDecimal totalExpense;
    private BigDecimal totalIncome;

    public DailyExpenditureDto(String date, BigDecimal totalExpense, BigDecimal totalIncome) {
        this.date = date;
        this.totalExpense = totalExpense;
        this.totalIncome = totalIncome;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public BigDecimal getTotalExpense() { return totalExpense; }
    public void setTotalExpense(BigDecimal totalExpense) { this.totalExpense = totalExpense; }

    public BigDecimal getTotalIncome() { return totalIncome; }
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }
}

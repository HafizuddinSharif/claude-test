package com.example.financialtracker.dto;

import com.example.financialtracker.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class TransactionListResponse {
    private List<Transaction> data;
    private int total;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private List<DailyExpenditureDto> dailyExpenditure;

    public TransactionListResponse(List<Transaction> data, int total, BigDecimal totalIncome,
                                   BigDecimal totalExpense, BigDecimal balance,
                                   List<DailyExpenditureDto> dailyExpenditure) {
        this.data = data;
        this.total = total;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.dailyExpenditure = dailyExpenditure;
    }

    public List<Transaction> getData() { return data; }
    public void setData(List<Transaction> data) { this.data = data; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public BigDecimal getTotalIncome() { return totalIncome; }
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }

    public BigDecimal getTotalExpense() { return totalExpense; }
    public void setTotalExpense(BigDecimal totalExpense) { this.totalExpense = totalExpense; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public List<DailyExpenditureDto> getDailyExpenditure() { return dailyExpenditure; }
    public void setDailyExpenditure(List<DailyExpenditureDto> dailyExpenditure) { this.dailyExpenditure = dailyExpenditure; }
}

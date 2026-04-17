package com.example.financialtracker.config;

import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.model.TransactionType;
import com.example.financialtracker.store.InMemoryTransactionStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {
    private final InMemoryTransactionStore store;

    public DataSeeder(InMemoryTransactionStore store) {
        this.store = store;
    }

    @Override
    public void run(String... args) {
        LocalDateTime now = LocalDateTime.now();
        store.save(new Transaction(UUID.randomUUID().toString(), "Monthly Salary",
                new BigDecimal("5000.00"), TransactionType.INCOME, "Salary",
                LocalDate.of(2025, 4, 1), null, now, now));
        store.save(new Transaction(UUID.randomUUID().toString(), "Groceries",
                new BigDecimal("120.50"), TransactionType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 5), null, now, now));
        store.save(new Transaction(UUID.randomUUID().toString(), "Grab ride to office",
                new BigDecimal("12.00"), TransactionType.EXPENSE, "Transport",
                LocalDate.of(2025, 4, 7), null, now, now));
        store.save(new Transaction(UUID.randomUUID().toString(), "Freelance project",
                new BigDecimal("1500.00"), TransactionType.INCOME, "Salary",
                LocalDate.of(2025, 4, 10), null, now, now));
        store.save(new Transaction(UUID.randomUUID().toString(), "Netflix subscription",
                new BigDecimal("54.90"), TransactionType.EXPENSE, "Entertainment",
                LocalDate.of(2025, 4, 12), null, now, now));
    }
}

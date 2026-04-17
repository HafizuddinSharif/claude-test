package com.example.financialtracker.service;

import com.example.financialtracker.dto.*;
import com.example.financialtracker.exception.TransactionNotFoundException;
import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.model.TransactionType;
import com.example.financialtracker.store.InMemoryTransactionStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransactionService {
    private final InMemoryTransactionStore store;

    public TransactionService(InMemoryTransactionStore store) {
        this.store = store;
    }

    public Transaction create(CreateTransactionRequest request) {
        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                request.getTitle(),
                request.getAmount(),
                request.getType(),
                request.getCategory(),
                request.getDate(),
                request.getNote(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        return store.save(transaction);
    }

    public Transaction getById(String id) {
        return store.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    public TransactionListResponse getAll() {
        List<Transaction> transactions = store.findAll();

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal[]> dailyMap = new TreeMap<>();
        for (Transaction t : transactions) {
            String dateKey = t.getDate().toString();
            dailyMap.computeIfAbsent(dateKey, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (t.getType() == TransactionType.EXPENSE) {
                dailyMap.get(dateKey)[0] = dailyMap.get(dateKey)[0].add(t.getAmount());
            } else {
                dailyMap.get(dateKey)[1] = dailyMap.get(dateKey)[1].add(t.getAmount());
            }
        }

        List<DailyExpenditureDto> dailyExpenditure = dailyMap.entrySet().stream()
                .map(e -> new DailyExpenditureDto(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .collect(Collectors.toList());

        return new TransactionListResponse(transactions, transactions.size(),
                totalIncome, totalExpense, balance, dailyExpenditure);
    }

    public Transaction update(String id, UpdateTransactionRequest request) {
        Transaction existing = store.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        existing.setTitle(request.getTitle());
        existing.setAmount(request.getAmount());
        existing.setType(request.getType());
        existing.setCategory(request.getCategory());
        existing.setDate(request.getDate());
        existing.setNote(request.getNote());
        existing.setUpdatedAt(LocalDateTime.now());

        return store.save(existing);
    }

    public void delete(String id) {
        if (!store.existsById(id)) {
            throw new TransactionNotFoundException(id);
        }
        store.delete(id);
    }
}

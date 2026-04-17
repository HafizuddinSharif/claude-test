package com.example.financialtracker.exception;

public class TransactionNotFoundException extends RuntimeException {
    private final String id;

    public TransactionNotFoundException(String id) {
        super("Transaction not found with id: " + id);
        this.id = id;
    }

    public String getId() { return id; }
}

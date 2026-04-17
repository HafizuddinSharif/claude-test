package com.example.financialtracker.controller;

import com.example.financialtracker.dto.CreateTransactionRequest;
import com.example.financialtracker.dto.TransactionListResponse;
import com.example.financialtracker.dto.UpdateTransactionRequest;
import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<TransactionListResponse> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Transaction>> getById(@PathVariable String id) {
        return ResponseEntity.ok(Map.of("data", service.getById(id)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Transaction>> create(@Valid @RequestBody CreateTransactionRequest request) {
        Transaction created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("data", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Transaction>> update(@PathVariable String id,
                                                           @Valid @RequestBody UpdateTransactionRequest request) {
        return ResponseEntity.ok(Map.of("data", service.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package com.example.financialtracker.controller;

import com.example.financialtracker.dto.DailyExpenditureDto;
import com.example.financialtracker.dto.TransactionListResponse;
import com.example.financialtracker.exception.GlobalExceptionHandler;
import com.example.financialtracker.exception.TransactionNotFoundException;
import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.model.TransactionType;
import com.example.financialtracker.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService service;

    @InjectMocks
    private TransactionController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Transaction sampleTransaction;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleTransaction = new Transaction(UUID.randomUUID().toString(), "Lunch",
                new BigDecimal("12.50"), TransactionType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 5), null, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void getAll_returns200WithListAndSummary() throws Exception {
        TransactionListResponse response = new TransactionListResponse(
                List.of(sampleTransaction), 1,
                BigDecimal.ZERO, new BigDecimal("12.50"),
                new BigDecimal("-12.50"),
                List.of(new DailyExpenditureDto("2025-04-05", new BigDecimal("12.50"), BigDecimal.ZERO)));

        when(service.getAll()).thenReturn(response);

        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getById_existingId_returns200() throws Exception {
        when(service.getById(sampleTransaction.getId())).thenReturn(sampleTransaction);

        mockMvc.perform(get("/api/v1/transactions/" + sampleTransaction.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(sampleTransaction.getId()));
    }

    @Test
    void getById_nonExistentId_returns404() throws Exception {
        when(service.getById("bad-id")).thenThrow(new TransactionNotFoundException("bad-id"));

        mockMvc.perform(get("/api/v1/transactions/bad-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Transaction not found"));
    }

    @Test
    void create_validBody_returns201() throws Exception {
        when(service.create(any())).thenReturn(sampleTransaction);

        String body = """
                {
                  "title": "Lunch",
                  "amount": 12.50,
                  "type": "EXPENSE",
                  "category": "Food",
                  "date": "2025-04-05"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").exists());
    }

    @Test
    void create_missingRequiredFields_returns400() throws Exception {
        String body = """
                {
                  "amount": 12.50
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    void create_amountZero_returns400() throws Exception {
        String body = """
                {
                  "title": "Test",
                  "amount": 0,
                  "type": "EXPENSE",
                  "category": "Food",
                  "date": "2025-04-05"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.amount").exists());
    }

    @Test
    void update_validBody_returns200() throws Exception {
        when(service.update(eq(sampleTransaction.getId()), any())).thenReturn(sampleTransaction);

        String body = """
                {
                  "title": "Updated",
                  "amount": 15.00,
                  "type": "EXPENSE",
                  "category": "Food",
                  "date": "2025-04-05"
                }
                """;

        mockMvc.perform(put("/api/v1/transactions/" + sampleTransaction.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(sampleTransaction.getId()));
    }

    @Test
    void update_nonExistentId_returns404() throws Exception {
        when(service.update(eq("bad-id"), any())).thenThrow(new TransactionNotFoundException("bad-id"));

        String body = """
                {
                  "title": "Updated",
                  "amount": 15.00,
                  "type": "EXPENSE",
                  "category": "Food",
                  "date": "2025-04-05"
                }
                """;

        mockMvc.perform(put("/api/v1/transactions/bad-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_existingId_returns204() throws Exception {
        doNothing().when(service).delete(sampleTransaction.getId());

        mockMvc.perform(delete("/api/v1/transactions/" + sampleTransaction.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_nonExistentId_returns404() throws Exception {
        doThrow(new TransactionNotFoundException("bad-id")).when(service).delete("bad-id");

        mockMvc.perform(delete("/api/v1/transactions/bad-id"))
                .andExpect(status().isNotFound());
    }
}

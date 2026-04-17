package com.example.financialtracker.service;

import com.example.financialtracker.dto.CreateTransactionRequest;
import com.example.financialtracker.dto.TransactionListResponse;
import com.example.financialtracker.dto.UpdateTransactionRequest;
import com.example.financialtracker.exception.TransactionNotFoundException;
import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.model.TransactionType;
import com.example.financialtracker.store.InMemoryTransactionStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private InMemoryTransactionStore store;

    @InjectMocks
    private TransactionService service;

    private CreateTransactionRequest validCreateRequest;
    private UpdateTransactionRequest validUpdateRequest;
    private Transaction sampleTransaction;

    @BeforeEach
    void setUp() {
        validCreateRequest = new CreateTransactionRequest();
        validCreateRequest.setTitle("Lunch");
        validCreateRequest.setAmount(new BigDecimal("12.50"));
        validCreateRequest.setType(TransactionType.EXPENSE);
        validCreateRequest.setCategory("Food");
        validCreateRequest.setDate(LocalDate.now());

        validUpdateRequest = new UpdateTransactionRequest();
        validUpdateRequest.setTitle("Updated Lunch");
        validUpdateRequest.setAmount(new BigDecimal("15.00"));
        validUpdateRequest.setType(TransactionType.EXPENSE);
        validUpdateRequest.setCategory("Food");
        validUpdateRequest.setDate(LocalDate.now());

        sampleTransaction = new Transaction(UUID.randomUUID().toString(), "Lunch",
                new BigDecimal("12.50"), TransactionType.EXPENSE, "Food",
                LocalDate.now(), null, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void createTransaction_validRequest_returnsCreatedTransaction() {
        when(store.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = service.create(validCreateRequest);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Lunch");
        assertThat(result.getId()).isNotNull();
        verify(store).save(any());
    }

    @Test
    void getTransactionById_existingId_returnsTransaction() {
        when(store.findById(sampleTransaction.getId())).thenReturn(Optional.of(sampleTransaction));

        Transaction result = service.getById(sampleTransaction.getId());

        assertThat(result).isEqualTo(sampleTransaction);
    }

    @Test
    void getTransactionById_nonExistentId_throwsNotFoundException() {
        when(store.findById("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById("bad-id"))
                .isInstanceOf(TransactionNotFoundException.class);
    }

    @Test
    void updateTransaction_existingId_updatesAndReturnsTransaction() {
        when(store.findById(sampleTransaction.getId())).thenReturn(Optional.of(sampleTransaction));
        when(store.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = service.update(sampleTransaction.getId(), validUpdateRequest);

        assertThat(result.getTitle()).isEqualTo("Updated Lunch");
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    void updateTransaction_nonExistentId_throwsNotFoundException() {
        when(store.findById("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update("bad-id", validUpdateRequest))
                .isInstanceOf(TransactionNotFoundException.class);
    }

    @Test
    void deleteTransaction_existingId_removesFromStore() {
        when(store.existsById(sampleTransaction.getId())).thenReturn(true);

        service.delete(sampleTransaction.getId());

        verify(store).delete(sampleTransaction.getId());
    }

    @Test
    void deleteTransaction_nonExistentId_throwsNotFoundException() {
        when(store.existsById("bad-id")).thenReturn(false);

        assertThatThrownBy(() -> service.delete("bad-id"))
                .isInstanceOf(TransactionNotFoundException.class);
    }

    @Test
    void getAllTransactions_multipleTransactions_returnsCorrectSummary() {
        Transaction income = new Transaction(UUID.randomUUID().toString(), "Salary",
                new BigDecimal("5000.00"), TransactionType.INCOME, "Salary",
                LocalDate.of(2025, 4, 1), null, LocalDateTime.now(), LocalDateTime.now());
        Transaction expense1 = new Transaction(UUID.randomUUID().toString(), "Food",
                new BigDecimal("120.50"), TransactionType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 5), null, LocalDateTime.now(), LocalDateTime.now());
        Transaction expense2 = new Transaction(UUID.randomUUID().toString(), "Transport",
                new BigDecimal("12.00"), TransactionType.EXPENSE, "Transport",
                LocalDate.of(2025, 4, 7), null, LocalDateTime.now(), LocalDateTime.now());

        when(store.findAll()).thenReturn(List.of(income, expense1, expense2));

        TransactionListResponse response = service.getAll();

        assertThat(response.getTotal()).isEqualTo(3);
        assertThat(response.getTotalIncome()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(response.getTotalExpense()).isEqualByComparingTo(new BigDecimal("132.50"));
        assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("4867.50"));
    }

    @Test
    void getAllTransactions_multipleTransactions_returnsDailyExpenditureGroupedByDate() {
        Transaction e1 = new Transaction(UUID.randomUUID().toString(), "Groceries",
                new BigDecimal("50.00"), TransactionType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 5), null, LocalDateTime.now(), LocalDateTime.now());
        Transaction e2 = new Transaction(UUID.randomUUID().toString(), "Coffee",
                new BigDecimal("10.00"), TransactionType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 5), null, LocalDateTime.now(), LocalDateTime.now());
        Transaction i1 = new Transaction(UUID.randomUUID().toString(), "Salary",
                new BigDecimal("3000.00"), TransactionType.INCOME, "Salary",
                LocalDate.of(2025, 4, 1), null, LocalDateTime.now(), LocalDateTime.now());

        when(store.findAll()).thenReturn(List.of(e1, e2, i1));

        TransactionListResponse response = service.getAll();

        assertThat(response.getDailyExpenditure()).hasSize(2);
        var april5 = response.getDailyExpenditure().stream()
                .filter(d -> d.getDate().equals("2025-04-05"))
                .findFirst().orElseThrow();
        assertThat(april5.getTotalExpense()).isEqualByComparingTo(new BigDecimal("60.00"));
        assertThat(april5.getTotalIncome()).isEqualByComparingTo(BigDecimal.ZERO);

        var april1 = response.getDailyExpenditure().stream()
                .filter(d -> d.getDate().equals("2025-04-01"))
                .findFirst().orElseThrow();
        assertThat(april1.getTotalIncome()).isEqualByComparingTo(new BigDecimal("3000.00"));
        assertThat(april1.getTotalExpense()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}

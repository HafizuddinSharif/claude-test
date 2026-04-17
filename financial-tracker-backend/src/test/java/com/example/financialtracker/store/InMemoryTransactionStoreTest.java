package com.example.financialtracker.store;

import com.example.financialtracker.model.Transaction;
import com.example.financialtracker.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryTransactionStoreTest {

    private InMemoryTransactionStore store;

    @BeforeEach
    void setUp() {
        store = new InMemoryTransactionStore();
    }

    private Transaction makeTransaction(String id) {
        return new Transaction(id, "Test", BigDecimal.TEN, TransactionType.EXPENSE,
                "Food", LocalDate.now(), null, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void saveAndRetrieveById() {
        String id = UUID.randomUUID().toString();
        Transaction t = makeTransaction(id);
        store.save(t);

        Optional<Transaction> result = store.findById(id);
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(id);
    }

    @Test
    void findAll_returnsAllSavedTransactions() {
        store.save(makeTransaction("id-1"));
        store.save(makeTransaction("id-2"));

        assertThat(store.findAll()).hasSize(2);
    }

    @Test
    void delete_removesEntry() {
        String id = UUID.randomUUID().toString();
        store.save(makeTransaction(id));
        store.delete(id);

        assertThat(store.findById(id)).isEmpty();
    }

    @Test
    void concurrentAccess_noDataCorruption() throws InterruptedException {
        int threads = 10;
        CountDownLatch latch = new CountDownLatch(threads);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            ids.add(UUID.randomUUID().toString());
        }

        for (int i = 0; i < threads; i++) {
            final String id = ids.get(i);
            executor.submit(() -> {
                store.save(makeTransaction(id));
                latch.countDown();
            });
        }

        latch.await();
        executor.shutdown();

        assertThat(store.findAll()).hasSize(threads);
    }
}

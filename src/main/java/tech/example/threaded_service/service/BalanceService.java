package tech.example.threaded_service.service;

import org.springframework.stereotype.Service;
import tech.example.threaded_service.store.InMemoryBalanceStore;

import java.util.concurrent.locks.ReentrantLock;

@Service
public class BalanceService {

    private final InMemoryBalanceStore store;

    public BalanceService(InMemoryBalanceStore store) {
        this.store = store;
    }

    public void deductOneDay(long employeeId) {
        ReentrantLock lock = store.getLock(employeeId);
        lock.lock();
        try {
            int current = store.getBalance(employeeId);
            store.updateBalance(employeeId, current - 1);
        } finally {
            lock.unlock();
        }
    }
}

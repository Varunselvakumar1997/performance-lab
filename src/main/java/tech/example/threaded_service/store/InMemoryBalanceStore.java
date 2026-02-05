package tech.example.threaded_service.store;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class InMemoryBalanceStore {

    private final ConcurrentHashMap<Long, Integer> balances = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, ReentrantLock> locks = new ConcurrentHashMap<>();

    public void initBalance(long employeeId, int balance) {
        balances.put(employeeId, balance);
        locks.putIfAbsent(employeeId, new ReentrantLock());
    }

    public int getBalance(long employeeId) {
        return balances.get(employeeId);
    }

    public ReentrantLock getLock(long employeeId) {
        return locks.get(employeeId);
    }

    public void updateBalance(long employeeId, int newBalance) {
        balances.put(employeeId, newBalance);
    }
}


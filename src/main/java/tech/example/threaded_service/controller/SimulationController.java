package tech.example.threaded_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.example.threaded_service.dto.SimulationRequest;
import tech.example.threaded_service.service.BalanceService;
import tech.example.threaded_service.store.InMemoryBalanceStore;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/simulateApprovals")
public class SimulationController {

    private final BalanceService balanceService;
    private final InMemoryBalanceStore store;

    public SimulationController(BalanceService balanceService,
                                InMemoryBalanceStore store) {
        this.balanceService = balanceService;
        this.store = store;
    }

    @PostMapping
    public ResponseEntity<?> simulate(@RequestBody SimulationRequest request)
            throws InterruptedException {

        long employeeId = request.getEmployeeId();
        int threads = request.getConcurrentRequests();
        int initialBalance = 100;

        store.initBalance(employeeId, initialBalance);

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        long start = System.currentTimeMillis();

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> balanceService.deductOneDay(employeeId));
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        long end = System.currentTimeMillis();
        int finalBalance = store.getBalance(employeeId);

        System.out.println("Threads used: " + threads);
        System.out.println("Execution time: " + (end - start) + " ms");

        return ResponseEntity.ok(Map.of(
                "initialBalance", initialBalance,
                "finalBalance", finalBalance,
                "expectedBalance", initialBalance - threads
        ));
    }
}


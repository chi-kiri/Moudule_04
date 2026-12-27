package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.dto.MedicineStock;
import com.example.pharmacyservice.dto.SaleResult;
import com.example.pharmacyservice.service.MedicineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.concurrent.*;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {
    private static final Logger log = LoggerFactory.getLogger(MedicineController.class);
    private final MedicineService service;

    public MedicineController(MedicineService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public MedicineStock getMedicine(@PathVariable Long id) {
        MedicineStock medicine = service.getMedicine(id);
        if (medicine == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thuốc");
        }
        return medicine;
    }

    // API bán thuốc của một nhân viên, có thể gọi từ hai máy khác nhau.
    @PutMapping("/{id}/sell")
    public ResponseEntity<SaleResult> sellOne(@PathVariable Long id) {
        SaleResult result = service.sellMedicine(id);
        HttpStatus status = switch (result.status()) {
            case SUCCESS -> HttpStatus.OK;
            case OUT_OF_STOCK, BUSY -> HttpStatus.CONFLICT;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INTERRUPTED -> HttpStatus.SERVICE_UNAVAILABLE;
        };
        return ResponseEntity.status(status).body(result);
    }

    // API theo đề: hai người dùng cùng nhấn thanh toán.
    @PutMapping("/sell/{id}")
    public List<UserSale> sellMedicine(@PathVariable Long id) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CyclicBarrier barrier = new CyclicBarrier(2);
        try {
            Future<UserSale> first = executor.submit(() -> sellAsUser(1, id, barrier));
            Future<UserSale> second = executor.submit(() -> sellAsUser(2, id, barrier));
            return List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Thanh toán bị gián đoạn", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Không hoàn tất thanh toán", e);
        } finally {
            executor.shutdownNow();
        }
    }

    private UserSale sellAsUser(int user, Long id, CyclicBarrier barrier) throws Exception {
        barrier.await(3, TimeUnit.SECONDS);
        SaleResult result = service.sellMedicine(id);
        log.info("Người dùng {}: {}", user, result.message());
        return new UserSale(user, result.status(), result.message());
    }

    public record UserSale(int user, SaleResult.Status status, String message) { }
}

package com.example.inventoryservice.controller;

import com.example.inventoryservice.service.InventoryService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping("/{productId}")
    public Map<String, Object> getStock(@PathVariable Long productId) { return service.getStock(productId); }

    @GetMapping("/orders/{orderId}")
    public Map<String, Object> getProcessedOrder(@PathVariable String orderId) { return service.getProcessedOrder(orderId); }
}

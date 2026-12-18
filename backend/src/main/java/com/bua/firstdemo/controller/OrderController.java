package com.bua.firstdemo.controller;
import com.bua.firstdemo.dto.*;
import com.bua.firstdemo.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService s) {
        service = s;
    }
    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestBody OrderRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
    }
    @GetMapping
    public Page<OrderResponse> all(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        return service.all(page, size);
    }
    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return service.get(id);
    }
    @GetMapping("/user/{userId}")
    public Page<OrderResponse> byUser(@PathVariable Long userId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        return service.byUser(userId, page, size);
    }
    @PutMapping("/{id}")
    public OrderResponse update(@PathVariable Long id, @RequestBody OrderRequest r) {
        return service.update(id, r);
    }
    @PatchMapping("/{id}/status")
    public OrderResponse status(@PathVariable Long id, @RequestBody StatusRequest r) {
        return service.updateStatus(id, r.status());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

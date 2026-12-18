package com.bua.firstdemo.controller;
import com.bua.firstdemo.dto.*;
import com.bua.firstdemo.service.MenuItemService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/menu")
public class MenuItemController {
    private final MenuItemService service;
    public MenuItemController(MenuItemService s) {
        service = s;
    }
    @PostMapping
    public ResponseEntity<MenuItemResponse> create(@RequestBody MenuItemRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
    }
    @GetMapping
    public List<MenuItemResponse> all() {
        return service.all();
    }
    @GetMapping("/{id}")
    public MenuItemResponse get(@PathVariable Long id) {
        return service.get(id);
    }
    @GetMapping("/search")
    public List<MenuItemResponse> search(@RequestParam String name)
    {
        return service.search(name);
    }
    @PutMapping("/{id}")
    public MenuItemResponse update(@PathVariable Long id, @RequestBody MenuItemRequest r) {
        return service.update(id, r);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

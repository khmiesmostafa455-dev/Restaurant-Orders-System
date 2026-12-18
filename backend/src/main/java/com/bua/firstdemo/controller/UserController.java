package com.bua.firstdemo.controller;
import com.bua.firstdemo.dto.*;
import com.bua.firstdemo.service.UserService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;
    public UserController(UserService s) {
        service = s;
    }
    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody UserRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
    }
    @GetMapping
    public List<UserResponse> all() {
        return service.all();
    }
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return service.get(id);
    }
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody UserRequest r) {
        return service.update(id, r);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package com.bua.firstdemo.service;
import com.bua.firstdemo.dto.*;
import org.springframework.data.domain.Page;
public interface OrderService {
    OrderResponse create(OrderRequest r);
    Page<OrderResponse> all(int page, int size);
    OrderResponse get(Long id);
    Page<OrderResponse> byUser(Long userId, int page, int size);
    OrderResponse update(Long id, OrderRequest r);
    OrderResponse updateStatus(Long id, String status);
    void delete(Long id);
}

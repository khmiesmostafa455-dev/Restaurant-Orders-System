package com.bua.firstdemo.dto;
import java.math.BigDecimal;
import java.util.List;
public record OrderResponse(Long id, Long userId, String userName, String status, BigDecimal totalPrice, List<OrderItemResponse> items) {
}

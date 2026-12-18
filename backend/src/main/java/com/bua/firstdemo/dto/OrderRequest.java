package com.bua.firstdemo.dto;
import java.util.List;
public record OrderRequest(Long userId, String status, List<OrderItemRequest> items) {
}

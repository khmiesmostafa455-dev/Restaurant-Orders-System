package com.bua.firstdemo.dto;
import java.math.BigDecimal;
public record MenuItemRequest(String name, String description, BigDecimal price, Boolean available) {
}

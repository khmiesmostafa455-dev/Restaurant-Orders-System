package com.bua.firstdemo.service;

import com.bua.firstdemo.dto.OrderItemRequest;
import com.bua.firstdemo.dto.OrderItemResponse;
import com.bua.firstdemo.dto.OrderRequest;
import com.bua.firstdemo.dto.OrderResponse;
import com.bua.firstdemo.exception.BadRequestException;
import com.bua.firstdemo.exception.NotFoundException;
import com.bua.firstdemo.model.MenuItem;
import com.bua.firstdemo.model.Order;
import com.bua.firstdemo.model.OrderItem;
import com.bua.firstdemo.model.User;
import com.bua.firstdemo.repository.MenuItemRepository;
import com.bua.firstdemo.repository.OrderRepository;
import com.bua.firstdemo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PENDING", "PREPARING", "DELIVERED", "CANCELLED"
    );

    private final OrderRepository orders;
    private final UserRepository users;
    private final MenuItemRepository menu;

    public OrderServiceImpl(OrderRepository orders, UserRepository users, MenuItemRepository menu) {
        this.orders = orders;
        this.users = users;
        this.menu = menu;
    }

    private User findUser(Long id) {
        if (id == null) {
            throw new BadRequestException("User ID is required");
        }
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "PENDING";
        }
        String normalized = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new BadRequestException(
                    "Status must be PENDING, PREPARING, DELIVERED or CANCELLED"
            );
        }
        return normalized;
    }

    private List<OrderItem> buildItems(List<OrderItemRequest> requests, Order parent) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }

        List<OrderItem> result = new ArrayList<>();
        for (OrderItemRequest request : requests) {
            if (request == null || request.menuItemId() == null) {
                throw new BadRequestException("Menu item ID is required");
            }
            if (request.quantity() == null || request.quantity() <= 0) {
                throw new BadRequestException("Quantity must be greater than zero");
            }

            MenuItem menuItem = menu.findById(request.menuItemId())
                    .orElseThrow(() -> new NotFoundException(
                            "Menu item not found: " + request.menuItemId()
                    ));
            if (!menuItem.isAvailable()) {
                throw new BadRequestException(
                        "Menu item is not available: " + menuItem.getName()
                );
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(request.quantity());
            orderItem.setUnitPrice(menuItem.getPrice());
            orderItem.setOrder(parent);
            result.add(orderItem);
        }
        return result;
    }

    private void replaceItems(Order order, List<OrderItem> items) {
        order.getOrderItems().clear();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            item.setOrder(order);
            order.getOrderItems().add(item);
            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
        }
        order.setTotalPrice(total);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getOrderItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getMenuItem().getId(),
                        item.getMenuItem().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getFirstName() + " " + order.getUser().getLastName(),
                order.getStatus(),
                order.getTotalPrice(),
                items
        );
    }

    @Override
    public OrderResponse create(OrderRequest request) {
        if (request == null) {
            throw new BadRequestException("Order data is required");
        }

        Order order = new Order();
        order.setUser(findUser(request.userId()));
        order.setStatus(normalizeStatus(request.status()));
        replaceItems(order, buildItems(request.items(), order));
        return toResponse(orders.save(order));
    }

    @Override
    public Page<OrderResponse> all(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return orders.findAll(PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "id")
        )).map(this::toResponse);
    }

    @Override
    public OrderResponse get(Long id) {
        Order order = orders.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        return toResponse(order);
    }

    @Override
    public Page<OrderResponse> byUser(Long userId, int page, int size) {
        if (!users.existsById(userId)) {
            throw new NotFoundException("User not found");
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return orders.findByUserId(userId, PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "id")
        )).map(this::toResponse);
    }

    @Override
    public OrderResponse update(Long id, OrderRequest request) {
        if (request == null) {
            throw new BadRequestException("Order data is required");
        }

        Order order = orders.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        if (request.userId() != null) {
            order.setUser(findUser(request.userId()));
        }
        if (request.status() != null && !request.status().isBlank()) {
            order.setStatus(normalizeStatus(request.status()));
        }

        List<OrderItem> validatedItems = buildItems(request.items(), order);
        replaceItems(order, validatedItems);
        return toResponse(orders.save(order));
    }

    @Override
    public OrderResponse updateStatus(Long id, String status) {
        String normalizedStatus = normalizeStatus(status);
        Order order = orders.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        order.setStatus(normalizedStatus);
        return toResponse(orders.save(order));
    }

    @Override
    public void delete(Long id) {
        Order order = orders.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        orders.delete(order);
    }
}

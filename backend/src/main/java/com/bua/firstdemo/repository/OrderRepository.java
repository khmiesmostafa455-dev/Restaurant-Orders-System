package com.bua.firstdemo.repository;
import com.bua.firstdemo.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface OrderRepository extends JpaRepository<Order,
Long> {
    Page<Order> findByUserId(Long userId, Pageable pageable);
}

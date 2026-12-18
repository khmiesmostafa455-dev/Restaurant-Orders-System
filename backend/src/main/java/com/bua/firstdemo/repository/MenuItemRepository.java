package com.bua.firstdemo.repository;
import com.bua.firstdemo.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MenuItemRepository extends JpaRepository<MenuItem,
Long> {
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}

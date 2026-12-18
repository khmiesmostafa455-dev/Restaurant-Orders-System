package com.bua.firstdemo.repository;
import com.bua.firstdemo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User,
Long> {
    boolean existsByEmailIgnoreCase(String email);
}

package com.bua.firstdemo.service;
import com.bua.firstdemo.dto.*;
import java.util.List;
public interface UserService {
    UserResponse create(UserRequest r);
    List<UserResponse> all();
    UserResponse get(Long id);
    UserResponse update(Long id, UserRequest r);
    void delete(Long id);
}

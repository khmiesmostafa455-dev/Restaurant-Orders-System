package com.bua.firstdemo.service;

import com.bua.firstdemo.dto.UserRequest;
import com.bua.firstdemo.dto.UserResponse;
import com.bua.firstdemo.exception.BadRequestException;
import com.bua.firstdemo.exception.NotFoundException;
import com.bua.firstdemo.model.User;
import com.bua.firstdemo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository repo;

    public UserServiceImpl(UserRepository repo) {
        this.repo = repo;
    }

    private void validate(UserRequest request) {
        if (request == null
                || blank(request.firstName())
                || blank(request.lastName())
                || blank(request.email())) {
            throw new BadRequestException(
                    "First name, last name and email are required"
            );
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }

    @Override
    public UserResponse create(UserRequest request) {
        validate(request);

        User user = new User();
        apply(user, request);

        return toResponse(repo.save(user));
    }

    @Override
    public List<UserResponse> all() {
        return repo.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserResponse get(Long id) {
        User user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return toResponse(user);
    }

    @Override
    public UserResponse update(Long id, UserRequest request) {
        validate(request);

        User user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        apply(user, request);

        return toResponse(repo.save(user));
    }

    @Override
    public void delete(Long id) {
        User user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        repo.delete(user);
    }

    private void apply(User user, UserRequest request) {
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email().trim().toLowerCase());
    }
}

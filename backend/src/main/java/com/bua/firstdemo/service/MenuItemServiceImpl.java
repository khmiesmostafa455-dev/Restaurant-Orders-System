package com.bua.firstdemo.service;

import com.bua.firstdemo.dto.MenuItemRequest;
import com.bua.firstdemo.dto.MenuItemResponse;
import com.bua.firstdemo.exception.BadRequestException;
import com.bua.firstdemo.exception.NotFoundException;
import com.bua.firstdemo.model.MenuItem;
import com.bua.firstdemo.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository repo;

    public MenuItemServiceImpl(MenuItemRepository repo) {
        this.repo = repo;
    }

    private void validate(MenuItemRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new BadRequestException("Menu item name is required");
        }

        if (request.price() == null || request.price().signum() <= 0) {
            throw new BadRequestException("Price must be greater than zero");
        }
    }

    private MenuItemResponse toResponse(MenuItem menuItem) {
        return new MenuItemResponse(
                menuItem.getId(),
                menuItem.getName(),
                menuItem.getDescription(),
                menuItem.getPrice(),
                menuItem.isAvailable()
        );
    }

    private MenuItem find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item not found"));
    }

    @Override
    public MenuItemResponse create(MenuItemRequest request) {
        validate(request);

        MenuItem menuItem = new MenuItem();
        apply(menuItem, request);

        return toResponse(repo.save(menuItem));
    }

    @Override
    public List<MenuItemResponse> all() {
        return repo.findAll()
                .stream()
                .sorted(Comparator.comparing(MenuItem::getPrice))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public MenuItemResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    public List<MenuItemResponse> search(String name) {
        if (name == null || name.isBlank()) {
            return all();
        }

        return repo.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        validate(request);

        MenuItem menuItem = find(id);
        apply(menuItem, request);

        return toResponse(repo.save(menuItem));
    }

    @Override
    public void delete(Long id) {
        repo.delete(find(id));
    }

    private void apply(MenuItem menuItem, MenuItemRequest request) {
        menuItem.setName(request.name().trim());
        menuItem.setDescription(request.description());
        menuItem.setPrice(request.price());
        menuItem.setAvailable(request.available() == null || request.available());
    }
}

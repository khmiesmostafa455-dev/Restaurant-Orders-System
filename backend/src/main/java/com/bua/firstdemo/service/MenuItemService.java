package com.bua.firstdemo.service;
import com.bua.firstdemo.dto.*;
import java.util.List;
public interface MenuItemService {
    MenuItemResponse create(MenuItemRequest r);
    List<MenuItemResponse> all();
    MenuItemResponse get(Long id);
    List<MenuItemResponse> search(String name);
    MenuItemResponse update(Long id, MenuItemRequest r);
    void delete(Long id);
}

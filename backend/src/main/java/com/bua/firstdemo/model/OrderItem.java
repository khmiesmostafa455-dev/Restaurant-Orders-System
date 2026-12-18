package com.bua.firstdemo.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name="order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private int quantity;

    @Column(nullable=false)
    private BigDecimal unitPrice;

    @ManyToOne(optional=false)
    @JoinColumn(name="order_id")
    private Order order;

    @ManyToOne(optional=false)
    @JoinColumn(name="menu_item_id")
    private MenuItem menuItem;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    public Order getOrder() {
        return order;
    }
    public void setOrder(Order order) {
        this.order = order;
    }
    public MenuItem getMenuItem() {
        return menuItem;
    }
    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }
}

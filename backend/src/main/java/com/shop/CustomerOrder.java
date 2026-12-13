package com.shop;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "customer_order")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String email;
    private BigDecimal total;
    private Instant createdAt = Instant.now();
    @ElementCollection(fetch = FetchType.EAGER) private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {}
    public CustomerOrder(String email, BigDecimal total, List<OrderItem> items) {
        this.email = email; this.total = total; this.items = items;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }
}

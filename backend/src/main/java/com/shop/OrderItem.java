package com.shop;

import jakarta.persistence.Embeddable;

@Embeddable
public class OrderItem {
    private Long productId;
    private int quantity;
    protected OrderItem() {}
    public OrderItem(Long productId, int quantity) { this.productId = productId; this.quantity = quantity; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}

package com.shop;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private final ProductRepository products;
    private final OrderRepository orders;

    OrderService(ProductRepository products, OrderRepository orders) { this.products = products; this.orders = orders; }

    @Transactional
    public CustomerOrder place(OrderRequest req) {
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderRequest.Line l : req.items()) {
            Product p = products.findById(l.productId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + l.productId() + " not found"));
            if (p.getStock() < l.quantity())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock for " + p.getName());
            p.setStock(p.getStock() - l.quantity());
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(l.quantity())));
            items.add(new OrderItem(p.getId(), l.quantity()));
        }
        return orders.save(new CustomerOrder(req.email(), total, items));
    }
}

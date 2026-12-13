package com.shop;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ShopController {
    private final ProductRepository products;
    private final OrderRepository orders;
    private final OrderService service;

    ShopController(ProductRepository products, OrderRepository orders, OrderService service) {
        this.products = products; this.orders = orders; this.service = service;
    }

    @GetMapping("/products") List<Product> products() { return products.findAll(); }

    @GetMapping("/products/{id}")
    Product product(@PathVariable Long id) {
        return products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED)
    CustomerOrder order(@Valid @RequestBody OrderRequest req) { return service.place(req); }

    @GetMapping("/orders/{id}")
    CustomerOrder order(@PathVariable Long id) {
        return orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

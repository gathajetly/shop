package com.shop;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final ProductRepository products;
    DataSeeder(ProductRepository products) { this.products = products; }

    @Override public void run(String... args) {
        if (products.count() > 0) return;
        products.save(new Product("Stoneware Mug", "Hand-thrown 350 ml mug, dishwasher safe.", new BigDecimal("18.00"), 40));
        products.save(new Product("Linen Apron", "Washed linen with cross-back straps.", new BigDecimal("42.50"), 25));
        products.save(new Product("Walnut Spoon Set", "Three spoons, oiled walnut.", new BigDecimal("29.99"), 60));
        products.save(new Product("Brass Pour-Over Kettle", "1 L gooseneck kettle.", new BigDecimal("89.00"), 10));
    }
}

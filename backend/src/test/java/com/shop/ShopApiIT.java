package com.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** API + database tests against a real MySQL started by Testcontainers. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ShopApiIT {
    @Container @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;

    @Test void seededProductsAreListed() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(4));
    }

    @Test void unknownProductReturns404() throws Exception {
        mvc.perform(get("/api/products/99999")).andExpect(status().isNotFound());
    }

    @Test void orderComputesTotalAndReducesStock() throws Exception {
        Product p = products.findAll().get(0);
        int before = p.getStock();
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"a@b.com\",\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":2}]}"))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.total").value(p.getPrice().multiply(java.math.BigDecimal.valueOf(2)).doubleValue()));
        // DB assertions
        assertThat(products.findById(p.getId()).orElseThrow().getStock()).isEqualTo(before - 2);
        assertThat(orders.count()).isGreaterThanOrEqualTo(1);
    }

    @Test void orderWithTooMuchQuantityIsRejectedAndStockUnchanged() throws Exception {
        Product p = products.findAll().get(1);
        int before = p.getStock();
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"a@b.com\",\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":9999}]}"))
           .andExpect(status().isBadRequest());
        assertThat(products.findById(p.getId()).orElseThrow().getStock()).isEqualTo(before);
    }

    @Test void invalidEmailIsRejected() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"nope\",\"items\":[{\"productId\":1,\"quantity\":1}]}"))
           .andExpect(status().isBadRequest());
    }
}

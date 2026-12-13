package com.shop;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
    @NotBlank @Email String email,
    @NotEmpty @Valid List<Line> items) {
    public record Line(@NotNull Long productId, @Min(1) int quantity) {}
}

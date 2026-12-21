package com.example.ecommerce.order.dto;

import jakarta.validation.constraints.NotNull;

public record OrderRequest(@NotNull(message = "배송지는 필수입니다.") Long addressId) {}

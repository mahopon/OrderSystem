package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NewListingRequest(@NotBlank String name, @NotNull Integer stock, @NotNull Long priceInCents) {
}

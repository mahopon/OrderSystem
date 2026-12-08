package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record NewStoreRequest(
        @NotBlank String name
) {
}

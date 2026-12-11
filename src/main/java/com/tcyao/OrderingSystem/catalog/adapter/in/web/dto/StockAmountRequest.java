package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record StockAmountRequest(@NotNull Integer amount) {
}

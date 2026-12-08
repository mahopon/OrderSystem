package com.tcyao.OrderingSystem.catalog.domain.value;

public record ListingStock(int stock) {
    public ListingStock {
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be below 0");
    }
}


package com.tcyao.OrderingSystem.catalog.domain.value;

public record ListingPrice(long priceInCents) {
    public ListingPrice {
        if (priceInCents < 1) throw new IllegalArgumentException("Price must be 1 cent or more");
    }
}

package com.tcyao.OrderingSystem.catalog.domain.value;

import java.util.Objects;

public record ListingName(String name) {
    public ListingName {
        Objects.requireNonNull(name);

        if (name.length() < 10) throw new IllegalArgumentException("Listing name must be 10 characters or more");
    }
}

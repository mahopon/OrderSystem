package com.tcyao.OrderingSystem.catalog.domain.value;

import java.util.Objects;

public record StoreName(String name) {
    public StoreName {
        Objects.requireNonNull(name);

        if (name.length() < 10) throw new IllegalArgumentException("Store name must be 10 characters or more");
    }
}


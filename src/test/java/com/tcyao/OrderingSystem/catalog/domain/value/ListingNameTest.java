package com.tcyao.OrderingSystem.catalog.domain.value;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ListingNameTest {

    @Test
    void nullName() {
        String name = null;

        assertThrows(NullPointerException.class, () -> new ListingName(name));
    }

    @Test
    void shortLength() {
        String name = "short";
        assertThrows(IllegalArgumentException.class, () -> new ListingName(name));
    }

    @Test
    void validName() {
        String name = "Very Valid Name";
        assertEquals(name, new ListingName(name).name());
    }
}

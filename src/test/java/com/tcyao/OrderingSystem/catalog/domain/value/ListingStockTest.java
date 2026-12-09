package com.tcyao.OrderingSystem.catalog.domain.value;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingStockTest {

	@Test
	void rejectsNegativeStock() {
		assertThrows(IllegalArgumentException.class, () -> new ListingStock(-1));
	}

	@Test
	void acceptsZeroStock() {
		assertEquals(0, new ListingStock(0).stock());
	}
}

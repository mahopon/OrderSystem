package com.tcyao.OrderingSystem.catalog.domain.value;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingPriceTest {

	@Test
	void rejectsPriceBelowOneCent() {
		assertThrows(IllegalArgumentException.class, () -> new ListingPrice(0L));
	}

	@Test
	void acceptsOneCent() {
		assertEquals(1L, new ListingPrice(1L).priceInCents());
	}
}

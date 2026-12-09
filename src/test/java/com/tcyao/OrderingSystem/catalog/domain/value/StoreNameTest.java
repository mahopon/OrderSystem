package com.tcyao.OrderingSystem.catalog.domain.value;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreNameTest {

	@Test
	void rejectsNullName() {
		assertThrows(NullPointerException.class, () -> new StoreName(null));
	}

	@Test
	void rejectsNameWithNineCharacters() {
		assertThrows(IllegalArgumentException.class, () -> new StoreName("Book Shop"));
	}

	@Test
	void acceptsNameWithTenCharacters() {
		assertEquals("Book Store", new StoreName("Book Store").name());
	}
}

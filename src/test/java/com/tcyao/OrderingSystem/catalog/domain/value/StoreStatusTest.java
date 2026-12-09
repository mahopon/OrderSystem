package com.tcyao.OrderingSystem.catalog.domain.value;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreStatusTest {

	@Test
	void resolvesInactiveStatus() {
		assertEquals(StoreStatus.INACTIVE, StoreStatus.valueOf("INACTIVE"));
	}

	@Test
	void resolvesActiveStatus() {
		assertEquals(StoreStatus.ACTIVE, StoreStatus.valueOf("ACTIVE"));
	}

	@Test
	void resolvesIdleStatus() {
		assertEquals(StoreStatus.IDLE, StoreStatus.valueOf("IDLE"));
	}

	@Test
	void rejectsUnknownStatus() {
		assertThrows(IllegalArgumentException.class, () -> StoreStatus.valueOf("UNKNOWN"));
	}

	@Test
	void rejectsNullStatus() {
		assertThrows(NullPointerException.class, () -> StoreStatus.valueOf(null));
	}
}

package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListListingServiceTest {
	private final UUID storeId = UUID.randomUUID();
	private final LoadListingPort loadListing = mock(LoadListingPort.class);
	private final ListListingService service = new ListListingService(loadListing);

	@Test
	void returnsListingsForStore() {
		// Arrange
		Listing listing = new Listing(storeId, new ListingName("Catalog Listing"),
				new ListingStock(5), new ListingPrice(125));
		when(loadListing.loadListingsByStoreId(storeId)).thenReturn(List.of(listing));

		// Act
		List<Listing> result = service.list(storeId);

		// Assert
		assertEquals(List.of(listing), result);
	}

	@Test
	void returnsEmptyListWhenStoreHasNoListings() {
		// Arrange
		when(loadListing.loadListingsByStoreId(storeId)).thenReturn(List.of());

		// Act
		List<Listing> result = service.list(storeId);

		// Assert
		assertTrue(result.isEmpty());
	}

	@Test
	void propagatesLookupFailure() {
		// Arrange
		IllegalStateException failure = new IllegalStateException("Lookup failed");
		when(loadListing.loadListingsByStoreId(storeId)).thenThrow(failure);

		// Act
		Executable action = () -> service.list(storeId);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}
}

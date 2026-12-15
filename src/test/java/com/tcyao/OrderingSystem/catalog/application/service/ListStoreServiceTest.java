package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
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

class ListStoreServiceTest {
	private final UUID owner = UUID.randomUUID();
	private final LoadStorePort loadStore = mock(LoadStorePort.class);
	private final ListStoreService service = new ListStoreService(loadStore);

	@Test
	void listsStoresForOwner() {
		// Arrange
		Store store = new Store(owner, new StoreName("Catalog Store"), StoreStatus.ACTIVE);
		when(loadStore.loadStoresByOwnerId(owner)).thenReturn(List.of(store));

		// Act
		List<Store> result = service.list(owner);

		// Assert
		assertEquals(List.of(store), result);
	}

	@Test
	void returnsEmptyListWhenOwnerHasNoStores() {
		// Arrange
		when(loadStore.loadStoresByOwnerId(owner)).thenReturn(List.of());

		// Act
		List<Store> result = service.list(owner);

		// Assert
		assertTrue(result.isEmpty());
	}

	@Test
	void propagatesLookupFailure() {
		// Arrange
		IllegalStateException failure = new IllegalStateException("Lookup failed");
		when(loadStore.loadStoresByOwnerId(owner)).thenThrow(failure);

		// Act
		Executable action = () -> service.list(owner);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}
}

package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class NewStoreServiceTest {

	@Test
	void returnsSavedStoreId() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		UUID storeId = service.newStore(owner, "Book Store");

		// Assert
		assertEquals(savedStore(saveStorePort).getId(), storeId);
	}

	@Test
	void generatesStoreId() {
		// Arrange
		NewStoreService service = new NewStoreService(mock(SaveStorePort.class));
		UUID owner = UUID.randomUUID();

		// Act
		UUID storeId = service.newStore(owner, "Book Store");

		// Assert
		assertNotNull(storeId);
	}

	@Test
	void savesStoreWithRequestedOwner() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		service.newStore(owner, "Book Store");

		// Assert
		assertEquals(owner, savedStore(saveStorePort).getOwner());
	}

	@Test
	void savesStoreWithRequestedName() {
		// Arrange
		UUID owner = UUID.randomUUID();
		String storeName = "Book Store";
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		service.newStore(owner, storeName);

		// Assert
		assertEquals(storeName, savedStore(saveStorePort).getName().name());
	}

	@Test
	void savesStoreWithInactiveStatus() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		service.newStore(owner, "Book Store");

		// Assert
		assertEquals(StoreStatus.INACTIVE, savedStore(saveStorePort).getStatus());
	}

	@Test
	void rejectsNullStoreNameWithoutSaving() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		assertThrows(NullPointerException.class, () -> service.newStore(owner, null));

		// Assert
		verifyNoInteractions(saveStorePort);
	}

	@Test
	void rejectsShortStoreNameWithoutSaving() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);

		// Act
		assertThrows(IllegalArgumentException.class, () -> service.newStore(owner, "Book Shop"));

		// Assert
		verifyNoInteractions(saveStorePort);
	}

	@Test
	void propagatesSaveFailure() {
		// Arrange
		UUID owner = UUID.randomUUID();
		SaveStorePort saveStorePort = mock(SaveStorePort.class);
		NewStoreService service = new NewStoreService(saveStorePort);
		IllegalStateException saveFailure = new IllegalStateException("Store save failed");
		when(saveStorePort.saveStore(any(Store.class))).thenThrow(saveFailure);

		// Act
		IllegalStateException thrown = assertThrows(IllegalStateException.class,
				() -> service.newStore(owner, "Book Store"));

		// Assert
		assertSame(saveFailure, thrown);
	}

	private Store savedStore(SaveStorePort saveStorePort) {
		ArgumentCaptor<Store> storeCaptor = ArgumentCaptor.forClass(Store.class);
		verify(saveStorePort).saveStore(storeCaptor.capture());
		return storeCaptor.getValue();
	}
}

package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.security.access.AccessDeniedException;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateListingServiceTest {
	private final UUID owner = UUID.randomUUID();
	private final Store store = new Store(owner, new StoreName("Catalog Store"), StoreStatus.INACTIVE);
	private final LoadStorePort loadStore = mock(LoadStorePort.class);
	private final SaveListingPort saveListing = mock(SaveListingPort.class);
	private final CreateListingService service = new CreateListingService(loadStore, saveListing);

	@Test
	void createsAndSavesListing() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Listing result = service.newListing(store.getId(), owner, "Catalog Listing", 0, 125);

		// Assert
		assertEquals(store.getId(), result.getStoreId());
		assertEquals("Catalog Listing", result.getName().name());
		assertEquals(0, result.getStock().stock());
		assertEquals(125, result.getPrice().priceInCents());
		assertNotNull(result.getId());
		verify(saveListing).saveListing(result);
	}

	@Test
	void rejectsMissingStore() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenThrow(NoSuchElementException.class);

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, "Catalog Listing", 0, 125);

		// Assert
		assertThrows(NoSuchElementException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNonOwner() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), UUID.randomUUID(), "Catalog Listing", 0, 125);

		// Assert
		assertThrows(AccessDeniedException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNullActor() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), null, "Catalog Listing", 0, 125);

		// Assert
		assertThrows(AccessDeniedException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNullName() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, null, 0, 125);

		// Assert
		assertThrows(NullPointerException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsShortName() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, "short", 0, 125);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNegativeStock() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, "Catalog Listing", -1, 125);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsZeroPrice() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, "Catalog Listing", 0, 0);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		verifyNoInteractions(saveListing);
	}

	@Test
	void propagatesSaveFailure() {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenReturn(store);
		IllegalStateException failure = new IllegalStateException("Database unavailable");
		doThrow(failure).when(saveListing).saveListing(any());

		// Act
		Executable action = () -> service.newListing(store.getId(), owner, "Catalog Listing", 0, 125);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}
}

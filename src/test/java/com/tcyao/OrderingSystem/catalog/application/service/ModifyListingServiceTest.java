package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.security.access.AccessDeniedException;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModifyListingServiceTest {
	private final UUID owner = UUID.randomUUID();
	private final Store store = new Store(owner, new StoreName("Catalog Store"), StoreStatus.INACTIVE);
	private final Listing listing = new Listing(store.getId(), new ListingName("Catalog Listing"),
			new ListingStock(5), new ListingPrice(125));
	private final LoadListingPort loadListing = mock(LoadListingPort.class);
	private final LoadStorePort loadStore = mock(LoadStorePort.class);
	private final SaveListingPort saveListing = mock(SaveListingPort.class);
	private final ModifyListingService service = new ModifyListingService(loadListing, loadStore, saveListing);

	@Test
	void addsStock() {
		// Arrange
		loadOwnedListing();

		// Act
		Listing result = service.addStock(listing.getId(), owner, 2);

		// Assert
		assertSame(listing, result);
		assertEquals(7, result.getStock().stock());
		verify(saveListing).saveListing(result);
	}

	@Test
	void removesStock() {
		// Arrange
		loadOwnedListing();

		// Act
		Listing result = service.removeStock(listing.getId(), owner, 5);

		// Assert
		assertSame(listing, result);
		assertEquals(0, result.getStock().stock());
		verify(saveListing).saveListing(result);
	}

	@Test
	void setsStock() {
		// Arrange
		loadOwnedListing();

		// Act
		Listing result = service.setStock(listing.getId(), owner, 0);

		// Assert
		assertSame(listing, result);
		assertEquals(0, result.getStock().stock());
		verify(saveListing).saveListing(result);
	}

	@Test
	void changesName() {
		// Arrange
		loadOwnedListing();

		// Act
		Listing result = service.changeName(listing.getId(), owner, "Updated Listing");

		// Assert
		assertSame(listing, result);
		assertEquals("Updated Listing", result.getName().name());
		verify(saveListing).saveListing(result);
	}

	@Test
	void changesPrice() {
		// Arrange
		loadOwnedListing();

		// Act
		Listing result = service.changePrice(listing.getId(), owner, 1);

		// Assert
		assertSame(listing, result);
		assertEquals(1, result.getPrice().priceInCents());
		verify(saveListing).saveListing(result);
	}

	@Test
	void rejectsMissingListing() {
		// Arrange
		when(loadListing.loadListingForUpdate(listing.getId())).thenThrow(NoSuchElementException.class);

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, 1);

		// Assert
		assertThrows(NoSuchElementException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsMissingStore() {
		// Arrange
		when(loadListing.loadListingForUpdate(listing.getId())).thenReturn(listing);
		when(loadStore.loadStore(store.getId())).thenThrow(NoSuchElementException.class);

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, 1);

		// Assert
		assertThrows(NoSuchElementException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNonOwner() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.addStock(listing.getId(), UUID.randomUUID(), 1);

		// Assert
		assertThrows(AccessDeniedException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNullActor() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.addStock(listing.getId(), null, 1);

		// Assert
		assertThrows(AccessDeniedException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsZeroAddition() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, 0);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNegativeAddition() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, -1);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsOverflow() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, Integer.MAX_VALUE);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsZeroRemoval() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.removeStock(listing.getId(), owner, 0);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNegativeRemoval() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.removeStock(listing.getId(), owner, -1);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsRemovingMoreThanAvailable() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.removeStock(listing.getId(), owner, 6);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNegativeStock() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.setStock(listing.getId(), owner, -1);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsShortName() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.changeName(listing.getId(), owner, "short");

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNullName() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.changeName(listing.getId(), owner, null);

		// Assert
		assertThrows(NullPointerException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsZeroPrice() {
		// Arrange
		loadOwnedListing();

		// Act
		Executable action = () -> service.changePrice(listing.getId(), owner, 0);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void propagatesSaveFailure() {
		// Arrange
		loadOwnedListing();
		IllegalStateException failure = new IllegalStateException("Database unavailable");
		doThrow(failure).when(saveListing).saveListing(listing);

		// Act
		Executable action = () -> service.addStock(listing.getId(), owner, 1);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}

	private void loadOwnedListing() {
		when(loadListing.loadListingForUpdate(listing.getId())).thenReturn(listing);
		when(loadStore.loadStore(store.getId())).thenReturn(store);
	}
}

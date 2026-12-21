package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JpaListingPersistenceAdapterTest {
	private final UUID storeId = UUID.randomUUID();
	private final Listing listing = new Listing(UUID.randomUUID(), storeId, new ListingName("Catalog Listing"),
			new ListingStock(5), new ListingPrice(125), Instant.parse("2026-01-01T00:00:00Z"),
			Instant.parse("2026-01-02T00:00:00Z"));
	private final StoreJpaEntity store = StoreJpaEntity.builder().id(storeId).build();
	private final ListingJpaRepository repo = mock(ListingJpaRepository.class);
	private final EntityManager entityManager = mock(EntityManager.class);
	private final JpaListingPersistenceAdapter adapter = new JpaListingPersistenceAdapter(repo, entityManager);

	@Test
	void savesMappedListing() {
		// Arrange
		when(entityManager.getReference(StoreJpaEntity.class, storeId)).thenReturn(store);
		ArgumentCaptor<ListingJpaEntity> saved = ArgumentCaptor.forClass(ListingJpaEntity.class);

		// Act
		adapter.saveListing(listing);

		// Assert
		verify(repo).save(saved.capture());
		assertListingFields(saved.getValue().toDomain());
	}

	@Test
	void loadsListingWithItsOriginalFields() {
		// Arrange
		when(repo.findByIdForUpdate(listing.getId())).thenReturn(Optional.of(ListingJpaEntity.of(listing, store)));

		// Act
		Listing result = adapter.loadListingForUpdate(listing.getId());

		// Assert
		assertListingFields(result);
	}

	@Test
	void loadsListingsForStoreWithTheirOriginalFields() {
		// Arrange
		Listing anotherListing = new Listing(storeId, new ListingName("Another Listing"),
				new ListingStock(0), new ListingPrice(250));
		when(repo.findAllByStore_Id(storeId)).thenReturn(
				List.of(ListingJpaEntity.of(listing, store), ListingJpaEntity.of(anotherListing, store)));

		// Act
		List<Listing> result = adapter.loadListingsByStoreId(storeId);

		// Assert
		assertEquals(2, result.size());
		assertListingFields(result.get(0));
		assertEquals(anotherListing.getId(), result.get(1).getId());
		assertEquals(storeId, result.get(1).getStoreId());
	}

	@Test
	void returnsEmptyListWhenStoreHasNoListings() {
		// Arrange
		when(repo.findAllByStore_Id(storeId)).thenReturn(List.of());

		// Act
		List<Listing> result = adapter.loadListingsByStoreId(storeId);

		// Assert
		assertTrue(result.isEmpty());
	}

	@Test
	void propagatesStoreListingsLookupFailure() {
		// Arrange
		IllegalStateException failure = new IllegalStateException("Database unavailable");
		when(repo.findAllByStore_Id(storeId)).thenThrow(failure);

		// Act
		Executable action = () -> adapter.loadListingsByStoreId(storeId);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}

	@Test
	void rejectsMissingListing() {
		// Arrange
		when(repo.findByIdForUpdate(listing.getId())).thenReturn(Optional.empty());

		// Act
		Executable action = () -> adapter.loadListingForUpdate(listing.getId());

		// Assert
		assertThrows(NoSuchElementException.class, action);
	}

	@Test
	void propagatesRepositorySaveFailure() {
		// Arrange
		when(entityManager.getReference(StoreJpaEntity.class, storeId)).thenReturn(store);
		IllegalStateException failure = new IllegalStateException("Database unavailable");
		when(repo.save(any())).thenThrow(failure);

		// Act
		Executable action = () -> adapter.saveListing(listing);

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}

	@Test
	void propagatesRepositoryLoadFailure() {
		// Arrange
		IllegalStateException failure = new IllegalStateException("Database unavailable");
		when(repo.findByIdForUpdate(listing.getId())).thenThrow(failure);

		// Act
		Executable action = () -> adapter.loadListingForUpdate(listing.getId());

		// Assert
		assertSame(failure, assertThrows(IllegalStateException.class, action));
	}

	private void assertListingFields(Listing result) {
		assertEquals(listing.getId(), result.getId());
		assertEquals(storeId, result.getStoreId());
		assertEquals(listing.getName(), result.getName());
		assertEquals(listing.getStock(), result.getStock());
		assertEquals(listing.getPrice(), result.getPrice());
		assertEquals(listing.getCreatedAt(), result.getCreatedAt());
		assertEquals(listing.getModifiedAt(), result.getModifiedAt());
	}
}

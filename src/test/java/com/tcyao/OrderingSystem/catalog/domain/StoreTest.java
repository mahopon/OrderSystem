package com.tcyao.OrderingSystem.catalog.domain;

import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoreTest {

	@Test
	void changeNameUpdatesName() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		StoreName name = new StoreName("Renamed Store");

		// Act
		store.changeName(name);

		// Assert
		assertEquals(name, store.getName());
	}

	@Test
	void transferOwnershipUpdatesOwner() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		UUID owner = UUID.randomUUID();

		// Act
		store.transferOwnership(owner);

		// Assert
		assertEquals(owner, store.getOwner());
	}

	@Test
	void idleStoreUpdatesStatus() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.ACTIVE);

		// Act
		store.idleStore();

		// Assert
		assertEquals(StoreStatus.IDLE, store.getStatus());
	}

	@Test
	void changeNameRejectsNull() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);

		// Act
		Executable action = () -> store.changeName(null);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void transferOwnershipRejectsNull() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);

		// Act
		Executable action = () -> store.transferOwnership(null);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void activateStoreRejectsAlreadyActiveStore() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.ACTIVE);

		// Act
		Executable action = () -> store.activateStore();

		// Assert
		assertThrows(IllegalStateException.class, action);
	}

	@Test
	void toStringIncludesStoreId() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);

		// Act
		String description = store.toString();

		// Assert
		assertTrue(description.contains("id=" + store.getId()));
	}

	@Test
	void activateStoreFromInactive() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);

		// Act
		store.activateStore();

		// Assert
		assertEquals(StoreStatus.ACTIVE, store.getStatus());
	}

	@Test
	void activateStoreFromIdle() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.IDLE);

		// Act
		store.activateStore();

		// Assert
		assertEquals(StoreStatus.ACTIVE, store.getStatus());
	}

	@Test
	void activateStoreFromNullStatus() {
		// Arrange
		Store store = storeWithStatus(null);

		// Act
		store.activateStore();

		// Assert
		assertEquals(StoreStatus.ACTIVE, store.getStatus());
	}

	@Test
	void changeNameUpdatesModifiedAt() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		Instant previousModifiedAt = store.getModifiedAt();

		// Act
		store.changeName(new StoreName("Renamed Store"));

		// Assert
		assertTrue(store.getModifiedAt().isAfter(previousModifiedAt));
	}

	@Test
	void transferOwnershipUpdatesModifiedAt() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		Instant previousModifiedAt = store.getModifiedAt();

		// Act
		store.transferOwnership(UUID.randomUUID());

		// Assert
		assertTrue(store.getModifiedAt().isAfter(previousModifiedAt));
	}

	@Test
	void activateStoreUpdatesModifiedAt() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		Instant previousModifiedAt = store.getModifiedAt();

		// Act
		store.activateStore();

		// Assert
		assertTrue(store.getModifiedAt().isAfter(previousModifiedAt));
	}

	@Test
	void idleStoreUpdatesModifiedAt() {
		// Arrange
		Store store = storeWithStatus(StoreStatus.INACTIVE);
		Instant previousModifiedAt = store.getModifiedAt();

		// Act
		store.idleStore();

		// Assert
		assertTrue(store.getModifiedAt().isAfter(previousModifiedAt));
	}

	private Store storeWithStatus(StoreStatus status) {
		return new Store(UUID.randomUUID(), UUID.randomUUID(), new StoreName("Catalog Store"),
				status, Instant.EPOCH, Instant.EPOCH);
	}
}

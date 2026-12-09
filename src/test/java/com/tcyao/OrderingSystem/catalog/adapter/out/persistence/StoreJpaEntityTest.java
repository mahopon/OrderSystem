package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.identity.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreJpaEntityTest {

	@Test
	void mapsId() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(store.getId(), entity.getId());
	}

	@Test
	void mapsName() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(store.getName().name(), entity.getName());
	}

	@Test
	void mapsStatus() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(store.getStatus(), entity.getStatus());
	}

	@Test
	void mapsCreatedAt() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(store.getCreatedAt(), entity.getCreatedAt());
	}

	@Test
	void mapsModifiedAt() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(store.getModifiedAt(), entity.getModifiedAt());
	}

	@Test
	void mapsOwner() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));
		User owner = new User();

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, owner);

		// Assert
		assertEquals(owner, entity.getOwner());
	}

	@Test
	void mapsNullOwner() {
		// Arrange
		Store store = storeWithName(new StoreName("Catalog Store"));

		// Act
		StoreJpaEntity entity = StoreJpaEntity.of(store, null);

		// Assert
		assertNull(entity.getOwner());
	}

	@Test
	void rejectsNullStore() {
		// Arrange
		User owner = new User();

		// Act
		Executable action = () -> StoreJpaEntity.of(null, owner);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void rejectsNullStoreName() {
		// Arrange
		Store store = storeWithName(null);

		// Act
		Executable action = () -> StoreJpaEntity.of(store, new User());

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	private Store storeWithName(StoreName name) {
		return new Store(UUID.randomUUID(), name, StoreStatus.INACTIVE);
	}
}

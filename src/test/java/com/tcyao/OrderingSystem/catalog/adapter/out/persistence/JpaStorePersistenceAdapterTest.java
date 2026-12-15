package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.identity.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaStorePersistenceAdapterTest {

	private final StoreJpaRepository repo = mock(StoreJpaRepository.class);
	private final EntityManager entityManager = mock(EntityManager.class);
	private final JpaStorePersistenceAdapter adapter = new JpaStorePersistenceAdapter(repo, entityManager);
	private final User owner = new User();

	@BeforeEach
	void assignOwnerId() {
		owner.setId(UUID.randomUUID());
	}

	@Test
	void loadStoreForUpdateUsesLockingQuery() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findForUpdateById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStoreForUpdate(entity.getId());

		// Assert
		assertEquals(entity.getId(), store.getId());
		assertEquals(owner.getId(), store.getOwner());
	}

	@Test
	void loadStoreRestoresId() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(entity.getId(), store.getId());
	}

	@Test
	void loadStoreRestoresName() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(new StoreName(entity.getName()), store.getName());
	}

	@Test
	void loadStoreRestoresStatus() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(entity.getStatus(), store.getStatus());
	}

	@Test
	void loadStoreRestoresCreatedAt() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(entity.getCreatedAt(), store.getCreatedAt());
	}

	@Test
	void loadStoreRestoresModifiedAt() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(entity.getModifiedAt(), store.getModifiedAt());
	}

	@Test
	void loadStoreRestoresOwner() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Store store = adapter.loadStore(entity.getId());

		// Assert
		assertEquals(owner.getId(), store.getOwner());
	}

	@Test
	void loadStoreRejectsNullName() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner(null, owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Executable action = () -> adapter.loadStore(entity.getId());

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void loadStoreRejectsShortName() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Short", owner);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Executable action = () -> adapter.loadStore(entity.getId());

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void loadStoreRejectsNullOwner() {
		// Arrange
		StoreJpaEntity entity = entityWithNameAndOwner("Catalog Store", null);
		when(repo.findById(entity.getId())).thenReturn(Optional.of(entity));

		// Act
		Executable action = () -> adapter.loadStore(entity.getId());

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void loadStoreThrowsWhenMissing() {
		// Arrange
		UUID id = UUID.randomUUID();
		when(repo.findById(id)).thenReturn(Optional.empty());

		// Act
		Executable action = () -> adapter.loadStore(id);

		// Assert
		assertEquals("Store not found", assertThrows(NoSuchElementException.class, action).getMessage());
	}

	@Test
	void loadStoreForUpdateThrowsWhenMissing() {
		// Arrange
		UUID id = UUID.randomUUID();
		when(repo.findForUpdateById(id)).thenReturn(Optional.empty());

		// Act
		Executable action = () -> adapter.loadStoreForUpdate(id);

		// Assert
		assertEquals("Store not found", assertThrows(NoSuchElementException.class, action).getMessage());
	}

	@Test
	void loadStoreRejectsNullId() {
		// Arrange
		when(repo.findById(null)).thenThrow(new IllegalArgumentException("The given id must not be null"));

		// Act
		Executable action = () -> adapter.loadStore(null);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void loadStorePropagatesRepositoryFailure() {
		// Arrange
		UUID id = UUID.randomUUID();
		DataAccessResourceFailureException failure = new DataAccessResourceFailureException("Lookup failed");
		when(repo.findById(id)).thenThrow(failure);

		// Act
		Executable action = () -> adapter.loadStore(id);

		// Assert
		assertThrows(DataAccessResourceFailureException.class, action);
	}

	@Test
	void saveStoreReturnsStoreId() {
		// Arrange
		Store store = new Store(owner.getId(), new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, store.getOwner())).thenReturn(owner);

		// Act
		UUID id = adapter.saveStore(store);

		// Assert
		assertEquals(store.getId(), id);
	}

	@Test
	void saveStoreResolvesOwnerReference() {
		// Arrange
		Store store = new Store(owner.getId(), new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, store.getOwner())).thenReturn(owner);

		// Act
		adapter.saveStore(store);

		// Assert
		verify(entityManager).getReference(User.class, store.getOwner());
	}

	@Test
	void saveStorePersistsEntityWithResolvedOwner() {
		// Arrange
		Store store = new Store(owner.getId(), new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, store.getOwner())).thenReturn(owner);
		ArgumentCaptor<StoreJpaEntity> entityCaptor = ArgumentCaptor.forClass(StoreJpaEntity.class);

		// Act
		adapter.saveStore(store);

		// Assert
		verify(repo).save(entityCaptor.capture());
		assertSame(owner, entityCaptor.getValue().getOwner());
	}

	@Test
	void saveStoreRejectsNullStore() {
		// Arrange
		Store store = null;

		// Act
		Executable action = () -> adapter.saveStore(store);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void saveStorePropagatesNullOwnerIdFailure() {
		// Arrange
		Store store = new Store(null, new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, null)).thenThrow(new IllegalArgumentException("Owner id is null"));

		// Act
		Executable action = () -> adapter.saveStore(store);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void saveStorePropagatesOwnerLookupFailure() {
		// Arrange
		Store store = new Store(owner.getId(), new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, store.getOwner())).thenThrow(new EntityNotFoundException());

		// Act
		Executable action = () -> adapter.saveStore(store);

		// Assert
		assertThrows(EntityNotFoundException.class, action);
	}

	@Test
	void saveStorePropagatesRepositoryFailure() {
		// Arrange
		Store store = new Store(owner.getId(), new StoreName("Catalog Store"), StoreStatus.INACTIVE);
		when(entityManager.getReference(User.class, store.getOwner())).thenReturn(owner);
		when(repo.save(any(StoreJpaEntity.class))).thenThrow(new DataAccessResourceFailureException("Save failed"));

		// Act
		Executable action = () -> adapter.saveStore(store);

		// Assert
		assertThrows(DataAccessResourceFailureException.class, action);
	}

	@Test
	void loadsAllStoresForOwner() {
		// Arrange
		StoreJpaEntity first = entityWithNameAndOwner("First Store", owner);
		StoreJpaEntity second = entityWithNameAndOwner("Second Store", owner);
		when(repo.findAllByOwner_Id(owner.getId())).thenReturn(List.of(first, second));

		// Act
		List<Store> result = adapter.loadStoresByOwnerId(owner.getId());

		// Assert
		assertEquals(List.of(first.getId(), second.getId()), result.stream().map(Store::getId).toList());
		assertEquals(List.of("First Store", "Second Store"), result.stream().map(store -> store.getName().name()).toList());
	}

	@Test
	void returnsEmptyListWhenNoStoresMatchOwner() {
		// Arrange
		when(repo.findAllByOwner_Id(owner.getId())).thenReturn(List.of());

		// Act
		List<Store> result = adapter.loadStoresByOwnerId(owner.getId());

		// Assert
		assertEquals(List.of(), result);
	}

	@Test
	void propagatesOwnerLookupFailure() {
		// Arrange
		DataAccessResourceFailureException failure = new DataAccessResourceFailureException("Lookup failed");
		when(repo.findAllByOwner_Id(owner.getId())).thenThrow(failure);

		// Act
		Executable action = () -> adapter.loadStoresByOwnerId(owner.getId());

		// Assert
		assertSame(failure, assertThrows(DataAccessResourceFailureException.class, action));
	}

	private StoreJpaEntity entityWithNameAndOwner(String name, User entityOwner) {
		return new StoreJpaEntity(UUID.randomUUID(), name, StoreStatus.IDLE,
				Instant.EPOCH, Instant.EPOCH.plusSeconds(1), entityOwner);
	}
}

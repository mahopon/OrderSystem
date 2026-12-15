package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.identity.entity.User;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaStorePersistenceAdapter implements SaveStorePort, LoadStorePort {
    private final StoreJpaRepository repo;
    private final EntityManager entityManager;

    @Transactional
    @Override
    public UUID saveStore(Store store) {
        User owner = entityManager.getReference(User.class, store.getOwner());
        StoreJpaEntity entity = StoreJpaEntity.of(store, owner);
        repo.save(entity);
        return entity.getId();
    }

	@Transactional(readOnly = true)
	@Override
	public Store loadStore(UUID id) {
		return toDomain(repo.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Store not found")));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	@Override
	public Store loadStoreForUpdate(UUID id) {
		return toDomain(repo.findForUpdateById(id)
				.orElseThrow(() -> new NoSuchElementException("Store not found")));
	}

	@Transactional(readOnly = true)
	@Override
	public List<Store> loadStoresByOwnerId(UUID ownerId) {
		return repo.findAllByOwner_Id(ownerId)
				.stream()
				.map(this::toDomain)
				.toList();
	}

	private Store toDomain(StoreJpaEntity entity) {
		return new Store(entity.getId(), entity.getOwner().getId(), new StoreName(entity.getName()),
				entity.getStatus(), entity.getCreatedAt(), entity.getModifiedAt());
	}
}

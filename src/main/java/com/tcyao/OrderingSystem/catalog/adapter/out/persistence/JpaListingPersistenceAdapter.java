package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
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
public class JpaListingPersistenceAdapter implements LoadListingPort, SaveListingPort {
	private final ListingJpaRepository repo;
	private final EntityManager entityManager;

	@Override
	@Transactional
	public void saveListing(Listing listing) {
		StoreJpaEntity store = entityManager.getReference(StoreJpaEntity.class, listing.getStoreId());
		repo.save(ListingJpaEntity.of(listing, store));
	}

	@Override
	@Transactional(propagation = Propagation.MANDATORY)
	public Listing loadListingForUpdate(UUID id) {
		return repo.findByIdForUpdate(id)
				.orElseThrow(() -> new NoSuchElementException("Listing not found"))
				.toDomain();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Listing> loadListingsByStoreId(UUID storeId) {
		return repo.findAllByStore_Id(storeId).stream()
				.map(ListingJpaEntity::toDomain)
				.toList();
	}
}

package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreJpaRepository extends JpaRepository<StoreJpaEntity, UUID> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<StoreJpaEntity> findForUpdateById(UUID id);

	List<StoreJpaEntity> findAllByOwner_Id(UUID ownerId);
}

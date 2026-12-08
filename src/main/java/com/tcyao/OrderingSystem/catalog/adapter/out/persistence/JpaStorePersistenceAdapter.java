package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaStorePersistenceAdapter implements SaveStorePort {
    private final StoreJpaRepository repo;

    @Transactional
    @Override
    public UUID saveStore(Store store) {
        StoreJpaEntity entity = StoreJpaEntity.of(store);
        repo.save(entity);
        return entity.getId();
    }
}

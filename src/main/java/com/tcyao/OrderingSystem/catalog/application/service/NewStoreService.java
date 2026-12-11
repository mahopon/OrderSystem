package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.NewStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NewStoreService implements NewStoreUseCase {

    private final SaveStorePort saveStorePort;

    @Transactional
    @Override
    public UUID newStore(UUID owner, String storeName) {
        StoreName name = new StoreName(storeName);
        Store store = new Store(owner, name, StoreStatus.INACTIVE);
        saveStorePort.saveStore(store);
        return store.getId();
    }
}

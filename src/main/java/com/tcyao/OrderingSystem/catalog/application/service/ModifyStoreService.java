package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.ChangeStoreNameUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ModifyStoreService implements ChangeStoreNameUseCase {

    private final LoadStorePort loadStore;
    private final SaveStorePort saveStore;

    @Override
    public void changeStoreName(UUID id, UUID owner, String newName) {
        Store store = loadStore.loadStore(id);
        if (!store.getOwner().equals(owner)) throw new RuntimeException("Unauthorized to change this store's name");
        StoreName name = new StoreName(newName);
        store.changeName(name);
        saveStore.saveStore(store);
    }
}

package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.ListStoresByOwnerUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ListStoreService implements ListStoresByOwnerUseCase {

	private final LoadStorePort loadStore;

    @Override
    public List<Store> list(UUID owner) {
        return loadStore.loadStoresByOwnerId(owner);
    }
}

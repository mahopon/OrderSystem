package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Store;

import java.util.List;
import java.util.UUID;

public interface ListStoresByOwnerUseCase {
    List<Store> list(UUID owner);
}

package com.tcyao.OrderingSystem.catalog.application.port.out;

import com.tcyao.OrderingSystem.catalog.domain.Store;

import java.util.UUID;

public interface SaveStorePort {
    UUID saveStore(Store store);
}

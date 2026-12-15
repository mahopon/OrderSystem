package com.tcyao.OrderingSystem.catalog.application.port.out;

import com.tcyao.OrderingSystem.catalog.domain.Store;

import java.util.List;
import java.util.UUID;

public interface LoadStorePort {
	Store loadStore(UUID id);

	Store loadStoreForUpdate(UUID id);

	List<Store> loadStoresByOwnerId(UUID ownerId);
}

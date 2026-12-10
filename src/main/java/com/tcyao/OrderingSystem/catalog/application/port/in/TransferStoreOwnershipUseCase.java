package com.tcyao.OrderingSystem.catalog.application.port.in;

import java.util.UUID;

public interface TransferStoreOwnershipUseCase {
	void transferStore(UUID storeId, UUID actorId, UUID newOwnerId);
}

package com.tcyao.OrderingSystem.catalog.application.port.in;

import java.util.UUID;

public interface ActivateStoreUseCase {
	void activateStore(UUID storeId, UUID actorId);
}

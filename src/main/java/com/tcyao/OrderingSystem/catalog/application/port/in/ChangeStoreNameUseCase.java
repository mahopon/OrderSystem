package com.tcyao.OrderingSystem.catalog.application.port.in;

import java.util.UUID;

public interface ChangeStoreNameUseCase {
    /*

     */
	void changeStoreName(UUID storeId, UUID actorId, String newName);
}

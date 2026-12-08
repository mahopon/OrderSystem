package com.tcyao.OrderingSystem.catalog.application.port.in;

import java.util.UUID;

public interface ChangeStoreNameUseCase {
    /*

     */
    void changeStoreName(UUID id, UUID owner, String newName);
}

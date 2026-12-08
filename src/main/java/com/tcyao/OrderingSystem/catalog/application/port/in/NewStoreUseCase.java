package com.tcyao.OrderingSystem.catalog.application.port.in;

import java.util.UUID;

/*
1. Request comes in
2. New store object created, validating length of store name
3. Persist store entity
4. Return UUID of store
 */
public interface NewStoreUseCase {
    /**
    Creates a new store
     @param owner Store Owner {{@link UUID}}
     @param storeName Name of the store
     **/
    UUID newStore(UUID owner, String storeName);
}

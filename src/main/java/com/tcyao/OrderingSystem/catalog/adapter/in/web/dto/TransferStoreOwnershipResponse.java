package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import java.util.UUID;

public record TransferStoreOwnershipResponse(UUID storeId, UUID newOwnerId) {
}

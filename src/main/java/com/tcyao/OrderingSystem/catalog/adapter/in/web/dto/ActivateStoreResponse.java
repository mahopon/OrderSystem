package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;

import java.util.UUID;

public record ActivateStoreResponse(UUID storeId, StoreStatus status) {
}

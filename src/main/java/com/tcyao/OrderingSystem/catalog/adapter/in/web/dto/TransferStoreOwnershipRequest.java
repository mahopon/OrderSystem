package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransferStoreOwnershipRequest(@NotNull UUID newOwnerId) {
}

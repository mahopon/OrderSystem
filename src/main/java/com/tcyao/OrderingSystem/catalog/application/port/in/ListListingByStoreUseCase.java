package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;

import java.util.List;
import java.util.UUID;

public interface ListListingByStoreUseCase {
	List<Listing> list(UUID storeId);
}

package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface AddListingStockUseCase {
	Listing addStock(UUID listingId, UUID actorId, int amount);
}

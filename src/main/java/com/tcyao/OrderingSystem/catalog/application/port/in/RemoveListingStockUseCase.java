package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface RemoveListingStockUseCase {
	Listing removeStock(UUID listingId, UUID actorId, int amount);
}

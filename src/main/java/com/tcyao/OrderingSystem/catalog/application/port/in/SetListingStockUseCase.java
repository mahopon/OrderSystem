package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface SetListingStockUseCase {
	Listing setStock(UUID listingId, UUID actorId, int stock);
}

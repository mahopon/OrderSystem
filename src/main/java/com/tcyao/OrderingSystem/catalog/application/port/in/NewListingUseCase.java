package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface NewListingUseCase {
	Listing newListing(UUID storeId, UUID actorId, String name, int stock, long priceInCents);
}

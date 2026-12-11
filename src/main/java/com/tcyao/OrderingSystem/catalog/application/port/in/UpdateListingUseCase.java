package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;

import java.util.UUID;

public interface UpdateListingUseCase {
	Listing updateListing(UUID listingId, UUID actorId, String name, Integer stock, Long priceInCents);
}

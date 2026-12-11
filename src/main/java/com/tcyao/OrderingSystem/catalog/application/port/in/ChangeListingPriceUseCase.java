package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface ChangeListingPriceUseCase {
	Listing changePrice(UUID listingId, UUID actorId, long priceInCents);
}

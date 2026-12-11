package com.tcyao.OrderingSystem.catalog.application.port.in;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface ChangeListingNameUseCase {
	Listing changeName(UUID listingId, UUID actorId, String name);
}

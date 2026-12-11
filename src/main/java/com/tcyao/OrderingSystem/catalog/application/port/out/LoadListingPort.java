package com.tcyao.OrderingSystem.catalog.application.port.out;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import java.util.UUID;

public interface LoadListingPort {
	Listing loadListingForUpdate(UUID id);
}

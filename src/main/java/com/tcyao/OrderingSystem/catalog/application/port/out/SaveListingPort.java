package com.tcyao.OrderingSystem.catalog.application.port.out;

import com.tcyao.OrderingSystem.catalog.domain.Listing;

public interface SaveListingPort {
	void saveListing(Listing listing);
}

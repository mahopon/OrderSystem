package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.ListListingByStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListListingService implements ListListingByStoreUseCase {
	private final LoadListingPort loadListing;

	@Override
	public List<Listing> list(UUID storeId) {
		return loadListing.loadListingsByStoreId(storeId);
	}
}

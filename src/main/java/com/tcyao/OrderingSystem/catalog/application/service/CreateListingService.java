package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.NewListingUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveListingPort;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateListingService implements NewListingUseCase {
	private final LoadStorePort loadStore;
	private final SaveListingPort saveListing;

	@Override
	@Transactional
	public Listing newListing(UUID storeId, UUID actorId, String name, int stock, long priceInCents) {
		Store store = loadStore.loadStore(storeId);
		if (!store.getOwner().equals(actorId)) {
			throw new AccessDeniedException("Only the store owner can create a listing");
		}
		Listing listing = new Listing(storeId, new ListingName(name), new ListingStock(stock), new ListingPrice(priceInCents));
		saveListing.saveListing(listing);
		return listing;
	}
}

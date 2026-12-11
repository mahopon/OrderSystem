package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.AddListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.RemoveListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.SetListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.UpdateListingUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ChangeListingNameUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ChangeListingPriceUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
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
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional
public class ModifyListingService implements AddListingStockUseCase, RemoveListingStockUseCase,
		SetListingStockUseCase, ChangeListingNameUseCase, ChangeListingPriceUseCase, UpdateListingUseCase {
	private final LoadListingPort loadListing;
	private final LoadStorePort loadStore;
	private final SaveListingPort saveListing;

	@Override
	public Listing addStock(UUID listingId, UUID actorId, int amount) {
		return modifyListing(listingId, actorId, listing -> listing.addStock(amount));
	}

	@Override
	public Listing removeStock(UUID listingId, UUID actorId, int amount) {
		return modifyListing(listingId, actorId, listing -> listing.removeStock(amount));
	}

	@Override
	public Listing setStock(UUID listingId, UUID actorId, int stock) {
		return modifyListing(listingId, actorId, listing -> listing.setStock(new ListingStock(stock)));
	}

	@Override
	public Listing changeName(UUID listingId, UUID actorId, String name) {
		return modifyListing(listingId, actorId, listing -> listing.changeName(new ListingName(name)));
	}

	@Override
	public Listing changePrice(UUID listingId, UUID actorId, long priceInCents) {
		return modifyListing(listingId, actorId, listing -> listing.changePrice(new ListingPrice(priceInCents)));
	}

	@Override
	public Listing updateListing(UUID listingId, UUID actorId, String name, Integer stock, Long priceInCents) {
		if (name == null && stock == null && priceInCents == null) {
			throw new IllegalArgumentException("Provide at least one listing field to update");
		}
		return modifyListing(listingId, actorId, listing -> {
			ListingName newName = name == null ? null : new ListingName(name);
			ListingStock newStock = stock == null ? null : new ListingStock(stock);
			ListingPrice newPrice = priceInCents == null ? null : new ListingPrice(priceInCents);
			if (newName != null) listing.changeName(newName);
			if (newStock != null) listing.setStock(newStock);
			if (newPrice != null) listing.changePrice(newPrice);
		});
	}

	private Listing modifyListing(UUID listingId, UUID actorId, Consumer<Listing> change) {
		Listing listing = loadListing.loadListingForUpdate(listingId);
		Store store = loadStore.loadStore(listing.getStoreId());
		if (!store.getOwner().equals(actorId)) {
			throw new AccessDeniedException("Only the store owner can modify a listing");
		}
		change.accept(listing);
		saveListing.saveListing(listing);
		return listing;
	}
}

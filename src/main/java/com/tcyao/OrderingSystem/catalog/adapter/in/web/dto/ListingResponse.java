package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import com.tcyao.OrderingSystem.catalog.domain.Listing;

import java.util.UUID;

public record ListingResponse(UUID listingId, UUID storeId, String name, int stock, long priceInCents) {
	public static ListingResponse from(Listing listing) {
		return new ListingResponse(listing.getId(), listing.getStoreId(), listing.getName().name(),
				listing.getStock().stock(), listing.getPrice().priceInCents());
	}
}

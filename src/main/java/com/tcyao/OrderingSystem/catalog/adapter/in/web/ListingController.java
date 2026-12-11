package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.ListingResponse;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewListingRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.StockAmountRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.UpdateListingRequest;
import com.tcyao.OrderingSystem.catalog.application.port.in.AddListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.RemoveListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.NewListingUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.UpdateListingUseCase;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ListingController {
	private final NewListingUseCase newListing;
	private final AddListingStockUseCase addStock;
	private final RemoveListingStockUseCase removeStock;
	private final UpdateListingUseCase updateListing;

	@PostMapping("/store/{storeId}/listing")
	public ListingResponse createListing(Authentication auth, @PathVariable UUID storeId,
			@Valid @RequestBody NewListingRequest request) {
		return ListingResponse.from(newListing.newListing(storeId, actorId(auth),
				request.name(), request.stock(), request.priceInCents()));
	}

	@PostMapping("/listing/{listingId}/add-stock")
	public ListingResponse addStock(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody StockAmountRequest request) {
		return ListingResponse.from(addStock.addStock(listingId, actorId(auth), request.amount()));
	}

	@PostMapping("/listing/{listingId}/remove-stock")
	public ListingResponse removeStock(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody StockAmountRequest request) {
		return ListingResponse.from(removeStock.removeStock(listingId, actorId(auth), request.amount()));
	}

	@PatchMapping("/listing/{listingId}")
	public ListingResponse updateListing(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody UpdateListingRequest request) {
		return ListingResponse.from(updateListing.updateListing(listingId, actorId(auth),
				request.getName(), request.getStock(), request.getPriceInCents()));
	}

	private UUID actorId(Authentication auth) {
		if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
			throw new AccessDeniedException("An authenticated user is required");
		}
		return principal.getId();
	}
}

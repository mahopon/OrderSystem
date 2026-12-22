package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.ListingResponse;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewListingRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.StockAmountRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.UpdateListingRequest;
import com.tcyao.OrderingSystem.catalog.application.port.in.AddListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ListListingByStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.RemoveListingStockUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.NewListingUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.UpdateListingUseCase;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ListingController {
	private final NewListingUseCase newListing;
	private final AddListingStockUseCase addStock;
	private final RemoveListingStockUseCase removeStock;
	private final UpdateListingUseCase updateListing;
	private final ListListingByStoreUseCase listListingsByStore;

	@GetMapping("/store/{storeId}/listing")
	public ResponseEntity<List<ListingResponse>> listListings(@PathVariable UUID storeId) {
		List<ListingResponse> listings = listListingsByStore.list(storeId).stream()
				.map(ListingResponse::from)
				.toList();
		return ResponseEntity.ok(listings);
	}

	@PostMapping("/store/{storeId}/listing")
	public ResponseEntity<ListingResponse> createListing(Authentication auth, @PathVariable UUID storeId,
			@Valid @RequestBody NewListingRequest request) {
		ListingResponse listing = ListingResponse.from(newListing.newListing(storeId, actorId(auth),
				request.name(), request.stock(), request.priceInCents()));
		return ResponseEntity.ok(listing);
	}

	@PostMapping("/listing/{listingId}/add-stock")
	public ResponseEntity<ListingResponse> addStock(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody StockAmountRequest request) {
		ListingResponse listing = ListingResponse.from(addStock.addStock(listingId, actorId(auth), request.amount()));
		return ResponseEntity.ok(listing);
	}

	@PostMapping("/listing/{listingId}/remove-stock")
	public ResponseEntity<ListingResponse> removeStock(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody StockAmountRequest request) {
		ListingResponse listing = ListingResponse.from(removeStock.removeStock(listingId, actorId(auth), request.amount()));
		return ResponseEntity.ok(listing);
	}

	@PatchMapping("/listing/{listingId}")
	public ResponseEntity<ListingResponse> updateListing(Authentication auth, @PathVariable UUID listingId,
			@Valid @RequestBody UpdateListingRequest request) {
		ListingResponse listing = ListingResponse.from(updateListing.updateListing(listingId, actorId(auth),
				request.getName(), request.getStock(), request.getPriceInCents()));
		return ResponseEntity.ok(listing);
	}

	private UUID actorId(Authentication auth) {
		if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
			throw new AccessDeniedException("An authenticated user is required");
		}
		return principal.getId();
	}
}

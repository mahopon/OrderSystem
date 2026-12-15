package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.ActivateStoreRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.ActivateStoreResponse;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreResponse;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.StoreSummaryResponse;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.TransferStoreOwnershipRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.TransferStoreOwnershipResponse;
import com.tcyao.OrderingSystem.catalog.application.port.in.ActivateStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ListStoresByOwnerUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.NewStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.TransferStoreOwnershipUseCase;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/store")
public class StoreController {
    private final NewStoreUseCase newStore;
    private final ActivateStoreUseCase activateStore;
	private final TransferStoreOwnershipUseCase transferStoreOwnership;
	private final ListStoresByOwnerUseCase listStoresByOwner;

	@GetMapping
	public ResponseEntity<List<StoreSummaryResponse>> listMyStores(Authentication auth) {
		UUID ownerId = ((UserPrincipal) auth.getPrincipal()).getId();
		List<StoreSummaryResponse> stores = listStoresByOwner.list(ownerId).stream()
				.map(store -> new StoreSummaryResponse(store.getId(), store.getName().name(), store.getStatus()))
				.toList();
		return ResponseEntity.ok(stores);
	}

    @PostMapping("")
    public ResponseEntity<NewStoreResponse> createStore(Authentication auth, @Valid @RequestBody NewStoreRequest req) {
        UUID id = newStore.newStore(((UserPrincipal) auth.getPrincipal()).getId(), req.name());
        return ResponseEntity.ok().body(new NewStoreResponse(id));
    }

	@PostMapping("/{storeId}/activate")
	public ResponseEntity<ActivateStoreResponse> activateStore(Authentication auth, @PathVariable UUID storeId) {
		ActivateStoreRequest request = new ActivateStoreRequest(storeId);
		UUID actorId = ((UserPrincipal) auth.getPrincipal()).getId();
		activateStore.activateStore(request.storeId(), actorId);
		return ResponseEntity.ok(new ActivateStoreResponse(request.storeId(), StoreStatus.ACTIVE));
	}

	@PostMapping("/{storeId}/transfer-ownership")
	public ResponseEntity<TransferStoreOwnershipResponse> transferStoreOwnership(
			Authentication auth, @PathVariable UUID storeId, @Valid @RequestBody TransferStoreOwnershipRequest request) {
		UUID actorId = ((UserPrincipal) auth.getPrincipal()).getId();
		transferStoreOwnership.transferStore(storeId, actorId, request.newOwnerId());
		return ResponseEntity.ok(new TransferStoreOwnershipResponse(storeId, request.newOwnerId()));
	}
}

package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreResponse;
import com.tcyao.OrderingSystem.catalog.application.port.in.NewStoreUseCase;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/store")
public class StoreController {
    private final NewStoreUseCase newStore;

    @PostMapping("")
    public ResponseEntity<NewStoreResponse> createStore(Authentication auth, @Valid @RequestBody NewStoreRequest req) {
        UUID id = newStore.newStore(((UserPrincipal) auth.getPrincipal()).getId(), req.name());
        return ResponseEntity.ok().body(new NewStoreResponse(id));
    }
}

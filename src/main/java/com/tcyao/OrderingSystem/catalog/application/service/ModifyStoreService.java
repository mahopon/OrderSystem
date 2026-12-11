package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.in.ActivateStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ChangeStoreNameUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.TransferStoreOwnershipUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Transactional
@Service
public class ModifyStoreService implements ChangeStoreNameUseCase, ActivateStoreUseCase, TransferStoreOwnershipUseCase {

	private final LoadStorePort loadStore;
	private final SaveStorePort saveStore;

	@Override
	public void changeStoreName(UUID storeId, UUID actorId, String newName) {
		Store store = loadStore.loadStoreForUpdate(storeId);
		if (!store.getOwner().equals(actorId)) throw new AccessDeniedException("Unauthorized to change this store's name");
		StoreName name = new StoreName(newName);
		store.changeName(name);
		saveStore.saveStore(store);
	}

	@Override
	public void activateStore(UUID storeId, UUID actorId) {
		Store store = loadStore.loadStoreForUpdate(storeId);
		if (!store.getOwner().equals(actorId)) throw new AccessDeniedException("Unauthorized to activate this store");
		store.activateStore();
		saveStore.saveStore(store);
	}

	@Override
	public void transferStore(UUID storeId, UUID actorId, UUID newOwnerId) {
		Store store = loadStore.loadStoreForUpdate(storeId);
		if (!store.getOwner().equals(actorId)) throw new AccessDeniedException("Unauthorized to transfer this store");
		store.transferOwnership(newOwnerId);
		saveStore.saveStore(store);
	}
}

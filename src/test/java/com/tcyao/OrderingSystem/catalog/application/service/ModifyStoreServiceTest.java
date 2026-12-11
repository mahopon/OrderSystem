package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.UUID;

public class ModifyStoreServiceTest {

	@Nested
	class ChangeStoreName {
		@Test
		void ownerCanRenameStore() {
			UUID owner = UUID.randomUUID();
			Store store = new Store(owner, new StoreName("Initial Store Name"), StoreStatus.INACTIVE);
			LoadStorePort loadStore = mock(LoadStorePort.class);
			SaveStorePort saveStore = mock(SaveStorePort.class);
			when(loadStore.loadStoreForUpdate(store.getId())).thenReturn(store);

			ModifyStoreService service = new ModifyStoreService(loadStore, saveStore);

			service.changeStoreName(store.getId(), owner, "New Name New Name");

			assertEquals("New Name New Name", store.getName().name());
			verify(saveStore).saveStore(store);
		}

		@Test
		void nonOwnerCannotRenameStore() {
			UUID owner = UUID.randomUUID();
			UUID otherOwner = UUID.randomUUID();
			Store store = new Store(owner, new StoreName("Initial Store Name"), StoreStatus.INACTIVE);
			LoadStorePort loadStore = mock(LoadStorePort.class);
			SaveStorePort saveStore = mock(SaveStorePort.class);
			when(loadStore.loadStoreForUpdate(store.getId())).thenReturn(store);

			ModifyStoreService service = new ModifyStoreService(loadStore, saveStore);


			assertThrows(AccessDeniedException.class, () -> service.changeStoreName(store.getId(), otherOwner, "short"));
			verifyNoInteractions(saveStore);
		}
	}

	@Nested
	class OwnerOnlyOperations {
		private final UUID owner = UUID.randomUUID();
		private final UUID otherUser = UUID.randomUUID();
		private final Store store = new Store(owner, new StoreName("Initial Store Name"), StoreStatus.INACTIVE);
		private final LoadStorePort loadStore = mock(LoadStorePort.class);
		private final SaveStorePort saveStore = mock(SaveStorePort.class);
		private final ModifyStoreService service = new ModifyStoreService(loadStore, saveStore);

		@BeforeEach
		void setUp() {
			when(loadStore.loadStoreForUpdate(store.getId())).thenReturn(store);
		}

		@Test
		void ownerCanActivateStore() {
			service.activateStore(store.getId(), owner);

			assertEquals(StoreStatus.ACTIVE, store.getStatus());
			verify(saveStore).saveStore(store);
		}

		@Test
		void nonOwnerCannotActivateStore() {
			assertThrows(AccessDeniedException.class, () -> service.activateStore(store.getId(), otherUser));

			assertEquals(StoreStatus.INACTIVE, store.getStatus());
			verifyNoInteractions(saveStore);
		}

		@Test
		void ownerCanTransferStore() {
			service.transferStore(store.getId(), owner, otherUser);

			assertEquals(otherUser, store.getOwner());
			verify(saveStore).saveStore(store);
		}

		@Test
		void nonOwnerCannotTransferStore() {
			assertThrows(AccessDeniedException.class, () -> service.transferStore(store.getId(), otherUser, otherUser));

			assertEquals(owner, store.getOwner());
			verifyNoInteractions(saveStore);
		}
	}
}

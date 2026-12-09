package com.tcyao.OrderingSystem.catalog.application.service;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveStorePort;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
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
            when(loadStore.loadStore(store.getId())).thenReturn(store);

            ModifyStoreService service = new ModifyStoreService(loadStore, saveStore);

            service.changeStoreName(store.getId(), owner, "New Name New Name");

            assertEquals("New Name New Name", store.getName().name());
            verify(saveStore).saveStore(store);
        }

        @Test
        void OwnerCannotChangeStoreName() {
            UUID owner = UUID.randomUUID();
            UUID otherOwner = UUID.randomUUID();
            Store store = new Store(owner, new StoreName("Initial Store Name"), StoreStatus.INACTIVE);
            LoadStorePort loadStore = mock(LoadStorePort.class);
            SaveStorePort saveStore = mock(SaveStorePort.class);
            when(loadStore.loadStore(store.getId())).thenReturn(store);

            ModifyStoreService service = new ModifyStoreService(loadStore, saveStore);


            assertThrows(RuntimeException.class, () -> service.changeStoreName(store.getId(), otherOwner, "short"));
            verifyNoInteractions(saveStore);
        }
    }
}

package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class StoreJpaEntity {
    @Id
    private UUID id;
    private String name;
    private StoreStatus status;
    private Instant createdAt;
    private Instant modifiedAt;

    public static StoreJpaEntity of(Store store) {
        return builder()
                .id(store.getId())
                .name(store.getName().name())
                .status(store.getStatus())
                .createdAt(store.getCreatedAt())
                .modifiedAt(store.getModifiedAt())
                .build();
    }
}

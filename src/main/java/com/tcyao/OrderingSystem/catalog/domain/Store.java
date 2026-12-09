package com.tcyao.OrderingSystem.catalog.domain;

import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Store {
    private final UUID id;
    private UUID owner;
    private StoreName name;
    private StoreStatus status;
    private final Instant createdAt;
    private Instant modifiedAt;

    public Store(UUID owner, StoreName name, StoreStatus status) {
        this.id = UUID.randomUUID();
        this.owner = owner;
        this.name = name;
        this.status = status;
        this.createdAt = Instant.now();
        this.modifiedAt = Instant.now();
    }

    public void changeName(StoreName newName) {
        this.name = Objects.requireNonNull(newName);
        this.modifiedAt = Instant.now();
    }

    public void activateStore() {
        if (status == StoreStatus.ACTIVE) throw new IllegalStateException("Store is already activated");
        this.status = StoreStatus.ACTIVE;
        this.modifiedAt = Instant.now();
    }

    public void idleStore() {
        this.status = StoreStatus.IDLE;
        this.modifiedAt = Instant.now();
    }

    public void transferOwnership(UUID newOwner) {
        this.owner = Objects.requireNonNull(newOwner);
        this.modifiedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "Store{" +
                "id=" + id +
                ", owner=" + owner +
                ", name=" + name +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", modifiedAt=" + modifiedAt +
                '}';
    }
}


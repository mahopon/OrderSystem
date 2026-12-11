package com.tcyao.OrderingSystem.catalog.adapter.out.persistence;

import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListingJpaEntity {
	@Id
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "store_id", nullable = false)
	private StoreJpaEntity store;

	@Column(nullable = false, columnDefinition = "text")
	private String name;

	@Column(nullable = false)
	private int stock;

	@Column(nullable = false)
	private long priceInCents;

	@Column(nullable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant modifiedAt;

	public static ListingJpaEntity of(Listing listing, StoreJpaEntity store) {
		ListingJpaEntity entity = new ListingJpaEntity();
		entity.id = listing.getId();
		entity.store = store;
		entity.name = listing.getName().name();
		entity.stock = listing.getStock().stock();
		entity.priceInCents = listing.getPrice().priceInCents();
		entity.createdAt = listing.getCreatedAt();
		entity.modifiedAt = listing.getModifiedAt();
		return entity;
	}

	public Listing toDomain() {
		return new Listing(id, store.getId(), new ListingName(name), new ListingStock(stock),
				new ListingPrice(priceInCents), createdAt, modifiedAt);
	}
}

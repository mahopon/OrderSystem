package com.tcyao.OrderingSystem.catalog.domain;

import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Listing {
	private final UUID id;
	private final UUID storeId;
	private ListingName name;
	private ListingStock stock;
	private ListingPrice price;
	private final Instant createdAt;
	private Instant modifiedAt;

	public Listing(UUID storeId, ListingName name, ListingStock stock, ListingPrice price) {
		this.storeId = storeId;
		this.name = name;
		this.stock = stock;
		this.price = price;

		this.id = UUID.randomUUID();
		this.createdAt = Instant.now();
		this.modifiedAt = Instant.now();
	}

	public void purchase() {
		if (stock.stock() == 0) throw new IllegalStateException("Insufficient stock");
		stock = new ListingStock(stock.stock() - 1);
		this.modifiedAt = Instant.now();
	}

	public void addStock(int amt) {
		if (amt <= 0) throw new IllegalArgumentException("Stock amount must be positive");
		if (amt > Integer.MAX_VALUE - stock.stock()) throw new IllegalArgumentException("Stock exceeds the maximum");
		stock = new ListingStock(stock.stock() + amt);
		this.modifiedAt = Instant.now();
	}

	public void removeStock(int amt) {
		if (amt <= 0) throw new IllegalArgumentException("Stock amount must be positive");
		stock = new ListingStock(stock.stock() - amt);
		this.modifiedAt = Instant.now();
	}

	public void setStock(ListingStock newStock) {
		stock = Objects.requireNonNull(newStock);
		this.modifiedAt = Instant.now();
	}

	public void changeName(ListingName newName) {
		name = Objects.requireNonNull(newName);
		modifiedAt = Instant.now();
	}

	public void changePrice(ListingPrice newPrice) {
		price = Objects.requireNonNull(newPrice);
		this.modifiedAt = Instant.now();
	}

	@Override
	public String toString() {
		return "Listing{" +
				"id=" + id +
				", storeId=" + storeId +
				", name=" + name +
				", stock=" + stock +
				", price=" + price +
				", createdAt=" + createdAt +
				", modifiedAt=" + modifiedAt +
				'}';
	}
}


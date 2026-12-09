package com.tcyao.OrderingSystem.catalog.domain;

import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListingTest {

	@Test
	void purchaseUpdatesStock() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		listing.purchase();
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("stock=ListingStock[stock=0]"));
	}

	@Test
	void addStockUpdatesStock() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		listing.addStock(2);
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("stock=ListingStock[stock=3]"));
	}

	@Test
	void removeStockUpdatesStock() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		listing.removeStock(1);
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("stock=ListingStock[stock=0]"));
	}

	@Test
	void setStockUpdatesStock() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		listing.setStock(new ListingStock(4));
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("stock=ListingStock[stock=4]"));
	}

	@Test
	void purchaseThrowsWhenSoldOut() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(0));

		// Act
		Executable action = () -> listing.purchase();

		// Assert
		assertThrows(IllegalStateException.class, action);
	}

	@Test
	void addStockThrowsWhenResultIsNegative() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		Executable action = () -> listing.addStock(-2);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void addStockThrowsWhenResultOverflows() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(Integer.MAX_VALUE));

		// Act
		Executable action = () -> listing.addStock(1);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void removeStockThrowsWhenResultIsNegative() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		Executable action = () -> listing.removeStock(2);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void purchaseThrowsWhenCurrentStockIsNull() {
		// Arrange
		Listing listing = listingWithStock(null);

		// Act
		Executable action = () -> listing.purchase();

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void addStockThrowsWhenCurrentStockIsNull() {
		// Arrange
		Listing listing = listingWithStock(null);

		// Act
		Executable action = () -> listing.addStock(1);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void removeStockThrowsWhenCurrentStockIsNull() {
		// Arrange
		Listing listing = listingWithStock(null);

		// Act
		Executable action = () -> listing.removeStock(1);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void setStockRejectsNull() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		Executable action = () -> listing.setStock(null);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void changePriceRejectsNull() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		Executable action = () -> listing.changePrice(null);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void changeNameRejectsNull() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));

		// Act
		Executable action = () -> listing.changeName(null);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void changeNameUpdatesName() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));
		ListingName updatedName = new ListingName("Updated Listing");

		// Act
		listing.changeName(updatedName);
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("name=" + updatedName));
	}

	@Test
	void changePriceUpdatesPrice() {
		// Arrange
		Listing listing = listingWithStock(new ListingStock(1));
		ListingPrice updatedPrice = new ListingPrice(250);

		// Act
		listing.changePrice(updatedPrice);
		String description = listing.toString();

		// Assert
		assertTrue(description.contains("price=" + updatedPrice));
	}

	private Listing listingWithStock(ListingStock stock) {
		return new Listing(UUID.randomUUID(), new ListingName("Catalog Listing"), stock, new ListingPrice(100));
	}
}

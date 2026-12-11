package com.tcyao.OrderingSystem.catalog.domain;

public class StoreAlreadyActiveException extends IllegalStateException {
	public StoreAlreadyActiveException() {
		super("Store is already activated");
	}
}

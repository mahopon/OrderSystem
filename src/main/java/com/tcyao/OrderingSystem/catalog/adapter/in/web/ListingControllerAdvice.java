package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice(assignableTypes = ListingController.class)
public class ListingControllerAdvice {
	@ExceptionHandler(IllegalArgumentException.class)
	public ProblemDetail handleInvalidListing(IllegalArgumentException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ProblemDetail handleUnauthorizedListing(AccessDeniedException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
	}

	@ExceptionHandler(NoSuchElementException.class)
	public ProblemDetail handleMissingListingOrStore() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Listing or store not found");
	}
}

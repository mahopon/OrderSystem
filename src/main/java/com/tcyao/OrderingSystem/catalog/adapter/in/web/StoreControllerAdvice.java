package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.domain.StoreAlreadyActiveException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice(assignableTypes = StoreController.class)
public class StoreControllerAdvice {
	@ExceptionHandler(AccessDeniedException.class)
	public ProblemDetail handleAccessDeniedException(AccessDeniedException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ProblemDetail handleInvalidStore(IllegalArgumentException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(NoSuchElementException.class)
	public ProblemDetail handleMissingStore() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Store not found");
	}

	@ExceptionHandler(StoreAlreadyActiveException.class)
	public ProblemDetail handleAlreadyActiveStore(StoreAlreadyActiveException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleStoreConstraintViolation(DataIntegrityViolationException exception) {
		for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
			if (cause instanceof ConstraintViolationException violation
					&& "uk_store_name".equals(violation.getConstraintName())) {
				return ProblemDetail.forStatusAndDetail(
						HttpStatus.CONFLICT, "A store with that name already exists");
			}
		}
		throw exception;
	}
}

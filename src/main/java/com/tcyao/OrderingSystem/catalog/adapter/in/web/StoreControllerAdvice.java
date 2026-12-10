package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = StoreController.class)
public class StoreControllerAdvice {
	@ExceptionHandler(SecurityException.class)
	public ProblemDetail handleSecurityException(SecurityException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
	}
}

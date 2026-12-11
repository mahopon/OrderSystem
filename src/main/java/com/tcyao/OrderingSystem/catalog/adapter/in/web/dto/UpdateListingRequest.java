package com.tcyao.OrderingSystem.catalog.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class UpdateListingRequest {
	@JsonSetter(nulls = Nulls.FAIL)
	@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
	private String name;

	@JsonSetter(nulls = Nulls.FAIL)
	private Integer stock;

	@JsonSetter(nulls = Nulls.FAIL)
	private Long priceInCents;
}

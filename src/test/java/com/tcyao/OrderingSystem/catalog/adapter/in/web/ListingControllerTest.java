package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.application.port.out.LoadListingPort;
import com.tcyao.OrderingSystem.catalog.application.port.out.LoadStorePort;
import com.tcyao.OrderingSystem.catalog.application.port.out.SaveListingPort;
import com.tcyao.OrderingSystem.catalog.application.service.CreateListingService;
import com.tcyao.OrderingSystem.catalog.application.service.ListListingService;
import com.tcyao.OrderingSystem.catalog.application.service.ModifyListingService;
import com.tcyao.OrderingSystem.catalog.domain.Listing;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingName;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingPrice;
import com.tcyao.OrderingSystem.catalog.domain.value.ListingStock;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ListingControllerTest {
	private final UUID owner = UUID.randomUUID();
	private final Store store = new Store(owner, new StoreName("Catalog Store"), StoreStatus.INACTIVE);
	private final Listing listing = new Listing(store.getId(), new ListingName("Catalog Listing"),
			new ListingStock(5), new ListingPrice(125));
	private final LoadListingPort loadListing = mock(LoadListingPort.class);
	private final LoadStorePort loadStore = mock(LoadStorePort.class);
	private final SaveListingPort saveListing = mock(SaveListingPort.class);
	private final Authentication auth = mock(Authentication.class);
	private final UserPrincipal principal = mock(UserPrincipal.class);
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		when(principal.getId()).thenReturn(owner);
		when(auth.getPrincipal()).thenReturn(principal);
		when(loadStore.loadStore(store.getId())).thenReturn(store);
		when(loadListing.loadListingForUpdate(listing.getId())).thenReturn(listing);
		ModifyListingService modify = new ModifyListingService(loadListing, loadStore, saveListing);
		ListingController controller = new ListingController(new CreateListingService(loadStore, saveListing),
				modify, modify, modify, new ListListingService(loadListing));
		mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new ListingControllerAdvice()).build();
	}

	@Test
	void returnsListingsForStore() throws Exception {
		// Arrange
		when(loadListing.loadListingsByStoreId(store.getId())).thenReturn(List.of(listing));
		MockHttpServletRequestBuilder request = get("/store/{storeId}/listing", store.getId()).principal(auth);

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$[0].storeId").value(store.getId().toString()))
				.andExpect(jsonPath("$[0].name").value("Catalog Listing"))
				.andExpect(jsonPath("$[0].stock").value(5))
				.andExpect(jsonPath("$[0].priceInCents").value(125));
	}

	@Test
	void returnsEmptyArrayWhenStoreHasNoListings() throws Exception {
		// Arrange
		when(loadListing.loadListingsByStoreId(store.getId())).thenReturn(List.of());
		MockHttpServletRequestBuilder request = get("/store/{storeId}/listing", store.getId()).principal(auth);

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk()).andExpect(content().json("[]"));
	}

	@Test
	void rejectsMalformedStoreIdWhenListing() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = get("/store/{storeId}/listing", "invalid").principal(auth);

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadListing);
	}

	@Test
	void createsListing() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":\"Catalog Listing\",\"stock\":0,\"priceInCents\":125}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").isString())
				.andExpect(jsonPath("$.storeId").value(store.getId().toString()))
				.andExpect(jsonPath("$.name").value("Catalog Listing"))
				.andExpect(jsonPath("$.stock").value(0))
				.andExpect(jsonPath("$.priceInCents").value(125));
	}

	@Test
	void addsStock() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":2}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$.stock").value(7));
	}

	@Test
	void removesStock() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("remove-stock").content("{\"amount\":2}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$.stock").value(3));
	}

	@Test
	void setsStock() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"stock\":0}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$.stock").value(0));
	}

	@Test
	void changesName() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"name\":\"Updated Listing\"}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$.name").value("Updated Listing"));
	}

	@Test
	void changesPrice() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"priceInCents\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.listingId").value(listing.getId().toString()))
				.andExpect(jsonPath("$.priceInCents").value(1));
	}

	@Test
	void updatesMultipleListingFieldsInOneSave() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest()
				.content("{\"name\":\"Updated Listing\",\"stock\":0,\"priceInCents\":250}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updated Listing"))
				.andExpect(jsonPath("$.stock").value(0))
				.andExpect(jsonPath("$.priceInCents").value(250));
		verify(saveListing).saveListing(listing);
	}

	@Test
	void rejectsEntirePatchWhenPriceIsInvalid() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest()
				.content("{\"stock\":0,\"priceInCents\":0}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Price must be 1 cent or more"));
		assertEquals(5, listing.getStock().stock());
		verifyNoInteractions(saveListing);
	}

	@Test
	void rejectsNullNewListingName() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":null,\"stock\":5,\"priceInCents\":125}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsBlankNewListingName() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":\" \",\"stock\":5,\"priceInCents\":125}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullInitialStock() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":\"Catalog Listing\",\"stock\":null,\"priceInCents\":125}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullInitialPrice() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":\"Catalog Listing\",\"stock\":5,\"priceInCents\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullAddition() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullRemoval() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("remove-stock").content("{\"amount\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullStock() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"stock\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullUpdatedName() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"name\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsBlankUpdatedName() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"name\":\" \"}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsNullUpdatedPrice() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{\"priceInCents\":null}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsEmptyListingPatch() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = patchListingRequest().content("{}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsMalformedJson() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsMalformedListingId() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = post("/listing/invalid/add-stock").principal(auth).contentType(MediaType.APPLICATION_JSON).content("{\"amount\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void rejectsMissingBody() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = createRequest();

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest());
		verifyNoInteractions(loadStore, loadListing, saveListing);
	}

	@Test
	void returnsBadRequestForDomainError() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = listingRequest("remove-stock").content("{\"amount\":6}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Stock cannot be below 0"));
		verifyNoInteractions(saveListing);
	}

	@Test
	void returnsForbiddenForNonOwner() throws Exception {
		// Arrange
		when(principal.getId()).thenReturn(UUID.randomUUID());
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.detail").value("Only the store owner can modify a listing"));
		verifyNoInteractions(saveListing);
	}

	@Test
	void returnsForbiddenForMissingAuthentication() throws Exception {
		// Arrange
		MockHttpServletRequestBuilder request = post("/listing/{listingId}/add-stock", listing.getId()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"amount\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.detail").value("An authenticated user is required"));
		verifyNoInteractions(saveListing);
	}

	@Test
	void returnsForbiddenForNullPrincipal() throws Exception {
		// Arrange
		when(auth.getPrincipal()).thenReturn(null);
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.detail").value("An authenticated user is required"));
		verifyNoInteractions(saveListing);
	}

	@Test
	void returnsNotFoundForMissingListing() throws Exception {
		// Arrange
		when(loadListing.loadListingForUpdate(listing.getId())).thenThrow(NoSuchElementException.class);
		MockHttpServletRequestBuilder request = listingRequest("add-stock").content("{\"amount\":1}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Listing or store not found"));
		verifyNoInteractions(saveListing);
	}

	@Test
	void returnsNotFoundForMissingStore() throws Exception {
		// Arrange
		when(loadStore.loadStore(store.getId())).thenThrow(NoSuchElementException.class);
		MockHttpServletRequestBuilder request = createRequest().content("{\"name\":\"Catalog Listing\",\"stock\":0,\"priceInCents\":125}");

		// Act
		ResultActions result = mvc.perform(request);

		// Assert
		result.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Listing or store not found"));
		verifyNoInteractions(saveListing);
	}

	private MockHttpServletRequestBuilder createRequest() {
		return post("/store/{storeId}/listing", store.getId()).principal(auth).contentType(MediaType.APPLICATION_JSON);
	}

	private MockHttpServletRequestBuilder listingRequest(String operation) {
		return post("/listing/{listingId}/{operation}", listing.getId(), operation)
				.principal(auth).contentType(MediaType.APPLICATION_JSON);
	}

	private MockHttpServletRequestBuilder patchListingRequest() {
		return patch("/listing/{listingId}", listing.getId())
				.principal(auth).contentType(MediaType.APPLICATION_JSON);
	}
}

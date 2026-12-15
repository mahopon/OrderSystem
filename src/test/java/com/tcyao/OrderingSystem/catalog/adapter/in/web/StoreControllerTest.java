package com.tcyao.OrderingSystem.catalog.adapter.in.web;

import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreRequest;
import com.tcyao.OrderingSystem.catalog.adapter.in.web.dto.NewStoreResponse;
import com.tcyao.OrderingSystem.catalog.application.port.in.ActivateStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.ListStoresByOwnerUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.NewStoreUseCase;
import com.tcyao.OrderingSystem.catalog.application.port.in.TransferStoreOwnershipUseCase;
import com.tcyao.OrderingSystem.catalog.domain.Store;
import com.tcyao.OrderingSystem.catalog.domain.StoreAlreadyActiveException;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreName;
import com.tcyao.OrderingSystem.catalog.domain.value.StoreStatus;
import com.tcyao.OrderingSystem.identity.dto.UserPrincipal;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StoreControllerTest {

	private final UUID owner = UUID.randomUUID();
	private final NewStoreUseCase newStore = mock(NewStoreUseCase.class);
	private final ActivateStoreUseCase activateStore = mock(ActivateStoreUseCase.class);
	private final TransferStoreOwnershipUseCase transferStore = mock(TransferStoreOwnershipUseCase.class);
	private final ListStoresByOwnerUseCase listStoresByOwner = mock(ListStoresByOwnerUseCase.class);
	private final StoreController controller = new StoreController(newStore, activateStore, transferStore, listStoresByOwner);
	private final Authentication auth = mock(Authentication.class);

	@BeforeEach
	void authenticateOwner() {
		UserPrincipal principal = mock(UserPrincipal.class);
		when(principal.getId()).thenReturn(owner);
		when(auth.getPrincipal()).thenReturn(principal);
	}

	@Test
	void returnsOk() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");
		UUID storeId = UUID.randomUUID();
		when(newStore.newStore(owner, request.name())).thenReturn(storeId);

		// Act
		ResponseEntity<NewStoreResponse> response = controller.createStore(auth, request);

		// Assert
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void returnsNewStoreId() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");
		UUID storeId = UUID.randomUUID();
		when(newStore.newStore(owner, request.name())).thenReturn(storeId);

		// Act
		ResponseEntity<NewStoreResponse> response = controller.createStore(auth, request);

		// Assert
		assertEquals(storeId, response.getBody().storeId());
	}

	@Test
	void passesAuthenticatedOwnerToUseCase() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");

		// Act
		controller.createStore(auth, request);

		// Assert
		verify(newStore).newStore(eq(owner), any());
	}

	@Test
	void passesRequestedNameToUseCase() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");

		// Act
		controller.createStore(auth, request);

		// Assert
		verify(newStore).newStore(any(), eq(request.name()));
	}

	@Test
	void passesNullNameToUseCaseWhenInvokedDirectly() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest(null);

		// Act
		controller.createStore(auth, request);

		// Assert
		verify(newStore).newStore(any(), isNull());
	}

	@Test
	void rejectsNullAuthentication() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");

		// Act
		Executable action = () -> controller.createStore(null, request);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void rejectsNullPrincipal() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");
		when(auth.getPrincipal()).thenReturn(null);

		// Act
		Executable action = () -> controller.createStore(auth, request);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void rejectsUnexpectedPrincipalType() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");
		when(auth.getPrincipal()).thenReturn("anonymous");

		// Act
		Executable action = () -> controller.createStore(auth, request);

		// Assert
		assertThrows(ClassCastException.class, action);
	}

	@Test
	void rejectsNullRequest() {
		// Arrange
		NewStoreRequest request = null;

		// Act
		Executable action = () -> controller.createStore(auth, request);

		// Assert
		assertThrows(NullPointerException.class, action);
	}

	@Test
	void propagatesUseCaseFailure() {
		// Arrange
		NewStoreRequest request = new NewStoreRequest("Catalog Store");
		when(newStore.newStore(owner, request.name())).thenThrow(new IllegalArgumentException("Invalid store"));

		// Act
		Executable action = () -> controller.createStore(auth, request);

		// Assert
		assertThrows(IllegalArgumentException.class, action);
	}

	@Test
	void rejectsHttpRequestWithNullName() throws Exception {
		// Arrange
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		// Act
		ResultActions result = mvc.perform(post("/store").principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"name":null}
						"""));

		// Assert
		result.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsHttpRequestWithBlankName() throws Exception {
		// Arrange
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		// Act
		ResultActions result = mvc.perform(post("/store").principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"name":" "}
						"""));

		// Assert
		result.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsHttpRequestWithMissingName() throws Exception {
		// Arrange
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		// Act
		ResultActions result = mvc.perform(post("/store").principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{}
						"""));

		// Assert
		result.andExpect(status().isBadRequest());
	}

	@Test
	void activatesStoreWithoutRequestBody() throws Exception {
		UUID storeId = UUID.randomUUID();
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		mvc.perform(post("/store/{storeId}/activate", storeId).principal(auth))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.storeId").value(storeId.toString()))
				.andExpect(jsonPath("$.status").value("ACTIVE"));

		verify(activateStore).activateStore(storeId, owner);
	}

	@Test
	void transfersStoreToRequestedOwner() throws Exception {
		UUID storeId = UUID.randomUUID();
		UUID newOwnerId = UUID.randomUUID();
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		mvc.perform(post("/store/{storeId}/transfer-ownership", storeId).principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"newOwnerId":"%s"}
						""".formatted(newOwnerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.storeId").value(storeId.toString()))
				.andExpect(jsonPath("$.newOwnerId").value(newOwnerId.toString()));

		verify(transferStore).transferStore(storeId, owner, newOwnerId);
	}

	@Test
	void rejectsTransferWithoutNewOwner() throws Exception {
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		mvc.perform(post("/store/{storeId}/transfer-ownership", UUID.randomUUID()).principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(transferStore);
	}

	@Test
	void returnsForbiddenWhenActivationIsDenied() throws Exception {
		UUID storeId = UUID.randomUUID();
		doThrow(new AccessDeniedException("Unauthorized to activate this store")).when(activateStore)
				.activateStore(storeId, owner);
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new StoreControllerAdvice()).build();

		mvc.perform(post("/store/{storeId}/activate", storeId).principal(auth))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.detail").value("Unauthorized to activate this store"));
	}

	@Test
	void returnsBadRequestForShortStoreName() throws Exception {
		// Arrange
		when(newStore.newStore(owner, "Short"))
				.thenThrow(new IllegalArgumentException("Store name must be 10 characters or more"));
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new StoreControllerAdvice()).build();

		// Act
		ResultActions result = mvc.perform(post("/store").principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Short\"}"));

		// Assert
		result.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Store name must be 10 characters or more"));
	}

	@Test
	void returnsNotFoundWhenStoreIsMissing() throws Exception {
		// Arrange
		UUID storeId = UUID.randomUUID();
		doThrow(new NoSuchElementException()).when(activateStore).activateStore(storeId, owner);
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new StoreControllerAdvice()).build();

		// Act
		ResultActions result = mvc.perform(post("/store/{storeId}/activate", storeId).principal(auth));

		// Assert
		result.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Store not found"));
	}

	@Test
	void returnsConflictWhenStoreIsAlreadyActive() throws Exception {
		// Arrange
		UUID storeId = UUID.randomUUID();
		doThrow(new StoreAlreadyActiveException()).when(activateStore).activateStore(storeId, owner);
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new StoreControllerAdvice()).build();

		// Act
		ResultActions result = mvc.perform(post("/store/{storeId}/activate", storeId).principal(auth));

		// Assert
		result.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Store is already activated"));
	}

	@Test
	void listsStoresForAuthenticatedOwner() throws Exception {
		// Arrange
		Store store = new Store(owner, new StoreName("Catalog Store"), StoreStatus.ACTIVE);
		when(listStoresByOwner.list(owner)).thenReturn(List.of(store));
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		// Act
		ResultActions result = mvc.perform(get("/store").principal(auth));

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].storeId").value(store.getId().toString()))
				.andExpect(jsonPath("$[0].name").value("Catalog Store"))
				.andExpect(jsonPath("$[0].status").value("ACTIVE"));
		verify(listStoresByOwner).list(owner);
	}

	@Test
	void returnsEmptyListWhenOwnerHasNoStores() throws Exception {
		// Arrange
		when(listStoresByOwner.list(owner)).thenReturn(List.of());
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

		// Act
		ResultActions result = mvc.perform(get("/store").principal(auth));

		// Assert
		result.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void returnsConflictWhenStoreNameAlreadyExists() throws Exception {
		// Arrange
		ConstraintViolationException violation = new ConstraintViolationException(
				"Duplicate store name", new SQLException("Duplicate key", "23505"), "uk_store_name");
		when(newStore.newStore(owner, "Catalog Store"))
				.thenThrow(new DataIntegrityViolationException("Store insert failed", violation));
		MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new StoreControllerAdvice()).build();

		// Act
		ResultActions result = mvc.perform(post("/store").principal(auth)
				.contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Catalog Store\"}"));

		// Assert
		result.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("A store with that name already exists"));
	}
}

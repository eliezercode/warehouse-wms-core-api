package com.warehouse.core.picking.web;

import com.warehouse.core.picking.service.PickingService;
import com.warehouse.core.picking.web.PickingController.PickingResponse;
import com.warehouse.core.shared.domain.DocumentStatus;
import com.warehouse.core.shared.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PickingControllerWebMvcTest {

	private MockMvc mockMvc;

	@Mock
	private PickingService pickingService;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new PickingController(pickingService))
				.setControllerAdvice(new GlobalExceptionHandler())
				.setMessageConverters(new MappingJackson2HttpMessageConverter())
				.build();
	}

	@Test
	void createDraftReturns201() throws Exception {
		UUID id = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(pickingService.createDraft(any())).thenReturn(new PickingResponse(
				id, "PK-DEMO0001", DocumentStatus.DRAFT, null,
				List.of(new PickingResponse.Line(UUID.randomUUID(), 1, productId, 4, List.of()))));

		mockMvc.perform(post("/api/v1/pickings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"observations":"demo","lines":[{"productId":"%s","quantity":4}]}
								""".formatted(productId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.documentNumber").value("PK-DEMO0001"))
				.andExpect(jsonPath("$.status").value("DRAFT"));
	}
}
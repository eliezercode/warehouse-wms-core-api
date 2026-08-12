package com.warehouse.core.picking.web;

import com.warehouse.core.picking.service.PickingService;
import com.warehouse.core.shared.domain.DocumentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pickings")
@RequiredArgsConstructor
public class PickingController {

	private final PickingService pickingService;

	@PostMapping
	@PreAuthorize("hasAnyAuthority('VENDOR','CONTROL','ADMIN')")
	public ResponseEntity<PickingResponse> create(@Valid @RequestBody SavePickingRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(pickingService.createDraft(request));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('VENDOR','CONTROL','ADMIN')")
	public PickingResponse get(@PathVariable UUID id) {
		return pickingService.get(id);
	}

	@PostMapping("/{id}/confirm")
	@PreAuthorize("hasAnyAuthority('VENDOR','CONTROL','ADMIN')")
	public PickingResponse confirm(@PathVariable UUID id) {
		return pickingService.confirm(id);
	}

	public record SavePickingRequest(
			@Size(max = 500) String observations,
			@NotEmpty List<@Valid LineRequest> lines
	) {}

	public record LineRequest(
			@NotNull UUID productId,
			@Min(1) int quantity
	) {}

	public record PickingResponse(
			UUID id,
			String documentNumber,
			DocumentStatus status,
			String observations,
			List<Line> lines
	) {
		public record Line(
				UUID id,
				int lineNumber,
				UUID productId,
				int quantity,
				List<LotAssignment> lotAssignments
		) {}

		public record LotAssignment(
				UUID lotId,
				String lotCode,
				LocalDate expirationDate,
				int quantity
		) {}
	}
}
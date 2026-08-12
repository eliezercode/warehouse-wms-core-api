package com.warehouse.core.picking.service;

import com.warehouse.core.picking.internal.Picking;
import com.warehouse.core.picking.internal.PickingLine;
import com.warehouse.core.picking.internal.PickingRepository;
import com.warehouse.core.picking.web.PickingController.PickingResponse;
import com.warehouse.core.picking.web.PickingController.SavePickingRequest;
import com.warehouse.core.product.ProductApi;
import com.warehouse.core.shared.domain.DocumentStatus;
import com.warehouse.core.shared.exception.BusinessException;
import com.warehouse.core.shared.security.AuthenticatedUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Fachada de aplicación de picking (estilo CQRS ligero).
 * Separación en este sample:
 * Query → {@link PickingQueryService}
 * Confirmación (comando) → {@link PickingConfirmationService}
 * Alta de borrador (comando) → este fachada, para no añadir un cuarto servicio
 * En el producto original el patrón CQRS se aplica de forma plena
 * ({@code PickingQueryService}, {@code PickingConfirmationService},
 * {@code PickingCancellationService}, {@code PickingLineBuilder}, etc.).
 * Aquí se colapsó a propósito para mantener el repositorio de muestra revisable
 * sin perder la señal de comando/consulta y fachada delgada.
 */
@Service
@RequiredArgsConstructor
public class PickingService {

	private final PickingRepository pickingRepository;
	private final PickingQueryService pickingQueryService;
	private final PickingConfirmationService pickingConfirmationService;
	private final ProductApi productApi;
	private final AuthenticatedUserProvider authenticatedUserProvider;

	@Transactional(readOnly = true)
	public PickingResponse get(UUID id) {
		return pickingQueryService.get(id);
	}

	@Transactional
	public PickingResponse confirm(UUID id) {
		return pickingConfirmationService.confirm(id);
	}

	@Transactional
	public PickingResponse createDraft(SavePickingRequest request) {
		UUID userId = authenticatedUserProvider.getCurrentUserId();
		if (request.lines() == null || request.lines().isEmpty()) {
			throw new BusinessException("Debe incluir al menos una línea");
		}

		Picking picking = Picking.builder()
				.documentNumber(nextDocumentNumber())
				.status(DocumentStatus.DRAFT)
				.observations(request.observations())
				.createdBy(userId)
				.lines(new ArrayList<>())
				.build();

		int lineNumber = 1;
		for (var lineReq : request.lines()) {
			if (!productApi.isActive(lineReq.productId())) {
				throw new BusinessException("Producto inactivo o inexistente: " + lineReq.productId());
			}
			if (lineReq.quantity() <= 0) {
				throw new BusinessException("La cantidad debe ser mayor que cero");
			}
			PickingLine line = PickingLine.builder()
					.picking(picking)
					.lineNumber(lineNumber++)
					.productId(lineReq.productId())
					.quantity(lineReq.quantity())
					.lotAssignments(new ArrayList<>())
					.build();
			picking.getLines().add(line);
		}

		return pickingQueryService.toResponse(pickingRepository.save(picking));
	}

	private static String nextDocumentNumber() {
		return "PK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}
}
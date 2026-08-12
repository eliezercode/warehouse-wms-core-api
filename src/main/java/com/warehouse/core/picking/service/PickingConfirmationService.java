package com.warehouse.core.picking.service;

import com.warehouse.core.inventory.InventoryApi;
import com.warehouse.core.inventory.dto.FefoOutboundResult;
import com.warehouse.core.inventory.dto.LotAllocationDto;
import com.warehouse.core.picking.internal.Picking;
import com.warehouse.core.picking.internal.PickingLine;
import com.warehouse.core.picking.internal.PickingLotAssignment;
import com.warehouse.core.picking.internal.PickingRepository;
import com.warehouse.core.picking.web.PickingController.PickingResponse;
import com.warehouse.core.product.ProductApi;
import com.warehouse.core.shared.domain.DocumentStatus;
import com.warehouse.core.shared.exception.BusinessException;
import com.warehouse.core.shared.security.AuthenticatedUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Comando de confirmación: DRAFT → CONFIRMED vía {@link InventoryApi#registerPickingOutboundFefo}.
 * En el producto completo convive con {@code PickingCancellationService} y builders de línea;
 * en este sample solo se muestra el comando que muta stock (FEFO).
 */
@Service
@RequiredArgsConstructor
class PickingConfirmationService {

	private final PickingRepository pickingRepository;
	private final PickingQueryService pickingQueryService;
	private final ProductApi productApi;
	private final InventoryApi inventoryApi;
	private final AuthenticatedUserProvider authenticatedUserProvider;

	@Transactional
	public PickingResponse confirm(UUID id) {
		Picking picking = pickingQueryService.findWithDetailsOrThrow(id);
		if (picking.getStatus() != DocumentStatus.DRAFT) {
			throw new BusinessException("Solo se pueden confirmar pickings en borrador");
		}
		if (picking.getLines().isEmpty()) {
			throw new BusinessException("Debe incluir al menos una línea");
		}

		UUID userId = authenticatedUserProvider.getCurrentUserId();
		Instant now = Instant.now();

		for (PickingLine line : picking.getLines()) {
			if (!productApi.isActive(line.getProductId())) {
				throw new BusinessException("Producto inactivo: " + line.getProductId());
			}
			FefoOutboundResult result = inventoryApi.registerPickingOutboundFefo(
					line.getProductId(), line.getQuantity(), picking.getId(), userId);

			line.getLotAssignments().clear();
			for (LotAllocationDto allocation : result.allocations()) {
				line.getLotAssignments().add(PickingLotAssignment.builder()
						.pickingLine(line)
						.lotId(allocation.lotId())
						.lotCode(allocation.lotCode())
						.expirationDate(allocation.expirationDate())
						.quantity(allocation.quantity())
						.build());
			}
		}

		picking.setStatus(DocumentStatus.CONFIRMED);
		picking.setConfirmedAt(now);
		picking.setConfirmedBy(userId);
		return pickingQueryService.toResponse(pickingRepository.save(picking));
	}
}
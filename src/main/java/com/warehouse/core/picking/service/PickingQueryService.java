package com.warehouse.core.picking.service;

import com.warehouse.core.picking.internal.Picking;
import com.warehouse.core.picking.internal.PickingRepository;
import com.warehouse.core.picking.web.PickingController.PickingResponse;
import com.warehouse.core.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Lado query de picking (lectura).
 * En el producto completo también cubre listados paginados y filtros;
 * aquí se colapsó a {@code get} para no inflar el sample.
 */
@Service
@RequiredArgsConstructor
public class PickingQueryService {

	private final PickingRepository pickingRepository;

	@Transactional(readOnly = true)
	public PickingResponse get(UUID id) {
		return toResponse(findWithDetailsOrThrow(id));
	}

	@Transactional(readOnly = true)
	public Picking findWithDetailsOrThrow(UUID id) {
		return pickingRepository.findWithDetailsById(id)
				.orElseThrow(() -> new BusinessException("Picking no encontrado"));
	}

	PickingResponse toResponse(Picking picking) {
		List<PickingResponse.Line> lines = picking.getLines().stream()
				.map(line -> new PickingResponse.Line(
						line.getId(),
						line.getLineNumber(),
						line.getProductId(),
						line.getQuantity(),
						line.getLotAssignments().stream()
								.map(a -> new PickingResponse.LotAssignment(
										a.getLotId(), a.getLotCode(), a.getExpirationDate(), a.getQuantity()))
								.toList()))
				.toList();
		return new PickingResponse(
				picking.getId(),
				picking.getDocumentNumber(),
				picking.getStatus(),
				picking.getObservations(),
				lines);
	}
}

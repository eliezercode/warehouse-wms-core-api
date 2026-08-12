package com.warehouse.core.inventory;

import com.warehouse.core.inventory.dto.FefoOutboundResult;
import com.warehouse.core.inventory.dto.LotAllocationDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Único mutador de stock del monolito. Otros módulos orquestan documentos y delegan aquí.
 */
public interface InventoryApi {

	int getGlobalQuantity(UUID productId);

	void registerInbound(
			UUID productId,
			String lotCode,
			LocalDate expirationDate,
			int quantity,
			UUID documentId,
			UUID userId);

	List<LotAllocationDto> allocateFefo(UUID productId, int quantity);

	FefoOutboundResult registerPickingOutboundFefo(
			UUID productId, int quantity, UUID documentId, UUID userId);
}

package com.warehouse.core.inventory.service;

import com.warehouse.core.inventory.InventoryApi;
import com.warehouse.core.inventory.dto.FefoOutboundResult;
import com.warehouse.core.inventory.dto.LotAllocationDto;
import com.warehouse.core.inventory.internal.InventoryMovement;
import com.warehouse.core.inventory.internal.InventoryMovementRepository;
import com.warehouse.core.inventory.internal.Lot;
import com.warehouse.core.inventory.internal.LotBalance;
import com.warehouse.core.inventory.internal.LotBalanceRepository;
import com.warehouse.core.inventory.internal.LotRepository;
import com.warehouse.core.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryApiImpl implements InventoryApi {

	private final LotRepository lotRepository;
	private final LotBalanceRepository lotBalanceRepository;
	private final InventoryMovementRepository inventoryMovementRepository;
	private final FefoAllocationService fefoAllocationService;

	@Override
	@Transactional(readOnly = true)
	public int getGlobalQuantity(UUID productId) {
		return lotBalanceRepository.sumQuantityByProductId(productId);
	}

	@Override
	@Transactional
	public void registerInbound(
			UUID productId,
			String lotCode,
			LocalDate expirationDate,
			int quantity,
			UUID documentId,
			UUID userId) {
		if (quantity <= 0) {
			throw new BusinessException("La cantidad debe ser mayor que cero");
		}
		String normalized = lotCode.trim();
		Instant now = Instant.now();

		Lot lot = lotRepository.findWithBalanceByIdentity(productId, normalized, expirationDate)
				.orElseGet(() -> createLot(productId, normalized, expirationDate, now));

		lot.getBalance().setQuantity(lot.getBalance().getQuantity() + quantity);
		lotRepository.save(lot);

		inventoryMovementRepository.save(InventoryMovement.builder()
				.movementType(InventoryMovement.MovementType.SUPPLIER_INBOUND)
				.lotId(lot.getId())
				.quantity(quantity)
				.documentType(InventoryMovement.DocumentType.RECEIPT)
				.documentId(documentId)
				.userId(userId)
				.movementAt(now)
				.build());
	}

	@Override
	@Transactional(readOnly = true)
	public List<LotAllocationDto> allocateFefo(UUID productId, int quantity) {
		return fefoAllocationService.allocateFefo(productId, quantity);
	}

	@Override
	@Transactional
	public FefoOutboundResult registerPickingOutboundFefo(
			UUID productId, int quantity, UUID documentId, UUID userId) {
		return fefoAllocationService.registerPickingOutboundFefo(productId, quantity, documentId, userId);
	}

	private Lot createLot(UUID productId, String lotCode, LocalDate expirationDate, Instant now) {
		Lot lot = Lot.builder()
				.productId(productId)
				.lotCode(lotCode)
				.expirationDate(expirationDate)
				.firstInboundAt(now)
				.build();
		LotBalance balance = LotBalance.builder().lot(lot).quantity(0).build();
		lot.setBalance(balance);
		return lot;
	}
}
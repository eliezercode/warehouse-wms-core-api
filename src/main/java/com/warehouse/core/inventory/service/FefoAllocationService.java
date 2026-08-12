package com.warehouse.core.inventory.service;

import com.warehouse.core.inventory.dto.FefoOutboundResult;
import com.warehouse.core.inventory.dto.LotAllocationDto;
import com.warehouse.core.inventory.internal.InventoryMovement;
import com.warehouse.core.inventory.internal.InventoryMovementRepository;
import com.warehouse.core.inventory.internal.Lot;
import com.warehouse.core.inventory.internal.LotBalance;
import com.warehouse.core.inventory.internal.LotBalanceRepository;
import com.warehouse.core.inventory.internal.LotRepository;
import com.warehouse.core.shared.exception.BusinessException;
import com.warehouse.core.shared.exception.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Asignación FEFO (First Expiry, First Out) con bloqueo pesimista de saldos.
 */
@Service
@RequiredArgsConstructor
public class FefoAllocationService {

	private final LotRepository lotRepository;
	private final LotBalanceRepository lotBalanceRepository;
	private final InventoryMovementRepository inventoryMovementRepository;

	@Transactional(readOnly = true)
	public List<LotAllocationDto> allocateFefo(UUID productId, int quantity) {
		validatePositive(quantity);
		return allocateFromLots(lotRepository.findAvailableLotsForFefo(productId), quantity);
	}

	@Transactional
	public FefoOutboundResult registerPickingOutboundFefo(
			UUID productId, int quantity, UUID documentId, UUID userId) {
		validatePositive(quantity);

		int remaining = quantity;
		List<LotAllocationDto> allocations = new ArrayList<>();
		boolean fefoAdjusted = false;
		Instant now = Instant.now();

		List<Lot> lots = lotRepository.findAvailableLotsForFefo(productId);
		for (Lot lot : lots) {
			if (remaining <= 0) {
				break;
			}

			LotBalance balance = lotBalanceRepository.findByLotIdForUpdate(lot.getId())
					.orElseThrow(() -> new BusinessException("Saldo de lote no encontrado"));

			int available = balance.getQuantity();
			if (available <= 0) {
				fefoAdjusted = true;
				continue;
			}

			int assigned = Math.min(available, remaining);
			balance.setQuantity(available - assigned);
			lotBalanceRepository.save(balance);

			inventoryMovementRepository.save(InventoryMovement.builder()
					.movementType(InventoryMovement.MovementType.PICKING_OUTBOUND)
					.lotId(lot.getId())
					.quantity(-assigned)
					.documentType(InventoryMovement.DocumentType.PICKING)
					.documentId(documentId)
					.userId(userId)
					.movementAt(now)
					.build());

			allocations.add(new LotAllocationDto(
					lot.getId(), lot.getLotCode(), lot.getExpirationDate(), assigned));
			remaining -= assigned;
		}

		if (remaining > 0) {
			throw InsufficientStockException.concurrentPicking();
		}

		return new FefoOutboundResult(allocations, fefoAdjusted);
	}

	private List<LotAllocationDto> allocateFromLots(List<Lot> lots, int quantity) {
		int remaining = quantity;
		List<LotAllocationDto> allocations = new ArrayList<>();
		for (Lot lot : lots) {
			if (remaining <= 0) {
				break;
			}
			int available = lot.getBalance().getQuantity();
			if (available <= 0) {
				continue;
			}
			int assigned = Math.min(available, remaining);
			allocations.add(new LotAllocationDto(
					lot.getId(), lot.getLotCode(), lot.getExpirationDate(), assigned));
			remaining -= assigned;
		}
		if (remaining > 0) {
			throw new InsufficientStockException("Stock insuficiente para la cantidad solicitada");
		}
		return allocations;
	}

	private static void validatePositive(int quantity) {
		if (quantity <= 0) {
			throw new BusinessException("La cantidad debe ser mayor que cero");
		}
	}
}
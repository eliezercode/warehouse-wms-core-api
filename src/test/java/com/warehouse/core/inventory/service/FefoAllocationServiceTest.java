package com.warehouse.core.inventory.service;

import com.warehouse.core.inventory.dto.FefoOutboundResult;
import com.warehouse.core.inventory.dto.LotAllocationDto;
import com.warehouse.core.inventory.internal.InventoryMovementRepository;
import com.warehouse.core.inventory.internal.Lot;
import com.warehouse.core.inventory.internal.LotBalance;
import com.warehouse.core.inventory.internal.LotBalanceRepository;
import com.warehouse.core.inventory.internal.LotRepository;
import com.warehouse.core.shared.exception.InsufficientStockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FefoAllocationServiceTest {

	@Mock LotRepository lotRepository;
	@Mock LotBalanceRepository lotBalanceRepository;
	@Mock InventoryMovementRepository inventoryMovementRepository;

	@InjectMocks FefoAllocationService service;

	UUID productId;
	Lot earlyLot;
	Lot lateLot;

	@BeforeEach
	void setUp() {
		productId = UUID.randomUUID();
		earlyLot = lot("LOT-A", LocalDate.of(2026, 3, 1), 5);
		lateLot = lot("LOT-B", LocalDate.of(2026, 9, 1), 10);
	}

	@Test
	void allocateFefoPrefersEarlierExpiration() {
		when(lotRepository.findAvailableLotsForFefo(productId)).thenReturn(List.of(earlyLot, lateLot));

		List<LotAllocationDto> allocations = service.allocateFefo(productId, 7);

		assertThat(allocations).hasSize(2);
		assertThat(allocations.get(0).lotCode()).isEqualTo("LOT-A");
		assertThat(allocations.get(0).quantity()).isEqualTo(5);
		assertThat(allocations.get(1).lotCode()).isEqualTo("LOT-B");
		assertThat(allocations.get(1).quantity()).isEqualTo(2);
	}

	@Test
	void registerOutboundLocksAndDeductsBalance() {
		when(lotRepository.findAvailableLotsForFefo(productId)).thenReturn(List.of(earlyLot));
		when(lotBalanceRepository.findByLotIdForUpdate(earlyLot.getId()))
				.thenReturn(Optional.of(earlyLot.getBalance()));

		FefoOutboundResult result = service.registerPickingOutboundFefo(
				productId, 3, UUID.randomUUID(), UUID.randomUUID());

		assertThat(result.allocations()).hasSize(1);
		assertThat(earlyLot.getBalance().getQuantity()).isEqualTo(2);
		verify(inventoryMovementRepository).save(any());
	}

	@Test
	void registerOutboundThrowsWhenStockInsufficient() {
		when(lotRepository.findAvailableLotsForFefo(productId)).thenReturn(List.of(earlyLot));
		when(lotBalanceRepository.findByLotIdForUpdate(earlyLot.getId()))
				.thenReturn(Optional.of(earlyLot.getBalance()));

		assertThatThrownBy(() -> service.registerPickingOutboundFefo(
				productId, 99, UUID.randomUUID(), UUID.randomUUID()))
				.isInstanceOf(InsufficientStockException.class)
				.hasMessageContaining("Sin STOCK");
	}

	private static Lot lot(String code, LocalDate expiration, int qty) {
		Lot lot = Lot.builder()
				.id(UUID.randomUUID())
				.productId(UUID.randomUUID())
				.lotCode(code)
				.expirationDate(expiration)
				.firstInboundAt(Instant.parse("2026-01-01T00:00:00Z"))
				.build();
		LotBalance balance = LotBalance.builder().id(UUID.randomUUID()).lot(lot).quantity(qty).build();
		lot.setBalance(balance);
		return lot;
	}
}
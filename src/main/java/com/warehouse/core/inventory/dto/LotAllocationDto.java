package com.warehouse.core.inventory.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LotAllocationDto(
		UUID lotId,
		String lotCode,
		LocalDate expirationDate,
		int quantity
) {}
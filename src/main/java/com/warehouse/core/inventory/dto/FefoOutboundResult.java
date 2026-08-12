package com.warehouse.core.inventory.dto;

import java.util.List;

public record FefoOutboundResult(
		List<LotAllocationDto> allocations,
		boolean fefoAdjusted
) {}
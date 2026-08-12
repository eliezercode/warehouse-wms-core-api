package com.warehouse.core.product;

import java.util.Optional;
import java.util.UUID;

/**
 * Contrato público del módulo product.
 */
public interface ProductApi {

	Optional<ProductSummary> findById(UUID id);

	boolean isActive(UUID productId);

	record ProductSummary(UUID id, String sku, String description, int unitsPerBox, boolean active) {}
}

package com.warehouse.core.product.service;

import com.warehouse.core.product.ProductApi;
import com.warehouse.core.product.internal.Product;
import com.warehouse.core.product.internal.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductApiImpl implements ProductApi {

	private final ProductRepository productRepository;

	@Override
	@Transactional(readOnly = true)
	public Optional<ProductSummary> findById(UUID id) {
		return productRepository.findById(id).map(this::toSummary);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean isActive(UUID productId) {
		return productRepository.findById(productId).map(Product::isActive).orElse(false);
	}

	private ProductSummary toSummary(Product product) {
		return new ProductSummary(
				product.getId(),
				product.getSku(),
				product.getDescription(),
				product.getUnitsPerBox(),
				product.isActive());
	}
}
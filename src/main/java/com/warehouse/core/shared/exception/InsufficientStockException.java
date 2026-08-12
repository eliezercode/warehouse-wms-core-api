package com.warehouse.core.shared.exception;

public class InsufficientStockException extends BusinessException {

	public static final String CONCURRENT_PICKING_MESSAGE =
			"Sin STOCK: otro usuario ha generado un picking con todo lo disponible.";

	public InsufficientStockException(String message) {
		super(message);
	}

	public static InsufficientStockException concurrentPicking() {
		return new InsufficientStockException(CONCURRENT_PICKING_MESSAGE);
	}
}
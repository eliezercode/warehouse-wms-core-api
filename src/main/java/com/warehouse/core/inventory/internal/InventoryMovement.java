package com.warehouse.core.inventory.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_movements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryMovement {

	public enum MovementType {
		SUPPLIER_INBOUND,
		PICKING_OUTBOUND
	}

	public enum DocumentType {
		RECEIPT,
		PICKING
	}

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "movement_type", nullable = false, length = 32)
	private MovementType movementType;

	@Column(name = "lot_id", nullable = false)
	private UUID lotId;

	@Column(nullable = false)
	private int quantity;

	@Enumerated(EnumType.STRING)
	@Column(name = "document_type", nullable = false, length = 32)
	private DocumentType documentType;

	@Column(name = "document_id", nullable = false)
	private UUID documentId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "movement_at", nullable = false)
	private Instant movementAt;
}
package com.warehouse.core.picking.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "picking_lot_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickingLotAssignment {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "picking_line_id", nullable = false)
	private PickingLine pickingLine;

	@Column(name = "lot_id", nullable = false)
	private UUID lotId;

	@Column(name = "lot_code", nullable = false, length = 64)
	private String lotCode;

	@Column(name = "expiration_date", nullable = false)
	private LocalDate expirationDate;

	@Column(nullable = false)
	private int quantity;
}
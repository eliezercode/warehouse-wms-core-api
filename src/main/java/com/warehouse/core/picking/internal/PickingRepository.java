package com.warehouse.core.picking.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PickingRepository extends JpaRepository<Picking, UUID> {

	@Query("""
			SELECT p FROM Picking p
			LEFT JOIN FETCH p.lines
			WHERE p.id = :id
			""")
	Optional<Picking> findWithDetailsById(@Param("id") UUID id);
}
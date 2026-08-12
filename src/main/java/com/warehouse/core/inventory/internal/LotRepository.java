package com.warehouse.core.inventory.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LotRepository extends JpaRepository<Lot, UUID> {

	@Query("""
			SELECT l FROM Lot l JOIN FETCH l.balance
			WHERE l.productId = :productId
			  AND l.lotCode = :lotCode
			  AND l.expirationDate = :expirationDate
			""")
	Optional<Lot> findWithBalanceByIdentity(
			@Param("productId") UUID productId,
			@Param("lotCode") String lotCode,
			@Param("expirationDate") LocalDate expirationDate);

	@Query("""
			SELECT l FROM Lot l JOIN FETCH l.balance lb
			WHERE l.productId = :productId AND lb.quantity > 0
			ORDER BY l.expirationDate ASC, l.firstInboundAt ASC
			""")
	List<Lot> findAvailableLotsForFefo(@Param("productId") UUID productId);
}
package com.warehouse.core.inventory.internal;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface LotBalanceRepository extends JpaRepository<LotBalance, UUID> {

	@Query("""
			SELECT COALESCE(SUM(lb.quantity), 0)
			FROM LotBalance lb JOIN lb.lot l
			WHERE l.productId = :productId
			""")
	int sumQuantityByProductId(@Param("productId") UUID productId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT lb FROM LotBalance lb WHERE lb.lot.id = :lotId")
	Optional<LotBalance> findByLotIdForUpdate(@Param("lotId") UUID lotId);
}
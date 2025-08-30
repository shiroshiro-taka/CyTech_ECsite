package com.example.CyTech_ECsite.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.SaleItem;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {
    
    @Query("SELECT s FROM SaleItem s WHERE s.startMonth <= :now AND s.endMonth >= :now")
    List<SaleItem> findByStartMonthBeforeAndEndMonthAfter(@Param("now") Instant now);

    @Query("SELECT s FROM SaleItem s WHERE s.product.productId = :productId AND s.startMonth <= :now AND s.endMonth >= :now")
    Optional<SaleItem> findByProduct_ProductIdAndStartMonthBeforeAndEndMonthAfter(@Param("productId") Integer productId, @Param("now") Instant now);
}

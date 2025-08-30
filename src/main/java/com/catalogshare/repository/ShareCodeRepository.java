package com.catalogshare.repository;

import com.catalogshare.entity.Catalog;
import com.catalogshare.entity.Seller;
import com.catalogshare.entity.ShareCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShareCodeRepository extends JpaRepository<ShareCode, Long> {
    
    Optional<ShareCode> findByCode(String code);
    
    @Query("SELECT sc FROM ShareCode sc WHERE sc.code = :code AND sc.isActive = true")
    Optional<ShareCode> findActiveByCode(@Param("code") String code);
    
    List<ShareCode> findBySellerOrderByCreatedAtDesc(Seller seller);
    
    Page<ShareCode> findBySellerOrderByCreatedAtDesc(Seller seller, Pageable pageable);
    
    List<ShareCode> findByCatalogOrderByCreatedAtDesc(Catalog catalog);
    
    @Query("SELECT sc FROM ShareCode sc WHERE sc.seller = :seller AND sc.isActive = true")
    List<ShareCode> findActiveShareCodesBySeller(@Param("seller") Seller seller);
    
    @Query("SELECT sc FROM ShareCode sc WHERE sc.expiresAt < :now")
    List<ShareCode> findExpiredShareCodes(@Param("now") LocalDateTime now);
    
    @Modifying
    @Query("UPDATE ShareCode sc SET sc.viewCount = sc.viewCount + 1 WHERE sc.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE ShareCode sc SET sc.isActive = false WHERE sc.expiresAt < :now")
    void deactivateExpiredShareCodes(@Param("now") LocalDateTime now);
    
    boolean existsByCode(String code);
    
    @Query("SELECT COUNT(sc) FROM ShareCode sc WHERE sc.seller = :seller AND sc.isActive = true")
    long countActiveShareCodesBySeller(@Param("seller") Seller seller);
}
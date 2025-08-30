package com.catalogshare.repository;

import com.catalogshare.entity.AccessLog;
import com.catalogshare.entity.Catalog;
import com.catalogshare.entity.ShareCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    
    List<AccessLog> findByCatalogOrderByAccessedAtDesc(Catalog catalog);
    
    Page<AccessLog> findByCatalogOrderByAccessedAtDesc(Catalog catalog, Pageable pageable);
    
    List<AccessLog> findByShareCodeOrderByAccessedAtDesc(ShareCode shareCode);
    
    Page<AccessLog> findByShareCodeOrderByAccessedAtDesc(ShareCode shareCode, Pageable pageable);
    
    @Query("SELECT al FROM AccessLog al WHERE al.catalog = :catalog AND al.accessedAt BETWEEN :startDate AND :endDate")
    List<AccessLog> findByCatalogAndDateRange(@Param("catalog") Catalog catalog, 
                                              @Param("startDate") LocalDateTime startDate, 
                                              @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT al FROM AccessLog al WHERE al.shareCode = :shareCode AND al.accessedAt BETWEEN :startDate AND :endDate")
    List<AccessLog> findByShareCodeAndDateRange(@Param("shareCode") ShareCode shareCode, 
                                                @Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(al) FROM AccessLog al WHERE al.catalog = :catalog")
    long countByCatalog(@Param("catalog") Catalog catalog);
    
    @Query("SELECT COUNT(al) FROM AccessLog al WHERE al.shareCode = :shareCode")
    long countByShareCode(@Param("shareCode") ShareCode shareCode);
    
    @Query("SELECT COUNT(DISTINCT al.deviceId) FROM AccessLog al WHERE al.catalog = :catalog AND al.deviceId IS NOT NULL")
    long countUniqueDevicesByCatalog(@Param("catalog") Catalog catalog);
    
    @Query("SELECT COUNT(DISTINCT al.buyerPhone) FROM AccessLog al WHERE al.catalog = :catalog AND al.buyerPhone IS NOT NULL")
    long countUniqueBuyersByCatalog(@Param("catalog") Catalog catalog);
}
package com.catalogshare.repository;

import com.catalogshare.entity.BuyerSession;
import com.catalogshare.entity.ShareCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BuyerSessionRepository extends JpaRepository<BuyerSession, Long> {
    
    Optional<BuyerSession> findBySessionToken(String sessionToken);
    
    @Query("SELECT bs FROM BuyerSession bs WHERE bs.sessionToken = :sessionToken AND bs.isActive = true AND bs.expiresAt > :now")
    Optional<BuyerSession> findValidSession(@Param("sessionToken") String sessionToken, @Param("now") LocalDateTime now);
    
    List<BuyerSession> findByShareCodeOrderByCreatedAtDesc(ShareCode shareCode);
    
    @Query("SELECT bs FROM BuyerSession bs WHERE bs.expiresAt < :now")
    List<BuyerSession> findExpiredSessions(@Param("now") LocalDateTime now);
    
    @Modifying
    @Query("UPDATE BuyerSession bs SET bs.lastAccessedAt = :now WHERE bs.id = :id")
    void updateLastAccessedAt(@Param("id") Long id, @Param("now") LocalDateTime now);
    
    @Modifying
    @Query("UPDATE BuyerSession bs SET bs.isActive = false WHERE bs.expiresAt < :now")
    void deactivateExpiredSessions(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(bs) FROM BuyerSession bs WHERE bs.shareCode = :shareCode AND bs.isActive = true")
    long countActiveSessionsByShareCode(@Param("shareCode") ShareCode shareCode);
}
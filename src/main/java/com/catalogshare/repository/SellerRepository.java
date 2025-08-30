package com.catalogshare.repository;

import com.catalogshare.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
    
    Optional<Seller> findByEmail(String email);
    
    Optional<Seller> findByGoogleUserId(String googleUserId);
    
    @Query("SELECT s FROM Seller s WHERE s.email = :email AND s.isActive = true")
    Optional<Seller> findActiveSellerByEmail(@Param("email") String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByGoogleUserId(String googleUserId);
}
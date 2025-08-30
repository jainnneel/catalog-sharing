package com.catalogshare.repository;

import com.catalogshare.entity.Catalog;
import com.catalogshare.entity.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CatalogRepository extends JpaRepository<Catalog, Long> {
    
    List<Catalog> findBySellerOrderByUploadDateDesc(Seller seller);
    
    Page<Catalog> findBySellerOrderByUploadDateDesc(Seller seller, Pageable pageable);
    
    Optional<Catalog> findByIdAndSeller(Long id, Seller seller);
    
    @Query("SELECT c FROM Catalog c WHERE c.seller = :seller AND c.hasReadAccess = true")
    List<Catalog> findAccessibleCatalogsBySeller(@Param("seller") Seller seller);
    
    @Query("SELECT COUNT(c) FROM Catalog c WHERE c.seller = :seller")
    long countByseller(@Param("seller") Seller seller);
    
    boolean existsByDriveFileIdAndSeller(String driveFileId, Seller seller);
}
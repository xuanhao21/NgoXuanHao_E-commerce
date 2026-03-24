package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.ProductSimilarity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSimilarityRepository extends JpaRepository<ProductSimilarity, Long> {
    
    @Query("SELECT ps FROM ProductSimilarity ps WHERE ps.product.id = :productId ORDER BY ps.similarityScore DESC")
    List<ProductSimilarity> findSimilarProducts(@Param("productId") Long productId);
    
    @Query("SELECT ps FROM ProductSimilarity ps WHERE ps.product.id = :productId AND ps.similarityScore >= :minScore ORDER BY ps.similarityScore DESC")
    List<ProductSimilarity> findSimilarProductsWithMinScore(@Param("productId") Long productId, @Param("minScore") Double minScore);
    
    void deleteByProductId(Long productId);
    
    @Query("SELECT COUNT(ps) FROM ProductSimilarity ps WHERE ps.product.id = :productId")
    Long countSimilaritiesByProduct(@Param("productId") Long productId);
}

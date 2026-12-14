package com.spring.finalproject.repositiory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.spring.finalproject.entity.Product_feature;

import jakarta.transaction.Transactional;

@Repository
public interface ProductFeatureRepository extends JpaRepository<Product_feature, Integer> {
	@Transactional
    @Modifying
    @Query(value = "DELETE FROM product_feature_mapping WHERE feature_id = :featureId", nativeQuery = true)
    void removeFeatureFromProducts(@Param("featureId") Integer featureId);

    @Transactional
    @Modifying
    @Query("DELETE FROM Product_feature f WHERE f.fid = :featureId")
    void deleteFeatureById(@Param("featureId") Integer featureId);
}

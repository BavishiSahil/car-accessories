package com.spring.finalproject.repositiory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product_category;

public interface ProductCategoryRepositiory extends JpaRepository<Product_category, Integer> {
	public List<Product_category> findByIsActive(Boolean isActive);

	Optional<Product_category> findBypCatIdAndIsActive(int pCatId, boolean isActive);

}

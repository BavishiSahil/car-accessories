package com.spring.finalproject.repositiory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product_category;

public interface CategoryRepository extends JpaRepository<Product_category, Integer> {
	public Product_category findByPCatId(int pCatId);

    Optional<Product_category> findByPCatDescIgnoreCase(String pCatDesc);

	public List<Product_category> findByIsActive(Boolean isActive);

}

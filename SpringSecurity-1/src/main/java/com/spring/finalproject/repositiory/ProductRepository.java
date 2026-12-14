package com.spring.finalproject.repositiory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;

public interface ProductRepository extends JpaRepository<Product, Integer> {

	public List<Product> findByPNameContainingIgnoreCase(String name);

	List<Product> findByPCategory(Product_category pCategory);

	List<Product> findByIsActive(Boolean isActive);

	List<Product> findBypCategoryAndIsActive(Product_category category, Boolean isActive);

	List<Product> findPByListedDateBetween(LocalDateTime startDate, LocalDateTime endDate);

	Optional<Product> findByPId(int id);
}

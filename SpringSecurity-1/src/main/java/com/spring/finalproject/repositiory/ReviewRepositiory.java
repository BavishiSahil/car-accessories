package com.spring.finalproject.repositiory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Rating_Feedback;


public interface ReviewRepositiory extends JpaRepository<Rating_Feedback, Integer> {
		List<Rating_Feedback> findByProduct(Product product);
}

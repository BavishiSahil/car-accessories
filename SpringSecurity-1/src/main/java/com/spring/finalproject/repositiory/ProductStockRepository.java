package com.spring.finalproject.repositiory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_stock;



public interface ProductStockRepository extends JpaRepository<Product_stock, Integer> {
	 	public Product_stock findByPsId(int psId);
	 	public List<Product_stock> findByProduct(Product product);
}

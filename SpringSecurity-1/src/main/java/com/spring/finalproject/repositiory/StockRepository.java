package com.spring.finalproject.repositiory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Product_stock;

public interface StockRepository extends JpaRepository<Product_stock, Integer> {

}

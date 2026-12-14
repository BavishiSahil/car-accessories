package com.spring.finalproject.repositiory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Cart;
import com.spring.finalproject.entity.User;

public interface CartRepository extends JpaRepository<Cart, Integer> {
	List<Cart> findByUser(User user);
	public Cart findById(int id);
	public void deleteByUser(User user);
}

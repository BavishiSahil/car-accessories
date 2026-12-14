package com.spring.finalproject.repositiory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.entity.Wishlist;

public interface WishlistRepositiory extends JpaRepository<Wishlist, Integer>{
	List<Wishlist> findByUser(User user);
	public Wishlist findById(int id);
	public void findByProduct(Product product);
	public void deleteByProduct(Product product);
	
	@Query("SELECT w FROM Wishlist w WHERE w.user = :user AND w.product = :product")
	Optional<Wishlist> findByUserAndProduct(@Param("user") User user, @Param("product") Product product);

}

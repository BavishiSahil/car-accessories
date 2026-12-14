package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int cId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private int cQty;

    private LocalDateTime cartDateTime;

	public Cart() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Cart(int cId, User user, Product product, int cQty, LocalDateTime cartDateTime) {
		super();
		this.cId = cId;
		this.user = user;
		this.product = product;
		this.cQty = cQty;
		this.cartDateTime = cartDateTime;
	}

	public int getcId() {
		return cId;
	}

	public void setcId(int cId) {
		this.cId = cId;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public int getcQty() {
		return cQty;
	}

	public void setcQty(int cQty) {
		this.cQty = cQty;
	}

	public LocalDateTime getCartDateTime() {
		return cartDateTime;
	}

	public void setCartDateTime(LocalDateTime cartDateTime) {
		this.cartDateTime = cartDateTime;
	}
    
    

	

    
}
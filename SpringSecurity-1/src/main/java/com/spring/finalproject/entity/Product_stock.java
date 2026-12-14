package com.spring.finalproject.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Product_stock {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int psId;

	private int psQty;

	private float psPrice;
	
	@ManyToOne
	@JoinColumn(name = "product_id") // Foreign key to Product
	private Product product; // Each stock refers to one product

	public Product_stock() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Product_stock(int psId, int psQty, float psPrice, Product product) {
		super();
		this.psId = psId;
		this.psQty = psQty;
		this.psPrice = psPrice;
		this.product = product;
	}

	public int getPsId() {
		return psId;
	}

	public void setPsId(int psId) {
		this.psId = psId;
	}

	public int getPsQty() {
		return psQty;
	}

	public void setPsQty(int psQty) {
		this.psQty = psQty;
	}

	public float getPsPrice() {
		return psPrice;
	}

	public void setPsPrice(float psPrice) {
		this.psPrice = psPrice;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

}

package com.spring.finalproject.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Product_category {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int pCatId;

	@Column(unique = true)
	private String pCatDesc;

	private Boolean isActive;

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "pCategory")
	private List<Product> product;

	public Product_category() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Product_category(int pCatId, String pCatDesc, boolean isActive, List<Product> product) {
		super();
		this.pCatId = pCatId;
		this.pCatDesc = pCatDesc;
		this.isActive = isActive;
		this.product = product;
	}

	public int getpCatId() {
		return pCatId;
	}

	public void setpCatId(int pCatId) {
		this.pCatId = pCatId;
	}

	public String getpCatDesc() {
		return pCatDesc;
	}

	public void setpCatDesc(String pCatDesc) {
		this.pCatDesc = pCatDesc;
	}

	public List<Product> getProduct() {
		return product;
	}

	public void setProduct(List<Product> product) {
		this.product = product;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

}

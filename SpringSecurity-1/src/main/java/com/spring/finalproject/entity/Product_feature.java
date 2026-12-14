package com.spring.finalproject.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

@Entity
public class Product_feature {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int fid;
	
	private String fName;
	
	private String fDescription;
	
	private Boolean is_active;
	
	@ManyToMany(mappedBy = "pFeature")
	private List<Product> product  = new ArrayList<>();;

	public Product_feature(int fid, String fName, String fDescription, Boolean is_active,
			List<com.spring.finalproject.entity.Product> product) {
		super();
		this.fid = fid;
		this.fName = fName;
		this.fDescription = fDescription;
		this.is_active = is_active;
		this.product = product;
	}

	public Product_feature() {
		super();
		// TODO Auto-generated constructor stub
	}

	public int getFid() {
		return fid;
	}

	public void setFid(int fid) {
		this.fid = fid;
	}

	public String getfName() {
		return fName;
	}

	public void setfName(String fName) {
		this.fName = fName;
	}

	public Boolean getIs_active() {
		return is_active;
	}

	public void setIs_active(Boolean is_active) {
		this.is_active = is_active;
	}

	public List<Product> getProduct() {
		return product;
	}

	public void setProduct(List<Product> product) {
		this.product = product;
	}

	public String getfDescription() {
		return fDescription;
	}

	public void setfDescription(String fDescription) {
		this.fDescription = fDescription;
	}

	 
	
	
}

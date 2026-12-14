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
public class Image {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int iId;
	
	private String iName;
	
	private String iPath;
	
	private String iDescription;
	
	@ManyToMany(cascade = CascadeType.ALL,mappedBy = "pImage")
	private List<Product> product  = new ArrayList<>();;

	public Image() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Image(int iId, String iName, String iPath, String iDescription,
			List<com.spring.finalproject.entity.Product> product) {
		super();
		this.iId = iId;
		this.iName = iName;
		this.iPath = iPath;
		this.iDescription = iDescription;
		this.product = product;
	}

	public int getiId() {
		return iId;
	}

	public void setiId(int iId) {
		this.iId = iId;
	}

	public String getiName() {
		return iName;
	}

	public void setiName(String iName) {
		this.iName = iName;
	}

	public String getiPath() {
		return iPath;
	}

	public void setiPath(String iPath) {
		this.iPath = iPath;
	}

	public String getiDescription() {
		return iDescription;
	}

	public void setiDescription(String iDescription) {
		this.iDescription = iDescription;
	}

	public List<com.spring.finalproject.entity.Product> getProduct() {
		return product;
	}

	public void setProduct(List<com.spring.finalproject.entity.Product> product) {
		this.product = product;
	}
	
	
}

package com.spring.finalproject.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int pId;

	private String pName;

	private String pDescription;

	private Boolean isActive;

	private LocalDateTime listedDate; // ✅ Ensure this field exists

	@ManyToOne(cascade = CascadeType.PERSIST)
	private Product_category pCategory;

	@ManyToMany(cascade = CascadeType.ALL)
	@JoinTable(name = "product_feature_mapping", // Join table to map products and features
			joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "feature_id"))
	private List<Product_feature> pFeature = new ArrayList<>();

	@ManyToMany(cascade = CascadeType.ALL)
	@JoinTable(name = "product_image_mapping", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
	private List<Image> pImage = new ArrayList<>(); // Initialize with an empty list

	// One product can have multiple stocks
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	private List<Product_stock> pStock = new ArrayList<>();

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<Wishlist> wishlists;

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<Cart> carts;

	private int totalQty;

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<OrderDetail> orderDetails;

	public Product() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Product(int pId, String pName, String pDescription, Boolean isActive, LocalDateTime listedDate,
			Product_category pCategory, List<Product_feature> pFeature, List<Image> pImage, List<Product_stock> pStock,
			List<Wishlist> wishlists, List<Cart> carts, int totalQty, List<OrderDetail> orderDetails) {
		super();
		this.pId = pId;
		this.pName = pName;
		this.pDescription = pDescription;
		this.isActive = isActive;
		this.listedDate = listedDate;
		this.pCategory = pCategory;
		this.pFeature = pFeature;
		this.pImage = pImage;
		this.pStock = pStock;
		this.wishlists = wishlists;
		this.carts = carts;
		this.totalQty = totalQty;
		this.orderDetails = orderDetails;
	}

	public int getpId() {
		return pId;
	}

	public void setpId(int pId) {
		this.pId = pId;
	}

	public String getpName() {
		return pName;
	}

	public void setpName(String pName) {
		this.pName = pName;
	}

	public String getpDescription() {
		return pDescription;
	}

	public void setpDescription(String pDescription) {
		this.pDescription = pDescription;
	}

	public Product_category getpCategory() {
		return pCategory;
	}

	public void setpCategory(Product_category pCategory) {
		this.pCategory = pCategory;
	}

	public List<Product_feature> getpFeature() {
		return pFeature;
	}

	public void setpFeature(List<Product_feature> pFeature) {
		this.pFeature = pFeature;
	}

	public void addFeature(Product_feature feature) {
		this.pFeature.add(feature);
	}

	public List<Image> getpImage() {
		return pImage;
	}

	public void setpImage(List<Image> pImage) {
		this.pImage = pImage;
	}

	public List<Product_stock> getpStock() {
		return pStock;
	}

	public void setpStock(List<Product_stock> pStock) {
		this.pStock = pStock;
	}

	public int getTotalQty() {
		return totalQty;
	}

	public void setTotalQty(int totalQty) {
		this.totalQty = totalQty;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public List<Wishlist> getWishlists() {
		return wishlists;
	}

	public void setWishlists(List<Wishlist> wishlists) {
		this.wishlists = wishlists;
	}

	public List<Cart> getCarts() {
		return carts;
	}

	public void setCarts(List<Cart> carts) {
		this.carts = carts;
	}

	public List<OrderDetail> getOrderDetails() {
		return orderDetails;
	}

	public void setOrderDetails(List<OrderDetail> orderDetails) {
		this.orderDetails = orderDetails;
	}

	public LocalDateTime getListedDate() {
		return listedDate;
	}

	public void setListedDate(LocalDateTime listedDate) {
		this.listedDate = listedDate;
	}

}

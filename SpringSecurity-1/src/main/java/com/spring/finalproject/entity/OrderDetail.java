package com.spring.finalproject.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class OrderDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int orderDetailId;

	@ManyToOne
	@JoinColumn(name = "order_id", referencedColumnName = "orderId", nullable = false)
	private Order order; // Reference to the order

	@OneToOne(mappedBy = "orderDetail", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private Cancel_Order cancelOrder; // Reference to CancelOrder

	@ManyToOne
	private Product product; // Reference to the product

	private String deliveryStatus;

	private int quantity;
	
	

	private float price; // Price per unit at the time of order

	public OrderDetail() {
		super();
		// TODO Auto-generated constructor stub
	}

	public OrderDetail(int orderDetailId, Order order, Cancel_Order cancelOrder, Product product, String deliveryStatus,
			int quantity, float price) {
		super();
		this.orderDetailId = orderDetailId;
		this.order = order;
		this.cancelOrder = cancelOrder;
		this.product = product;
		this.deliveryStatus = deliveryStatus;
		this.quantity = quantity;
		this.price = price;
	}

	public int getOrderDetailId() {
		return orderDetailId;
	}

	public void setOrderDetailId(int orderDetailId) {
		this.orderDetailId = orderDetailId;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public Cancel_Order getCancelOrder() {
		return cancelOrder;
	}

	public void setCancelOrder(Cancel_Order cancelOrder) {
		this.cancelOrder = cancelOrder;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public String getDeliveryStatus() {
		return deliveryStatus;
	}

	public void setDeliveryStatus(String deliveryStatus) {
		this.deliveryStatus = deliveryStatus;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

}

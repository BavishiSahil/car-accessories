package com.spring.finalproject.entity;

import java.math.BigDecimal;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int orderId;

	private LocalDateTime dateTime;

	private String deliveryStatus;

	@ManyToOne
	@JoinColumn(name = "user_id", referencedColumnName = "uId")
	private User user; // New relationship to the User entity

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal subTotalPrice;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal taxAmount; // New tax field (5% of subtotal)

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal shippingCharge;

	@Column(precision = 10, scale = 2) // Nullable by default if no 'nullable = false'
	private BigDecimal discountAmount;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal totalPriceWithTaxAndShipping;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private List<OrderDetail> orderDetails = new ArrayList<>();

	@OneToOne
	@JoinColumn(name = "payment_id", referencedColumnName = "paymentId")
	private ManagePayment managePayment;

	public Order() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Order(int orderId, LocalDateTime dateTime, String deliveryStatus, User user, BigDecimal subTotalPrice,
			BigDecimal taxAmount, BigDecimal shippingCharge, BigDecimal discountAmount,
			BigDecimal totalPriceWithTaxAndShipping, List<OrderDetail> orderDetails, ManagePayment managePayment) {
		super();
		this.orderId = orderId;
		this.dateTime = dateTime;
		this.deliveryStatus = deliveryStatus;
		this.user = user;
		this.subTotalPrice = subTotalPrice;
		this.taxAmount = taxAmount;
		this.shippingCharge = shippingCharge;
		this.discountAmount = discountAmount;
		this.totalPriceWithTaxAndShipping = totalPriceWithTaxAndShipping;
		this.orderDetails = orderDetails;
		this.managePayment = managePayment;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public void setDateTime(LocalDateTime dateTime) {
		this.dateTime = dateTime;
	}

	public String getDeliveryStatus() {
		return deliveryStatus;
	}

	public void setDeliveryStatus(String deliveryStatus) {
		this.deliveryStatus = deliveryStatus;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public BigDecimal getSubTotalPrice() {
		return subTotalPrice;
	}

	public void setSubTotalPrice(BigDecimal subTotalPrice) {
		this.subTotalPrice = subTotalPrice;
	}

	public BigDecimal getTaxAmount() {
		return taxAmount;
	}

	public void setTaxAmount(BigDecimal taxAmount) {
		this.taxAmount = taxAmount;
	}

	public BigDecimal getShippingCharge() {
		return shippingCharge;
	}

	public void setShippingCharge(BigDecimal shippingCharge) {
		this.shippingCharge = shippingCharge;
	}

	public BigDecimal getTotalPriceWithTaxAndShipping() {
		return totalPriceWithTaxAndShipping;
	}

	public void setTotalPriceWithTaxAndShipping(BigDecimal totalPriceWithTaxAndShipping) {
		this.totalPriceWithTaxAndShipping = totalPriceWithTaxAndShipping;
	}

	public List<OrderDetail> getOrderDetails() {
		return orderDetails;
	}

	public void setOrderDetails(List<OrderDetail> orderDetails) {
		this.orderDetails = orderDetails;
	}

	public ManagePayment getManagePayment() {
		return managePayment;
	}

	public void setManagePayment(ManagePayment managePayment) {
		this.managePayment = managePayment;
	}

	public BigDecimal getDiscountAmount() {
		return discountAmount;
	}

	public void setDiscountAmount(BigDecimal discountAmount) {
		this.discountAmount = discountAmount;
	}

}

package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class ManagePayment {
	@Id
	private String paymentId;

	@Column(nullable = false)
	private LocalDateTime paymentDateTime;

	@Column(nullable = false, length = 15)
	private String paymentMethod;

	@Column(nullable = false)
	private String status;

	@Column(nullable = false)
	private double totalAmount;

	@OneToOne(mappedBy = "managePayment")
	private Order order;

	public ManagePayment() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ManagePayment(String paymentId, LocalDateTime paymentDateTime, String paymentMethod, String status,
			double totalAmount, Order order) {
		super();
		this.paymentId = paymentId;
		this.paymentDateTime = paymentDateTime;
		this.paymentMethod = paymentMethod;
		this.status = status;
		this.totalAmount = totalAmount;
		this.order = order;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public LocalDateTime getPaymentDateTime() {
		return paymentDateTime;
	}

	public void setPaymentDateTime(LocalDateTime paymentDateTime) {
		this.paymentDateTime = paymentDateTime;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

}

package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class Return_Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int returnOrderId;

	@OneToOne
	@JoinColumn(name = "order_detail_id")
	private OrderDetail orderDetail;

	private String returnReason;

	@Column(columnDefinition = "TEXT") // Allows storing long comments
	private String returnComment; // New field for user comments

	private LocalDateTime returnDate;

	public Return_Order() {
		super();
		// TODO Auto-generated constructor stub
	}

	

	public Return_Order(int returnOrderId, OrderDetail orderDetail, String returnReason, String returnComment,
			LocalDateTime returnDate) {
		super();
		this.returnOrderId = returnOrderId;
		this.orderDetail = orderDetail;
		this.returnReason = returnReason;
		this.returnComment = returnComment;
		this.returnDate = returnDate;
	}



	public int getReturnOrderId() {
		return returnOrderId;
	}

	public void setReturnOrderId(int returnOrderId) {
		this.returnOrderId = returnOrderId;
	}

	public OrderDetail getOrderDetail() {
		return orderDetail;
	}

	public void setOrderDetail(OrderDetail orderDetail) {
		this.orderDetail = orderDetail;
	}

	public String getReturnReason() {
		return returnReason;
	}

	public void setReturnReason(String returnReason) {
		this.returnReason = returnReason;
	}

	public LocalDateTime getReturnDate() {
		return returnDate;
	}

	public void setReturnDate(LocalDateTime returnDate) {
		this.returnDate = returnDate;
	}



	public String getReturnComment() {
		return returnComment;
	}



	public void setReturnComment(String returnComment) {
		this.returnComment = returnComment;
	}
	
	

}

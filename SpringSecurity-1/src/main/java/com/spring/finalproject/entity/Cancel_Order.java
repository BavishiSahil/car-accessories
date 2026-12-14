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
public class Cancel_Order {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int orderCancelId; // Unique ID for cancellation

	@OneToOne
	@JoinColumn(name = "order_detail_id", referencedColumnName = "orderDetailId", nullable = false)
	private OrderDetail orderDetail; // Link to the original order detail

//	@Column(nullable = false) // Ensures cancelDateTime is always set
	private LocalDateTime cancelDateTime; // Timestamp of cancellation

	private String cancelReason; // User's reason for canceling

	private String cancelComment; // Additional comment

	public Cancel_Order() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Cancel_Order(int orderCancelId, OrderDetail orderDetail, LocalDateTime cancelDateTime, String cancelReason,
			String cancelComment) {
		super();
		this.orderCancelId = orderCancelId;
		this.orderDetail = orderDetail;
		this.cancelDateTime = cancelDateTime;
		this.cancelReason = cancelReason;
		this.cancelComment = cancelComment;
	}

	public int getOrderCancelId() {
		return orderCancelId;
	}

	public void setOrderCancelId(int orderCancelId) {
		this.orderCancelId = orderCancelId;
	}

	public OrderDetail getOrderDetail() {
		return orderDetail;
	}

	public void setOrderDetail(OrderDetail orderDetail) {
		this.orderDetail = orderDetail;
	}

	public LocalDateTime getCancelDateTime() {
		return cancelDateTime;
	}

	public void setCancelDateTime(LocalDateTime cancelDateTime) {
		this.cancelDateTime = cancelDateTime;
	}

	public String getCancelReason() {
		return cancelReason;
	}

	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}

	public String getCancelComment() {
		return cancelComment;
	}

	public void setCancelComment(String cancelComment) {
		this.cancelComment = cancelComment;
	}

}

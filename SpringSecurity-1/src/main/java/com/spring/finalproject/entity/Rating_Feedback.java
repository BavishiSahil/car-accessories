package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Rating_Feedback {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int rfId;

	@ManyToOne(fetch = FetchType.EAGER)
	private Product product;

	@ManyToOne(fetch = FetchType.EAGER)
	private User user;

	private LocalDateTime dateTime;

	private int rate;
	
	private String feedbackContent;

	public Rating_Feedback() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Rating_Feedback(int rfId, Product product, User user, LocalDateTime dateTime, int rate,
			String feedbackContent) {
		super();
		this.rfId = rfId;
		this.product = product;
		this.user = user;
		this.dateTime = dateTime;
		this.rate = rate;
		this.feedbackContent = feedbackContent;
	}

	public int getRfId() {
		return rfId;
	}

	public void setRfId(int rfId) {
		this.rfId = rfId;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public void setDateTime(LocalDateTime dateTime) {
		this.dateTime = dateTime;
	}

	public int getRate() {
		return rate;
	}

	public void setRate(int rate) {
		this.rate = rate;
	}

	public String getFeedbackContent() {
		return feedbackContent;
	}

	public void setFeedbackContent(String feedbackContent) {
		this.feedbackContent = feedbackContent;
	}

	

}

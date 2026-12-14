package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Coupons {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int cId;

	private String cName;

	private LocalDateTime cStartDateTime;

	private LocalDateTime cEndDateTime;

	private int cDiscountRate;

	private int cMaxDiscount;

	private Double cMinAmount; // Minimum order amount to apply the coupon

	private String cDescription;

	public Coupons() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getcName() {
		return cName;
	}

	public void setcName(String cName) {
		this.cName = cName;
	}

	public Coupons(int cId, String cName, LocalDateTime cStartDateTime, LocalDateTime cEndDateTime, int cDiscountRate,
			int cMaxDiscount, Double cMinAmount, String cDescription) {
		super();
		this.cId = cId;
		this.cName = cName;
		this.cStartDateTime = cStartDateTime;
		this.cEndDateTime = cEndDateTime;
		this.cDiscountRate = cDiscountRate;
		this.cMaxDiscount = cMaxDiscount;
		this.cMinAmount = cMinAmount;
		this.cDescription = cDescription;
	}

	public int getcId() {
		return cId;
	}

	public void setcId(int cId) {
		this.cId = cId;
	}

	public LocalDateTime getcStartDateTime() {
		return cStartDateTime;
	}

	public void setcStartDateTime(LocalDateTime cStartDateTime) {
		this.cStartDateTime = cStartDateTime;
	}

	public LocalDateTime getcEndDateTime() {
		return cEndDateTime;
	}

	public void setcEndDateTime(LocalDateTime cEndDateTime) {
		this.cEndDateTime = cEndDateTime;
	}

	public int getcDiscountRate() {
		return cDiscountRate;
	}

	public void setcDiscountRate(int cDiscountRate) {
		this.cDiscountRate = cDiscountRate;
	}

	public Integer getcMaxDiscount() {
		return cMaxDiscount;
	}

	public void setcMaxDiscount(Integer cMaxDiscount) {
		this.cMaxDiscount = cMaxDiscount;
	}

	public String getcDescription() {
		return cDescription;
	}

	public void setcDescription(String cDescription) {
		this.cDescription = cDescription;
	}

	public Double getcMinAmount() {
		return cMinAmount;
	}

	public void setcMinAmount(Double cMinAmount) {
		this.cMinAmount = cMinAmount;
	}

	public void setcMaxDiscount(int cMaxDiscount) {
		this.cMaxDiscount = cMaxDiscount;
	}

}

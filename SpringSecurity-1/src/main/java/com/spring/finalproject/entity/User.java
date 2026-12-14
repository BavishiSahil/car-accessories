package com.spring.finalproject.entity;

import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int uId;

	private String uName;

	@Column(unique = true)
	private String uPassword;

	private String uAddress;

	private String uShippingAddress;

	@Column(unique = true)
	private String uContactNumber;

	@Column(unique = true)
	private String uEmail;

	private String uGender;

	private LocalDateTime uRegistrationDate;

	@ManyToOne
	private Role role;

	public User() {
		super();
		// TODO Auto-generated constructor stub
	}

	public User(int uId, String uName, String uPassword, String uAddress, String uShippingAddress,
			String uContactNumber, String uEmail, String uGender, LocalDateTime uRegistrationDate, Role role) {
		super();
		this.uId = uId;
		this.uName = uName;
		this.uPassword = uPassword;
		this.uAddress = uAddress;
		this.uShippingAddress = uShippingAddress;
		this.uContactNumber = uContactNumber;
		this.uEmail = uEmail;
		this.uGender = uGender;
		this.uRegistrationDate = uRegistrationDate;
		this.role = role;
	}

	public int getuId() {
		return uId;
	}

	public void setuId(int uId) {
		this.uId = uId;
	}

	public String getuName() {
		return uName;
	}

	public void setuName(String uName) {
		this.uName = uName;
	}

	public String getuPassword() {
		return uPassword;
	}

	public void setuPassword(String uPassword) {
		this.uPassword = uPassword;
	}

	public String getuAddress() {
		return uAddress;
	}

	public void setuAddress(String uAddress) {
		this.uAddress = uAddress;
	}

	public String getuContactNumber() {
		return uContactNumber;
	}

	public void setuContactNumber(String uContactNumber) {
		this.uContactNumber = uContactNumber;
	}

	public String getuEmail() {
		return uEmail;
	}

	public void setuEmail(String uEmail) {
		this.uEmail = uEmail;
	}

	public String getuGender() {
		return uGender;
	}

	public void setuGender(String uGender) {
		this.uGender = uGender;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public LocalDateTime getuRegistrationDate() {
		return uRegistrationDate;
	}

	public void setuRegistrationDate(LocalDateTime uRegistrationDate) {
		this.uRegistrationDate = uRegistrationDate;
	}

	public String getuShippingAddress() {
		return uShippingAddress;
	}

	public void setuShippingAddress(String uShippingAddress) {
		this.uShippingAddress = uShippingAddress;
	}

}

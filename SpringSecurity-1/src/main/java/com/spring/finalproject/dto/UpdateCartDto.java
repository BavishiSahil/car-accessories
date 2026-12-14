package com.spring.finalproject.dto;

public class UpdateCartDto {
	public int userId;
	public int cartId;
	public int quantity;
	public UpdateCartDto(int userId, int cartId, int quantity) {
		super();
		this.userId = userId;
		this.cartId = cartId;
		this.quantity = quantity;
	}
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public int getCartId() {
		return cartId;
	}
	public void setCartId(int cartId) {
		this.cartId = cartId;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	
}

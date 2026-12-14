package com.spring.finalproject.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Role {
	
	@Id
	private int rId;
	
	private String rName;
	
	@OneToMany(mappedBy = "role",cascade = CascadeType.ALL)
	private List<User> user;

	public Role() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Role(int rId, String rName, List<User> user) {
		super();
		this.rId = rId;
		this.rName = rName;
		this.user = user;
	}



	public int getrId() {
		return rId;
	}

	public void setrId(int rId) {
		this.rId = rId;
	}

	public String getrName() {
		return rName;
	}

	public void setrName(String rName) {
		this.rName = rName;
	}

	public List<User> getUser() {
		return user;
	}

	public void setUser(List<User> user) {
		this.user = user;
	}

	 
	
	
}

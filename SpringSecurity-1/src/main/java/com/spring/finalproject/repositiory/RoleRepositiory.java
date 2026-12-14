package com.spring.finalproject.repositiory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Role;


public interface RoleRepositiory extends JpaRepository<Role, Integer>{
	public Role findByRId(int rId);
}

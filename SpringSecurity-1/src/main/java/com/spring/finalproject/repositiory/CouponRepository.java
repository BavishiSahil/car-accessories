package com.spring.finalproject.repositiory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Coupons;

public interface CouponRepository extends JpaRepository<Coupons, Integer> {
	public Coupons findBycId(int cId);
	public Coupons findByCName(String cName);
}

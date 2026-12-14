package com.spring.finalproject.repositiory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.OrderDetail;


public interface OrderDetailRepositiory extends JpaRepository<OrderDetail, Integer>{
		List<OrderDetail> findByOrder(Order order);
		
		List<OrderDetail> findByDeliveryStatus(String deliveryStatus);
		
}

package com.spring.finalproject.repositiory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.spring.finalproject.entity.ManagePayment;
import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.OrderDetail;
import com.spring.finalproject.entity.User;

public interface OrderRepositiory extends JpaRepository<Order, Integer> {
	public Optional<Order> findByManagePayment(ManagePayment managePayment);

	public List<Order> findByOrderDetails(List<OrderDetail> orderDetails);
	
	List<Order> findByUser(User user);
	
    List<Order> findByDateTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

    
	
	@Query(value = "SELECT * FROM orders WHERE payment_id LIKE CONCAT('%', :managePaymentId, '%')", nativeQuery = true)
    List<Order> findByManagePaymentLike(@Param("managePaymentId") String managePaymentId);

}

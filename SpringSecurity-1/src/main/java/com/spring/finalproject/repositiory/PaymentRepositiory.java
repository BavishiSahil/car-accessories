package com.spring.finalproject.repositiory;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.ManagePayment;


public interface PaymentRepositiory extends JpaRepository<ManagePayment, String>{
		ManagePayment findByPaymentId(String paymentId);
		
	    List<ManagePayment> findByPaymentDateTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

		
}

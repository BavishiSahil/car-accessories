package com.spring.finalproject.services;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.cashfree.ApiException;
import com.cashfree.ApiResponse;
import com.cashfree.Cashfree;
import com.cashfree.model.CreateOrderRequest;
import com.cashfree.model.CustomerDetails;
import com.cashfree.model.OrderEntity;
import com.cashfree.model.OrderMeta;
import com.cashfree.model.PaymentEntity;
import com.spring.finalproject.entity.User;

@Service
public class PaymentService {
	public String checkout(double total,User user) {
		Cashfree.XClientId = "TEST1043676127e20f797b7ebcfe25c216763401";
		Cashfree.XClientSecret = "cfsk_ma_test_a9f190790c1f142dd736c908c89517ec_5c1d1fbb";
		Cashfree.XEnvironment = Cashfree.SANDBOX;

		Cashfree cashfree = new Cashfree();
		String xApiVersion = "2023-08-01";

		CreateOrderRequest request = new CreateOrderRequest();
		request.setOrderAmount(total);
		request.setOrderCurrency("INR");
		String orderId = UUID.randomUUID().toString();
		request.setOrderId(orderId);

		CustomerDetails customerDetails = new CustomerDetails();
		customerDetails.setCustomerId(String.valueOf(user.getuId()));
		customerDetails.setCustomerPhone(user.getuContactNumber());
		request.setCustomerDetails(customerDetails);

		OrderMeta orderMeta = new OrderMeta();
		orderMeta.setReturnUrl("http://localhost:6045/user/placeorder/"+user.getuId()+"/"+orderId);
		request.setOrderMeta(orderMeta);

		try {
		    ApiResponse<OrderEntity> response = cashfree.PGCreateOrder(xApiVersion, request, null, null, null);
		    return response.getData().getPaymentSessionId();
		} catch (ApiException e) {
		    throw new RuntimeException(e);
		}
	} 
	
	public PaymentEntity paymentId(String paymentOrderId) {
		Cashfree cashfree = new Cashfree();
		String xApiVersion = "2023-08-01";

		try {
		    ApiResponse<List<PaymentEntity>> response = cashfree.PGOrderFetchPayments(xApiVersion, paymentOrderId, null, null, null);
		    if (response.getData().size()>0) {
		    	return response.getData().getFirst();
			}
		    else {
		    	return null;
		    }
		} catch (ApiException e) {
		    throw new RuntimeException(e);
		}
	} 
}

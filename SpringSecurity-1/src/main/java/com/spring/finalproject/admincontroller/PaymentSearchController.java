package com.spring.finalproject.admincontroller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.ManagePayment;
import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.PaymentRepositiory;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;

@Controller
@RequestMapping("/admin")
public class PaymentSearchController {

	@Autowired
	private PaymentRepositiory paymentRepositiory;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@Autowired
	OrderRepositiory orderRepositiory;

	@GetMapping("/searchpayment")
	public ResponseEntity<List<Order>> searchPayment(@RequestParam String query) {
		
		
//		ManagePayment payment = paymentRepositiory.findByPaymentId(query);
	
		List<Order> byManagePayment = orderRepositiory.findByManagePaymentLike(query);
		return ResponseEntity.ok(byManagePayment);
		
	}
	
	
//	@GetMapping("/{id}")
//	public ResponseEntity<Product> getProductById(@PathVariable int id) {
//		return productRepository.findByPId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
//	}

	@GetMapping("/paymentsearch/{id}")
	public String getProductPage(@PathVariable int id, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		String paymentId = String.valueOf(id);

		ManagePayment payment = paymentRepositiory.findByPaymentId(paymentId);

		Optional<Order> order = orderRepositiory.findByManagePayment(payment);
		model.addAttribute("pageType", "admincss/managepayment");
		if (payment != null) {
			model.addAttribute("allOrders", order.get());
			return "adminpages/managepayment";
		}
		return "";
	}
}

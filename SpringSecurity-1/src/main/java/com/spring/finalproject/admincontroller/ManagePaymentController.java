package com.spring.finalproject.admincontroller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.ManagePayment;
import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.OrderDetailRepositiory;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.PaymentRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ProductStockRepository;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/admin")
public class ManagePaymentController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private OrderRepositiory orderRepositiory;

	@Autowired
	private OrderDetailRepositiory orderDetailRepositiory;

	@Autowired
	private ProductRepository productRepositiory;

	@Autowired
	private PaymentRepositiory paymentRepositiory;

	@Autowired
	private ProductStockRepository productStockRepositiory;

	@GetMapping("/managepayment")
	public String showManagePaymentPage(@RequestParam(required = false) String paymentId, Model model) {
		model.addAttribute("pageType", "admincss/managepayment");

		List<Order> allOrders  = orderRepositiory.findAll(); // Load all orders if no filter is applied

		model.addAttribute("allOrders", allOrders);

		return "adminpages/managepayment";
	}

	@GetMapping("/viewpayment/{paymentId}")
	public String viewPayment(@PathVariable("paymentId") String paymentId, Model model) {

		model.addAttribute("pageType", "admincss/showpaymentdetails");

		Optional<ManagePayment> paymentOpt = paymentRepositiory.findById(paymentId);
		if (paymentOpt.isPresent()) {
			ManagePayment payment = paymentOpt.get();

			User user = userRepositiory.findByUId(payment.getOrder().getUser().getuId());
			model.addAttribute("payment", payment);
			model.addAttribute("user", user);
			model.addAttribute("totalItems", payment.getOrder().getOrderDetails().size());
			return "adminpages/showpaymentdetails"; // Thymeleaf template path
		}
		throw new IllegalArgumentException("Payment not found");
	}

}

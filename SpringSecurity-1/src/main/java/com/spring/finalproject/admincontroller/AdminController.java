package com.spring.finalproject.admincontroller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;
import com.spring.finalproject.usercontroller.OrderController;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private OrderRepositiory orderRepositiory;

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private OrderController OrderController;

	@GetMapping("/")
	public String admin(Model model) {
		model.addAttribute("pageType", "adminhome");

		List<Order> allOrder = orderRepositiory.findAll();
		List<User> allUser = userRepositiory.findUsersByRole(0);

		BigDecimal totalRevenue = BigDecimal.ZERO;

		for (Order order : allOrder) {
			totalRevenue = totalRevenue.add(order.getSubTotalPrice());
		}

		System.out.println("Helooooo");
		OrderController.updateOrderStatusDelivered();
		OrderController.updateOrderStatusOutOfDelivery();

		model.addAttribute("totalRevenue", totalRevenue);

		model.addAttribute("totalOrders", allOrder.size());

		model.addAttribute("totalUsers", allUser.size());
		return "adminpages/admindashboard";
	}

	@GetMapping("/home")
	public String adminHome(Model model) {
		model.addAttribute("pageType", "adminhome");

		List<Order> allOrder = orderRepositiory.findAll();
		List<User> allUser = userRepositiory.findUsersByRole(0);

		BigDecimal totalRevenue = BigDecimal.ZERO;

		for (Order order : allOrder) {
			totalRevenue = totalRevenue.add(order.getSubTotalPrice());
		}

		model.addAttribute("totalRevenue", totalRevenue);

		model.addAttribute("totalOrders", allOrder.size());

		model.addAttribute("totalUsers", allUser.size());

		return "adminpages/admindashboard";
	}

	@GetMapping("/dashboard")
	public String adminDashboard(Model model) {
		model.addAttribute("pageType", "adminhome");

		List<Order> allOrder = orderRepositiory.findAll();
		List<User> allUser = userRepositiory.findUsersByRole(0);

		BigDecimal totalRevenue = BigDecimal.ZERO;

		for (Order order : allOrder) {
			totalRevenue = totalRevenue.add(order.getSubTotalPrice());
		}

		model.addAttribute("totalRevenue", totalRevenue);

		model.addAttribute("totalOrders", allOrder.size());

		model.addAttribute("totalUsers", allUser.size());

		return "adminpages/admindashboard";
	}

}

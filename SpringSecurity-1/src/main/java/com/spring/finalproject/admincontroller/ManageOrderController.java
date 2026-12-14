package com.spring.finalproject.admincontroller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.OrderDetail;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.CancelOrderRepositiory;
import com.spring.finalproject.repositiory.OrderDetailRepositiory;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/admin")
public class ManageOrderController {

	@Autowired
	private OrderRepositiory orderRepositiory;

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private OrderDetailRepositiory orderDetailRepositiory;

	@Autowired
	private CancelOrderRepositiory cancelOrderRepositiory;

	@GetMapping("/showorders")
	public String showAllOrders(Model model) {

		model.addAttribute("pageType", "adminshoworders");
		List<Order> orders = orderRepositiory.findAll();
		model.addAttribute("orders", orders);
		return "/adminpages/adminshoworders";
	}

	@GetMapping("/showorderdetails/{oid}")
	public String showorderdetails(@PathVariable("oid") String oId, Model model) {

		model.addAttribute("pageType", "showorderdetails");

		int orderId = Integer.parseInt(oId);

		Optional<Order> order = orderRepositiory.findById(orderId);

		int userId = order.get().getUser().getuId();

		User user = userRepositiory.findByUId(userId);

		Order order1 = order.get();

		List<OrderDetail> orderDetails = orderDetailRepositiory.findByOrder(order.get());

		model.addAttribute("order", order1);
		model.addAttribute("user", user);
		model.addAttribute("orderdetails", orderDetails);

		return "adminpages/showuserorderdetails";
	}

	@GetMapping("/acceptorder/{odid}")
	public String acceptUserorder(@PathVariable("odid") String odId, Model model) {

		model.addAttribute("pageType", "showorderdetails");

		int orderDetailId = Integer.parseInt(odId);

		Optional<OrderDetail> orderDetail = orderDetailRepositiory.findById(orderDetailId);

		List<OrderDetail> orderdetail1 = new ArrayList<>();
		orderdetail1.add(orderDetail.get());
		List<Order> Order = orderRepositiory.findByOrderDetails(orderdetail1);
		int orderId = 0;
		for (Order order : Order) {
			orderId = order.getOrderId();
		}

		orderDetail.get().setDeliveryStatus("Accepted");

		orderDetailRepositiory.save(orderDetail.get());

		return "redirect:/admin/showorderdetails/" + orderId;
	}

	@GetMapping("/cancelorder/{odid}")
	public String cancelUserOrder(@PathVariable("odid") String odId, Model model) {

		model.addAttribute("pageType", "showorderdetails");

		int orderDetailId = Integer.parseInt(odId);

		Optional<OrderDetail> orderDetail = orderDetailRepositiory.findById(orderDetailId);

		List<OrderDetail> orderdetail1 = new ArrayList<>();
		orderdetail1.add(orderDetail.get());

		List<Order> order = orderRepositiory.findByOrderDetails(orderdetail1);

		int orderId = 0;
		for (Order order1 : order) {
			orderId = order1.getOrderId();
		}

		orderDetail.get().setDeliveryStatus("Canceled");

//		Cancel_Order cancel_Order = new Cancel_Order();
//		cancel_Order.setCancelOrderDateTime(LocalDateTime.now());
//		cancel_Order.setOrderDetail(orderDetail.get());
//		cancel_Order.setReason("Damaged Product");
//
//		System.out.println(cancel_Order.toString());
//
//		cancelOrderRepositiory.save(cancel_Order);
		orderDetailRepositiory.save(orderDetail.get());

		return "redirect:/admin/showorderdetails/" + orderId;
	}

}

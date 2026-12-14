package com.spring.finalproject.admincontroller;

import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@RestController
@RequestMapping("/admin")
public class ChartController {

	private final OrderRepositiory orderRepository;
	private final UserRepositiory userRepository;

	public ChartController(OrderRepositiory orderRepository, UserRepositiory userRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	@GetMapping("/chartdata")
	@ResponseBody
	public Map<String, Object> getChartData() {
		Map<String, Object> data = new HashMap<>();

		// Fetch all orders and users from the database
		List<Order> orders = orderRepository.findAll();
		List<User> users = userRepository.findUsersByRole(0);

		// Define the months order
		List<String> monthOrder = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct",
				"Nov", "Dec");

		// Initialize empty month data with 0
		Map<String, Integer> salesMap = new HashMap<>();
		Map<String, Integer> orderCountMap = new HashMap<>();
		Map<String, Integer> revenueMap = new HashMap<>();
		Map<String, Integer> usersMap = new HashMap<>();

		for (String month : monthOrder) {
			salesMap.put(month, 0);
			orderCountMap.put(month, 0);
			revenueMap.put(month, 0);
			usersMap.put(month, 0);
		}

		// Process orders and aggregate data by month
		for (Order order : orders) {
			String month = order.getDateTime().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

			salesMap.put(month, salesMap.get(month) + order.getOrderDetails().size());
			orderCountMap.put(month, orderCountMap.get(month) + 1);
			revenueMap.put(month, revenueMap.get(month) + order.getSubTotalPrice().intValue());
		}

		// Process users and aggregate data by registration month
		for (User user : users) {
			String month = user.getuRegistrationDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

			usersMap.put(month, usersMap.get(month) + 1);
		}

		// Convert maps to sorted lists
		List<Integer> sortedSales = monthOrder.stream().map(salesMap::get).collect(Collectors.toList());
		List<Integer> sortedOrderCounts = monthOrder.stream().map(orderCountMap::get).collect(Collectors.toList());
		List<Integer> sortedRevenue = monthOrder.stream().map(revenueMap::get).collect(Collectors.toList());
		List<Integer> sortedUsers = monthOrder.stream().map(usersMap::get).collect(Collectors.toList());

		// Store data in response map
		data.put("months", monthOrder);
		data.put("sales", sortedSales);
		data.put("orders", sortedOrderCounts);
		data.put("revenue", sortedRevenue);
		data.put("users", sortedUsers);

		return data;
	}
}

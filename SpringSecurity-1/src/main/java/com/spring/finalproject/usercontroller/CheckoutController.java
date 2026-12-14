package com.spring.finalproject.usercontroller;

import java.security.Principal;
import java.text.DecimalFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Cart;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.CartRepository;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;
import com.spring.finalproject.services.PaymentService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class CheckoutController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private CartRepository cartRepositiory;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@Autowired
	private PaymentService paymentService;

	@PostMapping("/checkout")
	public String checkoutPage(Principal principal, Model model, HttpSession session) {

		String email = principal.getName();

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		// Fetch the cart items for the user
		User user = userRepositiory.findByUEmail(email);
		if (user == null) {
			throw new RuntimeException("User not found");
		}

		List<Cart> cartItems = cartRepositiory.findByUser(user);

		// Calculate subtotal
		double subtotal = cartItems.stream()
				.mapToDouble(cartItem -> cartItem.getcQty() * cartItem.getProduct().getpStock().get(0).getPsPrice())
				.sum();

		double shippingCost = (subtotal > 1000) ? 0 : 100; // Free shipping if subtotal > 1000

		// Define a pattern (e.g., 2 decimal places)
		DecimalFormat df = new DecimalFormat("#.##");
		// Calculate tax (5%)
		double tax = subtotal * 0.05;

		// Calculate total
		double total = subtotal + tax + shippingCost;

		String formattotal = df.format(total);

		// Create Cashfree payment order
		String paymentSessionId = paymentService.checkout(Double.parseDouble(formattotal), user);
		model.addAttribute("paymentSessionId", paymentSessionId);

		session.setAttribute("cartItems", cartItems);

		Object disAmountObj = session.getAttribute("checkoutdisamount");
		if (disAmountObj != null) {
			double discountedAmount = (double) disAmountObj;
			model.addAttribute("checkoutDiscountedAmount", discountedAmount);
		}

		// Add data to the model
		model.addAttribute("userId", user.getuId());
		model.addAttribute("user", user);
		model.addAttribute("cartItems", cartItems);
		model.addAttribute("shippingCost", shippingCost);
		model.addAttribute("subtotal", subtotal);
		model.addAttribute("tax", df.format(tax));
		model.addAttribute("total", total);

		return "userpages/checkout"; // Return the checkout.html view
	}

	@GetMapping("/updateaddress")
	public String updateShippingAddress(@RequestParam String uShippingAddress, Principal principal, Model model,
			HttpSession session) {

		String email = principal.getName();
		User user = userRepositiory.findByUEmail(email);
		if (user == null) {
			throw new RuntimeException("User not found");
		}
		user.setuShippingAddress(uShippingAddress);
		userRepositiory.save(user);

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		List<Cart> cartItems = cartRepositiory.findByUser(user);

		// Calculate subtotal
		double subtotal = cartItems.stream()
				.mapToDouble(cartItem -> cartItem.getcQty() * cartItem.getProduct().getpStock().get(0).getPsPrice())
				.sum();

		double shippingCost = (subtotal > 1000) ? 0 : 100; // Free shipping if subtotal > 1000

		// Define a pattern (e.g., 2 decimal places)
		DecimalFormat df = new DecimalFormat("#.##");
		// Calculate tax (5%)
		double tax = subtotal * 0.05;

		// Calculate total
		double total = subtotal + tax + shippingCost;

		// Create Cashfree payment order
		String paymentSessionId = paymentService.checkout(total, user);
		model.addAttribute("paymentSessionId", paymentSessionId);

		session.setAttribute("cartItems", cartItems);

		// Add data to the model
		model.addAttribute("userId", user.getuId());
		model.addAttribute("user", user);
		model.addAttribute("cartItems", cartItems);
		model.addAttribute("shippingCost", shippingCost);
		model.addAttribute("subtotal", subtotal);
		model.addAttribute("tax", df.format(tax));
		model.addAttribute("total", total);
		return "userpages/checkout";
	}

}

package com.spring.finalproject.usercontroller;

import java.security.Principal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.dto.UpdateCartDto;
import com.spring.finalproject.entity.Cart;
import com.spring.finalproject.entity.Coupons;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.CartRepository;
import com.spring.finalproject.repositiory.CouponRepository;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.UserRepositiory;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class CartController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private ProductRepository productRepositiory;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@Autowired
	private CartRepository cartRepositiory;

	@Autowired
	private CouponRepository couponRepository;

	@PostMapping("/add")
	public String addProductToCart(Principal principal, @RequestParam int productId, @RequestParam int quantity,
			Model model, HttpSession session) {

		Boolean isBoolean = true;
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		String email = principal.getName();
		model.addAttribute("pageType", "cart");

		// Fetch user
		User user = userRepositiory.findByUEmail(email);
		if (user == null) {
			throw new RuntimeException("User Not Found...");
		}

		// Fetch product
		Product product = productRepositiory.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));

		int availableStock = product.getpStock().get(0).getPsQty(); // Or product.getTotalQty()

		// Check if product is already in the cart
		Cart cartItem = cartRepositiory.findByUser(user).stream()
				.filter(item -> item.getProduct().getpId() == productId).findFirst().orElse(null);

		int existingQty = (cartItem != null) ? cartItem.getcQty() : 0;
		int newTotalQty = existingQty + quantity;

		if (newTotalQty > availableStock) {
			session.setAttribute("error",
					"Cannot add more than available stock. Max: " + (availableStock - existingQty));
			return "redirect:/user/showcart"; // or wherever the user came from
		}

		if (cartItem == null) {
			cartItem = new Cart();
			cartItem.setUser(user);
			cartItem.setProduct(product);
			cartItem.setcQty(quantity);
			cartItem.setCartDateTime(LocalDateTime.now());
		} else {
			cartItem.setcQty(newTotalQty);
		}

		model.addAttribute("userId", user.getuId());

		// Save cart item
		cartRepositiory.save(cartItem);

		// Update session cart quantity
		List<Cart> updatedCartItems = cartRepositiory.findByUser(user);
		int updatedCartQuantity = (updatedCartItems != null) ? updatedCartItems.size() : 0;

		session.setAttribute("cartQuantity", updatedCartQuantity > 0 ? updatedCartQuantity : null);

		updateTotalAmount(user, session);
		return "redirect:/user/showcart";
	}

	// Remove product from cart
	@GetMapping("/remove/{id}")
	public String removeProductFromCart(@PathVariable("id") String id, Principal principal, Model model,
			HttpSession session) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		int nId = Integer.parseInt(id);

		// Delete cart item
		cartRepositiory.deleteById(nId);

		// ✅ Fetch user to update session cart count
		String email = principal.getName();
		User user = userRepositiory.findByUEmail(email);

		if (user == null) {
			throw new RuntimeException("User Not Found...");
		}

		// ✅ Get the updated cart items
		List<Cart> updatedCartItems = cartRepositiory.findByUser(user);
		int updatedCartQuantity = (updatedCartItems != null) ? updatedCartItems.size() : 0;

		// ✅ Update the session cart count
		if (updatedCartQuantity == 0) {
			session.removeAttribute("cartQuantity");
		} else {
			session.setAttribute("cartQuantity", updatedCartQuantity);
		}

		return "redirect:/user/showcart";
	}

	// Update product from cart
	@PostMapping("/updatecart")
	public ResponseEntity<?> updateProductFromCart(@RequestBody UpdateCartDto updateCartDto, Model model,
			HttpSession session) {

		Boolean isBoolean = true;
		List<Product_category> allCategories = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategories", allCategories);

		// Fetch cart item
		Cart cart = cartRepositiory.findById(updateCartDto.getCartId());

		// Fetch product
		Product product = productRepositiory.findById(cart.getProduct().getpId())
				.orElseThrow(() -> new RuntimeException("Product Not Found"));

		// Use totalQty instead of summing stock list
		if (updateCartDto.getQuantity() > product.getpStock().getFirst().getPsQty()) {
			return ResponseEntity.badRequest().body("Stock not available. Maximum available: " + product.getTotalQty());
		}

		// Update cart quantity
		cart.setcQty(updateCartDto.getQuantity());
		cartRepositiory.save(cart);

		// Fetch user
		User user = userRepositiory.findById(updateCartDto.getUserId())
				.orElseThrow(() -> new RuntimeException("User Not Found"));

		// Recalculate total and remove coupon
		updateTotalAmount(user, session);

		return ResponseEntity.ok("Success");
	}

	// Get user's cart
	@GetMapping("/showcart")
	public String getUserCart(Principal principal, Model model, HttpSession session) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

//		model.addAttribute("pageType", "cart");

		String email = principal.getName();

		// Fetch user
		User user = userRepositiory.findByUEmail(email);

		if (user == null) {
			throw new RuntimeException("User Not Found...");
		}

		System.out.println(user.getuId());

		// Fetch cart items for user
		List<Cart> cartItems = cartRepositiory.findByUser(user);

		// ✅ Fetch cart quantity from session
		Object sessionCartQuantity = session.getAttribute("cartQuantity");
		int cartQuantity = (sessionCartQuantity instanceof Integer) ? (Integer) sessionCartQuantity : 0;
		model.addAttribute("cartQuantity", cartQuantity);

		// ✅ If cart is empty, remove session cartQuantity
		if (cartItems == null || cartItems.isEmpty()) {
			session.removeAttribute("cartQuantity");
			cartQuantity = 0;
		}

		if (cartItems.size() > 0) {
			double subtotal = cartItems.stream().mapToDouble(cartItem -> {
				if (cartItem.getProduct().getpStock() != null && !cartItem.getProduct().getpStock().isEmpty()) {
					return cartItem.getcQty() * cartItem.getProduct().getpStock().get(0).getPsPrice();
				} else {
					return 0;
				}
			}).sum();

			System.out.println(cartItems.getFirst().getcId());

			// Define a pattern (e.g., 2 decimal places)
			DecimalFormat df = new DecimalFormat("#.##");
			// Calculate tax (5%)
			double tax = subtotal * 0.05;
			double shippingCost = (subtotal > 1000) ? 0 : 100; // Free shipping if subtotal > 1000

			// Retrieve discounted amount from session (if exists)
			Object discountedAmountObj = session.getAttribute("discountedAmount");
			Object appliedCoupon = session.getAttribute("AppliedCoupon");

			// If a coupon is applied, set discountedAmount accordingly
			// Otherwise, set it to 0
			double discountedAmount = (discountedAmountObj instanceof Number && appliedCoupon != null)
					? ((Number) discountedAmountObj).doubleValue()
					: 0.0;

			// Set as model attribute
			model.addAttribute("discountedAmount", discountedAmount);
			session.setAttribute("checkoutdisamount", discountedAmount);

			// Retrieve the original total (before discount)
			Object originalTotalObj = session.getAttribute("OriginalTotalAmount");
			double total = originalTotalObj instanceof Double ? (Double) originalTotalObj
					: (subtotal + tax + shippingCost);

			// Check if a discounted total exists in the session
			if (appliedCoupon != null) {
				Object sessionTotal = session.getAttribute("TotalAmount");
				if (sessionTotal instanceof Double) {
					total = (Double) sessionTotal; // Use the discounted total if available
				}

			}

			model.addAttribute("appliedCoupon", appliedCoupon); // Add the applied coupon to the model

//			// Calculate total
//			double total = subtotal + tax + shippingCost;

			model.addAttribute("cartItems", cartItems);
			model.addAttribute("subtotal", subtotal);
			model.addAttribute("userId", user.getuId());
			model.addAttribute("shippingCost", shippingCost);
			model.addAttribute("tax", df.format(tax));
			model.addAttribute("total", total);

		}

		return "userpages/cart";
	}

	private void updateTotalAmount(User user, HttpSession session) {
		List<Cart> cartItems = cartRepositiory.findByUser(user);

		if (!cartItems.isEmpty()) {
			double subtotal = cartItems.stream().mapToDouble(cartItem -> {
				if (cartItem.getProduct().getpStock() != null && !cartItem.getProduct().getpStock().isEmpty()) {
					return cartItem.getcQty() * cartItem.getProduct().getpStock().get(0).getPsPrice();
				} else {
					return 0;
				}
			}).sum();

			double shippingCost = (subtotal > 1000) ? 0 : 100;
			double tax = subtotal * 0.05;
			double total = subtotal + tax;

			// Check if coupon applied
			Object appliedCouponObj = session.getAttribute("AppliedCoupon");
			Integer discountRate = (Integer) session.getAttribute("CouponDiscount");

			if (appliedCouponObj != null && discountRate != null) {
				Coupons coupon = couponRepository.findByCName(appliedCouponObj.toString());

				double discountedAmount = (total * discountRate / 100.0);
				if (coupon.getcMaxDiscount() != null && discountedAmount > coupon.getcMaxDiscount()) {
					discountedAmount = coupon.getcMaxDiscount();
				}

				total = total - discountedAmount + shippingCost;

				// ✅ Update both discount and total
				session.setAttribute("discountedAmount", discountedAmount);
				session.setAttribute("checkoutdisamount", discountedAmount);
			} else {
				session.removeAttribute("discountedAmount");
			}

			session.setAttribute("TotalAmount", total);
			session.setAttribute("OriginalTotalAmount", subtotal + tax + shippingCost); // Store original
		} else {
			session.removeAttribute("TotalAmount");
			session.removeAttribute("OriginalTotalAmount");
			session.removeAttribute("discountedAmount");
		}
	}

}

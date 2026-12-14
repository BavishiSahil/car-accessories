package com.spring.finalproject.usercontroller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cashfree.model.PaymentEntity;
import com.cashfree.model.PaymentEntity.PaymentStatusEnum;
import com.spring.finalproject.emailsender.EmailsSenderService;
import com.spring.finalproject.entity.Cancel_Order;
import com.spring.finalproject.entity.Cart;
import com.spring.finalproject.entity.ManagePayment;
import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.OrderDetail;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.Product_stock;
import com.spring.finalproject.entity.Return_Order;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.CancelOrderRepositiory;
import com.spring.finalproject.repositiory.CartRepository;
import com.spring.finalproject.repositiory.OrderDetailRepositiory;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.PaymentRepositiory;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ProductStockRepository;
import com.spring.finalproject.repositiory.UserRepositiory;
import com.spring.finalproject.repositiory.returnOrderRepository;
import com.spring.finalproject.services.PaymentService;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

@Controller
@RequestMapping("/user")
public class OrderController {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private OrderRepositiory orderRepositiory;

	@Autowired
	private OrderDetailRepositiory orderDetailRepositiory;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@Autowired
	private CancelOrderRepositiory cancelOrderRepositiory;

	@Autowired
	private ProductRepository productRepositiory;

	@Autowired
	private returnOrderRepository returnOrderRepository;

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private PaymentRepositiory paymentRepositiory;

	@Autowired
	private ProductStockRepository productStockRepositiory;

	private EmailsSenderService emailsSenderService;

	@Autowired
	private PaymentService paymentService;

	public OrderController(EmailsSenderService emailsSenderService) {
		this.emailsSenderService = emailsSenderService;
	}

	// Define a custom format pattern
	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

//	@Autowired
//	private UserRepositiory userRepositiory;

	@GetMapping("/placeorder/{uId}/{paymentOrderId}")
	@Transactional
	public String placeOrder(@PathVariable String uId, @PathVariable String paymentOrderId, HttpSession session,
			Model model) {
		try {

			PaymentEntity paymentObj = paymentService.paymentId(paymentOrderId);
			System.out.println(paymentObj);

			Boolean isBoolean = new Boolean(true);
			List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
			model.addAttribute("allCategoriees", allCategoriees);

			if (paymentObj == null) {
				return "redirect:/";
			}
			System.out.println(paymentObj.getPaymentStatus());
			if (paymentObj.getPaymentStatus().equals(PaymentStatusEnum.SUCCESS)) {

				int userId = Integer.parseInt(uId);
				String paymentId = paymentObj.getCfPaymentId();
				double totalPrice = 0.0; // Variable to store the total price of the order

				User user = userRepositiory.findByUId(userId);

				ManagePayment payment = new ManagePayment();
				payment.setPaymentId(paymentId);
				payment.setTotalAmount(totalPrice);
				payment.setPaymentDateTime(LocalDateTime.now());
				payment.setPaymentMethod("UPI");
				payment.setStatus("Success");
				payment = paymentRepositiory.save(payment); // Persist and retrieve the managed entity

				// Create a new order
				Order order = new Order();
				order.setDateTime(LocalDateTime.now());
				order.setDeliveryStatus("Success");
				order.setUser(user);
				order.setManagePayment(payment);

				List<String> proIds = new ArrayList<>();
				List<String> qtys = new ArrayList<>();

				List<Cart> cartItems = (List<Cart>) session.getAttribute("cartItems");
				String[] productIds = new String[cartItems.size()];
				String[] quantities = new String[cartItems.size()];
				int k = 0;
				for (Cart cartItem : cartItems) {
					productIds[k] = String.valueOf(cartItem.getProduct().getpId());
					quantities[k] = String.valueOf(cartItem.getcQty());
					k++;
				}

				if (productIds == null || quantities == null || productIds.length != quantities.length) {
					throw new IllegalArgumentException("Invalid product or quantity data");
				}
				List<OrderDetail> orderDetails = new ArrayList<>();

				for (int i = 0; i < productIds.length; i++) {

					int productId = Integer.parseInt(productIds[i]);
					int quantity = Integer.parseInt(quantities[i]);

					// Retrieve the product
					Optional<Product> productOpt = productRepositiory.findByPId(productId);
					if (productOpt.isEmpty()) {
						throw new IllegalArgumentException("Product with ID " + productId + " not found");
					}

					Product product = productOpt.get();

					List<Product_stock> pstock = productStockRepositiory.findByProduct(product);
					int remainQty = quantity;
					OrderDetail orderDetail = new OrderDetail();
					for (Product_stock prostock : pstock) {
						orderDetail = new OrderDetail();
						orderDetail.setOrder(order);
						orderDetail.setProduct(product);
						orderDetail.setPrice(prostock.getPsPrice());
						orderDetail.setDeliveryStatus("Accepted");

						if (remainQty <= 0) {
							break;
						}

						int stockQty = prostock.getPsQty();
						if (stockQty >= remainQty) {
							orderDetail.setQuantity(remainQty);
							prostock.setPsQty(stockQty - remainQty);

							if (stockQty == remainQty) {
								product.getpStock().remove(prostock);
								productStockRepositiory.deleteById(prostock.getPsId());
							} else {
								productStockRepositiory.save(prostock);
							}

							remainQty = 0;
						} else {
							remainQty -= stockQty;
							orderDetail.setQuantity(prostock.getPsQty());
							product.getpStock().remove(prostock);
							productStockRepositiory.deleteById(prostock.getPsId());
						}
						orderDetails.add(orderDetail);
						totalPrice += orderDetail.getPrice() * orderDetail.getQuantity(); // Add to total price

					}

					product.setTotalQty(product.getTotalQty() - quantity);
					productRepositiory.save(product);
				}

				// Convert total price to BigDecimal
				BigDecimal totalPriceBigDecimal = BigDecimal.valueOf(totalPrice);

				// Calculate tax (5% of subtotal)
				BigDecimal taxAmount = totalPriceBigDecimal.multiply(BigDecimal.valueOf(0.05)).setScale(2,
						RoundingMode.HALF_UP);

				// Apply shipping charge logic
				BigDecimal shippingCharge = totalPriceBigDecimal.compareTo(BigDecimal.valueOf(1000)) < 0
						? BigDecimal.valueOf(100)
						: BigDecimal.ZERO;

				// Final total (Subtotal + Tax + Shipping)
				BigDecimal totalWithTaxAndShipping = totalPriceBigDecimal.add(taxAmount).add(shippingCharge);

				// Set values in Order object
				order.setSubTotalPrice(totalPriceBigDecimal); // Stores price before tax
				order.setTaxAmount(taxAmount); // New field to store tax
				order.setShippingCharge(shippingCharge);
				order.setTotalPriceWithTaxAndShipping(totalWithTaxAndShipping);

				// Persist the order (cascades will save OrderDetails)
				order.setOrderDetails(orderDetails);

				Object disAmountObj = session.getAttribute("checkoutdisamount");
				double discountedAmount = 0.0;
				if (disAmountObj != null) {
					discountedAmount = (double) disAmountObj;

					// Convert the double to BigDecimal
					BigDecimal discountBigDecimal = BigDecimal.valueOf(discountedAmount);

					// Now set the BigDecimal discount amount
					order.setDiscountAmount(discountBigDecimal);
				}
				session.removeAttribute("checkoutdisamount");
				orderRepositiory.save(order);

				// Email Body,Subject......

				StringBuilder orderDetails1 = new StringBuilder("Order Details:\r\n");
				// Loop through all OrderDetail objects and append product names
				for (OrderDetail orderDetail : order.getOrderDetails()) {
					orderDetails1.append("- ").append(orderDetail.getProduct().getpName()).append("\r\n");
				}
				// Add the total price to the message
				orderDetails1.append("Total Amount: ").append(order.getTotalPriceWithTaxAndShipping()).append("\r\n");
				// Convert StringBuilder to String for output or further processing
				String message = orderDetails1.toString();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				String subject = "Thank You for Your Order! 🎉";
				String body = "<html><body style='font-family: Arial, sans-serif; color: #333; padding: 20px;'>"
						+ "<div style='max-width: 600px; margin: auto; border: 1px solid #ddd; padding: 20px; border-radius: 10px; background-color: #f9f9f9;'>"
						+ "<h2 style='color: #0275d8; text-align: center;'>🎉 Order Confirmation - Car Decor</h2>"
						+ "<p>Dear <strong>" + user.getuName() + "</strong>,</p>"
						+ "<p>Thank you for shopping with <strong>Car Decor</strong>! Your order <strong>#"
						+ order.getOrderId() + "</strong> has been successfully placed on <strong>"
						+ order.getDateTime().format(formatter)
						+ "</strong>. Our team is working hard to process and ship your items as soon as possible.</p>"

						// Order Details Section
						+ "<h3 style='color: #5cb85c;'>📦 Order Details:</h3>"
						+ "<table style='width: 100%; border-collapse: collapse; background-color: #fff; border-radius: 8px;'>"

						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>🆔 <strong>Order ID:</strong></td><td style='padding: 10px; border: 1px solid #ddd;'>"
						+ order.getOrderId() + "</td></tr>"

						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>💳 <strong>Payment ID:</strong></td><td style='padding: 10px; border: 1px solid #ddd;'>"
						+ paymentId + "</td></tr>"

						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>🗓 <strong>Order Date:</strong></td><td style='padding: 10px; border: 1px solid #ddd;'>"
						+ order.getDateTime().format(formatter) + "</td></tr>"

						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>🚚 <strong>Shipping Charge:</strong></td><td style='padding: 10px; border: 1px solid #ddd;'>₹"
						+ order.getShippingCharge() + "</td></tr>"

						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>🛍 <strong>Items:</strong></td><td style='padding: 10px; border: 1px solid #ddd;'>"
						+ formatItems(order.getOrderDetails()) + "</td></tr>" // Calls a method to format items

						// Discount Amount Section
						+ (order.getDiscountAmount() != null
								? "<tr><td style='padding: 10px; border: 1px solid #ddd;'>💸 <strong>Discount:</strong></td><td style='padding: 10px; border: 1px solid #ddd; color: #5bc0de;'>₹"
										+ order.getDiscountAmount() + "</td></tr>"
								: "")

						// Total Price After Discount Section
						+ "<tr><td style='padding: 10px; border: 1px solid #ddd;'>💰 <strong>Total Amount:</strong></td><td style='padding: 10px; border: 1px solid #ddd; font-weight: bold; color: #d9534f;'>₹"
						+ (order.getDiscountAmount() != null
								? (order.getTotalPriceWithTaxAndShipping().subtract(order.getDiscountAmount()))
								: order.getTotalPriceWithTaxAndShipping())
						+ "</td></tr>"

						+ "</table>"

						// Tracking Button
						+ "<p style='text-align: center; margin-top: 20px;'><a href='https://yourstore.com/track-order' "
						+ "style='background-color: #0275d8; color: white; padding: 10px 15px; text-decoration: none; border-radius: 5px; display: inline-block;'>"
						+ "🔍 Track Your Order</a></p>"

						// Customer Support Section
						+ "<p>If you have any questions, feel free to reach out to us at <a href='mailto:support@cardecor.com' style='color: #0275d8;'>"
						+ "support@cardecor.com</a> or call us at <strong>+91 98765 43210</strong>.</p>"

						// Closing Message
						+ "<p>Thank you for choosing <strong>Car Decor</strong>! 🚗✨</p>"
						+ "<p><strong>Warm Regards,</strong><br>The Car Decor Team</p>" + "</div>" + "</body></html>";

				emailsSenderService.sendEmail(user.getuEmail(), subject, body);

				// Clear the cart after a successful order
				cartRepository.deleteByUser(user);
				session.removeAttribute("cartItems"); // Remove from session

				return "redirect:/user/invoice/" + paymentId;
			} else {
				int userId = Integer.parseInt(uId);
				User user = userRepositiory.findByUId(userId);
				String subject = "⚠️ Order Failed - Immediate Action Required!";
				// HTML Email Body
				String body = "<html><body style='font-family: Arial, sans-serif; color: #333; padding: 20px;'>"
						+ "<div style='max-width: 600px; margin: auto; border: 1px solid #ddd; padding: 20px; border-radius: 10px;'>"
						+ "<h2 style='color: #d9534f; text-align: center;'>Order Failed ❌</h2>" + "<p>Dear <strong>"
						+ user.getuName() + "</strong>,</p>"
						+ "<p>We regret to inform you that your recent order <strong> </strong> could not be processed due to a payment issue.</p>"
						+ "<p><strong>Possible Reasons:</strong></p>" + "<ul>"
						+ "<li>Payment declined by your bank</li>" + "<li>Insufficient funds</li>"
						+ "<li>Technical issue during checkout</li>" + "</ul>"
						+ "<p style='color: #d9534f;'><strong>Please retry the payment or use an alternative payment method.</strong></p>"
						+ "<p>If you need assistance, feel free to <a href='mailto:support@yourstore.com' style='color: #0275d8;'>contact our support team</a>.</p>"
						+ "<hr>"
						+ "<p style='text-align: center;'><a href='https://yourstore.com/orders' style='background-color: #d9534f; color: white; padding: 10px 15px; text-decoration: none; border-radius: 5px;'>Retry Payment</a></p>"
						+ "<p>Best Regards,</p>" + "<p><strong>Your Store Team</strong></p>" + "</div>"
						+ "</body></html>";

				emailsSenderService.sendEmail(user.getuEmail(), subject, body);
				return "redirect:/";
			}
		} catch (Exception e) {
			e.printStackTrace();
			return "Error placing order: " + e.getMessage();
		}
	}

	private String formatItems(List<OrderDetail> orderDetails) {
		StringBuilder items = new StringBuilder("<ul style='padding-left: 15px; margin: 0;'>");
		for (OrderDetail detail : orderDetails) {
			BigDecimal price = BigDecimal.valueOf(detail.getPrice()); // Convert float to BigDecimal
			BigDecimal quantity = BigDecimal.valueOf(detail.getQuantity()); // Convert int/float to BigDecimal
			BigDecimal totalPrice = price.multiply(quantity); // Perform multiplication correctly

			items.append("<li style='margin-bottom: 5px;'>").append("<strong>").append(detail.getProduct().getpName())
					.append("</strong> ").append("(Qty: ").append(detail.getQuantity()).append(") - ₹")
					.append(totalPrice.setScale(2, RoundingMode.HALF_UP)) // Ensure two decimal places
					.append("</li>");
		}
		items.append("</ul>");
		return items.toString();
	}

	@GetMapping("/showuserorders")
	public String showOrder(Principal principal, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		model.addAttribute("pageType", "showuserorder");

		try {
			String email = principal.getName();

			User user = userRepositiory.findByUEmail(email);
			// Fetch all orders for the given userId with their order details and product
			// info
			List<Order> orders = orderRepositiory.findByUser(user);

			// Add orders to the model for rendering in the view
			model.addAttribute("orders", orders);

			return "userpages/showuserorder"; // The Thymeleaf view to display order details

		} catch (NumberFormatException e) {
			model.addAttribute("errorMessage", "Invalid User ID format.");
			return "orderError"; // Redirect to an error view if the userId is not a valid number
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("errorMessage", "Error fetching order details: " + e.getMessage());
			return "orderError"; // Redirect to an error view if there's an exception
		}
	}

	@GetMapping("/showorderdetails/{oid}")
	public String showorderdetails(@PathVariable("oid") String oId, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		model.addAttribute("pageType", "showorderdetails");
		int orderId = Integer.parseInt(oId);

		Optional<Order> order = orderRepositiory.findById(orderId);

		int userId = order.get().getUser().getuId();

		User user = userRepositiory.findByUId(userId);

		Order order1 = order.get();

		List<OrderDetail> orderDetails = orderDetailRepositiory.findByOrder(order.get());

		model.addAttribute("currentDateTime", LocalDateTime.now()); // Add current datetime
		model.addAttribute("order", order1);
		model.addAttribute("user", user);
		model.addAttribute("orderdetails", orderDetails);

		return "userpages/showuserorderdetails";
	}

	@GetMapping("/invoice/{paymentid}")
	public String generateInvoice(@PathVariable("paymentid") String paymentid, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		model.addAttribute("pageType", "generateinvoice");

		String paymentId = paymentid;

		Optional<ManagePayment> byId = paymentRepositiory.findById(paymentId);

		Optional<Order> order = orderRepositiory.findByManagePayment(byId.get());

		List<OrderDetail> orderDetails = orderDetailRepositiory.findByOrder(order.get());

		model.addAttribute("order", order);
		model.addAttribute("orderdetails", orderDetails);
		model.addAttribute("currentdate", LocalDateTime.now().format(formatter));
		return "userpages/generateinvoice";
	}

	@PostMapping("/cancelorder/{orderDetailId}")
	@ResponseBody
	public ResponseEntity<String> cancelOrder(@PathVariable int orderDetailId,
			@RequestBody Map<String, String> requestBody) {

		String reason = requestBody.get("reason");
		String comment = requestBody.get("comment");

		OrderDetail orderDetail = orderDetailRepositiory.findById(orderDetailId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		Product product = orderDetail.getProduct(); // Get the associated product

		// Update order status
		orderDetail.setDeliveryStatus("Canceled");

		// Create a new CancelOrder instance
		Cancel_Order cancelOrder = new Cancel_Order();
		cancelOrder.setOrderDetail(orderDetail); // Set OrderDetail
		cancelOrder.setCancelReason(reason); // Set cancellation reason
		cancelOrder.setCancelComment(comment); // Set cancellation comment
		cancelOrder.setCancelDateTime(LocalDateTime.now());

		// Link to OrderDetail and save
		orderDetail.setCancelOrder(cancelOrder);
		cancelOrderRepositiory.save(cancelOrder);
		orderDetailRepositiory.save(orderDetail);

		// Restore the canceled quantity to product stock
		Product_stock productStock = new Product_stock();
		productStock.setProduct(product); // Link to the product
		productStock.setPsQty(orderDetail.getQuantity()); // Add the returned quantity
		productStock.setPsPrice(orderDetail.getPrice()); // Use the price from order

		productStockRepositiory.save(productStock); // Save the new stock entry

		// Increase the total quantity of the product
		int updatedTotalQty = product.getTotalQty() + orderDetail.getQuantity();
		product.setTotalQty(updatedTotalQty);
		productRepositiory.save(product); // Save updated product quantity

		return ResponseEntity.ok("Order canceled, stock updated, and product total quantity increased successfully");
	}

	@PostMapping("/returnorder/{orderDetailId}")
	@ResponseBody
	public ResponseEntity<String> returnUserOrder(@PathVariable("orderDetailId") int orderDetailId,
			@RequestBody Map<String, String> requestBody) {

		String reason = requestBody.get("reason");
		String comment = requestBody.get("comment"); // Get additional comment

		System.out.println("--------------------------------------------------");

		OrderDetail orderDetail = orderDetailRepositiory.findById(orderDetailId)
				.orElseThrow(() -> new RuntimeException("Order not found"));

		Product product = orderDetail.getProduct();

		// Update Order Status
		orderDetail.setDeliveryStatus("Order Returned");
		orderDetailRepositiory.save(orderDetail);

		// Create Return Order Entry
		Return_Order returnOrder = new Return_Order();
		returnOrder.setOrderDetail(orderDetail);
		returnOrder.setReturnReason(reason);
		returnOrder.setReturnComment(comment); // Store the comment
		returnOrder.setReturnDate(LocalDateTime.now());

		returnOrderRepository.save(returnOrder);

		// Find the stock entry for this product and update stock safely
		List<Product_stock> productStockList = product.getpStock();
		if (!productStockList.isEmpty() && productStockList.get(0) != null) {
			Product_stock stock = productStockList.get(0);
			stock.setPsQty(stock.getPsQty() + orderDetail.getQuantity());
			productStockRepositiory.save(stock);
		}

		return ResponseEntity.ok("Return request submitted successfully.");
	}

	// Scheduled to run every 30 minutes to check order status
	@Scheduled(cron = "0 * 8-20 * * ?") // Runs every 1 minute between 8 AM - 8 PM
	public void updateOrderStatusOutOfDelivery() {
		List<OrderDetail> pendingOrders = orderDetailRepositiory.findByDeliveryStatus("Accepted"); // Fetch "Processing"
																									// orders

		for (OrderDetail OrderDetail : pendingOrders) {
			LocalDateTime orderTime = OrderDetail.getOrder().getDateTime(); // Order placed time
			LocalDateTime expectedDeliveryTime = orderTime.plusHours(24); // Add 5 hours

			// Define allowed time range (8 AM - 8 PM)
			LocalTime startTime = LocalTime.of(8, 0);
			LocalTime endTime = LocalTime.of(20, 0);

			// If expected time is before 8 AM, set it to 8 AM
			if (expectedDeliveryTime.toLocalTime().isBefore(startTime)) {
				expectedDeliveryTime = expectedDeliveryTime.toLocalDate().atTime(startTime);
			}
			// If expected time is after 8 PM, move to next day's 8 AM
			else if (expectedDeliveryTime.toLocalTime().isAfter(endTime)) {
				expectedDeliveryTime = expectedDeliveryTime.toLocalDate().plusDays(1).atTime(startTime);
			}

			// If current time is greater than or equal to expectedDeliveryTime, update
			// status
			if (LocalDateTime.now().isAfter(expectedDeliveryTime)) {
				OrderDetail.setDeliveryStatus("Out of Delivery");
				orderDetailRepositiory.save(OrderDetail); // Save updated status in DB
			}
		}
	}

	@Scheduled(cron = "0 * 8-20 * * ?") // Runs every 1 minute between 8 AM - 8 PM
	public void updateOrderStatusDelivered() {
		List<OrderDetail> outForDeliveryOrders = orderDetailRepositiory.findByDeliveryStatus("Out of Delivery"); // Fetch
																													// orders
																													// that
																													// are
																													// "Out
																													// of
																													// Delivery"
		System.out.println("Sizeeeeeeeeeeeeeeeeeeeeeeeeeeeee" + outForDeliveryOrders.size());
		for (OrderDetail orderDetail : outForDeliveryOrders) {
			LocalDateTime orderTime = orderDetail.getOrder().getDateTime(); // Order placed time
			LocalDateTime expectedDeliveryTime = orderTime.plusDays(2); // Add 2 days for delivery

			// Define allowed time range (8 AM - 8 PM)
			LocalTime startTime = LocalTime.of(8, 0);
			LocalTime endTime = LocalTime.of(20, 0);

			// Ensure delivery happens within 8 AM - 8 PM
			if (expectedDeliveryTime.toLocalTime().isBefore(startTime)) {
				expectedDeliveryTime = expectedDeliveryTime.toLocalDate().atTime(startTime);
			} else if (expectedDeliveryTime.toLocalTime().isAfter(endTime)) {
				expectedDeliveryTime = expectedDeliveryTime.toLocalDate().plusDays(1).atTime(startTime);
			}

			// If current time is greater than or equal to expectedDeliveryTime, update
			// status
			if (LocalDateTime.now().isAfter(expectedDeliveryTime)) {
				orderDetail.setDeliveryStatus("Delivered");
				orderDetailRepositiory.save(orderDetail); // Save updated status in DB
			}
		}
	}

}

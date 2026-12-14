package com.spring.finalproject.usercontroller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.finalproject.entity.Coupons;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.repositiory.CouponRepository;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class CouponsController {

	@Autowired
	private CouponRepository couponRepository;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@GetMapping("/coupons")
	public String applyCoupon(@RequestParam("couponcode") String code, HttpSession session,
			RedirectAttributes redirectAttrs) {

		// Fetch user subtotal and tax from session (or recalculate them here)
		Object originalTotalObj = session.getAttribute("OriginalTotalAmount");

		if (originalTotalObj == null) {
			redirectAttrs.addFlashAttribute("errorMsg", "Cart total not found.");
			return "redirect:/user/showcart";
		}

		double originalTotal = originalTotalObj instanceof Double ? (Double) originalTotalObj
				: ((Integer) originalTotalObj).doubleValue();

		// Recalculate subtotal + tax only (excluding shipping)
		double shipping = (originalTotal > 1000) ? 0 : 100;
		double discountableAmount = originalTotal - shipping;

		// Fetch coupon from DB
		Coupons coupon = couponRepository.findByCName(code);
		if (coupon == null) {
			redirectAttrs.addFlashAttribute("errorMsg", "Invalid or expired coupon.");
			return "redirect:/user/showcart";
		}

		// ✅ Check if coupon's start and end dates are valid
		LocalDateTime currentDateTime = LocalDateTime.now();
		if (coupon.getcStartDateTime().isAfter(currentDateTime)) {
			redirectAttrs.addFlashAttribute("errorMsg", "Coupon is not valid yet. It starts on "
					+ coupon.getcStartDateTime().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
			return "redirect:/user/showcart";
		}

		if (coupon.getcEndDateTime().isBefore(currentDateTime)) {
			redirectAttrs.addFlashAttribute("errorMsg", "Coupon has expired. It ended on "
					+ coupon.getcEndDateTime().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
			return "redirect:/user/showcart";
		}

		// ✅ Check if discountable amount meets the minimum amount requirement
		double minAmount = coupon.getcMinAmount(); // Make sure this field exists in the entity
		if (discountableAmount < minAmount) {
			redirectAttrs.addFlashAttribute("errorMsg",
					"Your cart total (excluding shipping) must be at least ₹" + minAmount + " to use this coupon.");
			return "redirect:/user/showcart";
		}

		// Calculate discount
		int discountRate = coupon.getcDiscountRate();
		Integer maxDiscount = coupon.getcMaxDiscount();

		double discount = discountableAmount * discountRate / 100.0;
		if (maxDiscount != null && discount > maxDiscount) {
			discount = maxDiscount;
		}

		// Update session values
		double newTotal = originalTotal - discount;
		session.setAttribute("TotalAmount", newTotal);
		session.setAttribute("AppliedCoupon", code);
		session.setAttribute("discountedAmount", discount);
		session.setAttribute("CouponDiscount", discountRate);

		redirectAttrs.addFlashAttribute("successMsg", "Coupon applied successfully!");

		return "redirect:/user/showcart";
	}
	

	

	@GetMapping("/removeCoupon")
	public String removeCoupon(HttpSession session, Model model) {
		Boolean isBoolean = true;
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		// Restore total to original
		Object originalTotalObj = session.getAttribute("OriginalTotalAmount");
		if (originalTotalObj instanceof Double) {
			double originalTotal = (Double) originalTotalObj;
			session.setAttribute("TotalAmount", originalTotal); // ✅ Restore
		}

		// ❌ DON'T remove OriginalTotalAmount
		session.removeAttribute("AppliedCoupon");
		session.removeAttribute("CouponDiscount");
		session.removeAttribute("discountedAmount");

		return "redirect:/user/showcart";
	}

}

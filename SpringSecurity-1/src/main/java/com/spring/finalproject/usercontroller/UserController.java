package com.spring.finalproject.usercontroller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.finalproject.entity.Coupons;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.repositiory.CouponRepository;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserRepositiory userRepositiory;

	@Autowired
	ProductRepository productRepo;

	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@Autowired
	CouponRepository couponRepository;

	@GetMapping("/")
	public String homePages(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		System.out.println(allCategoriees.toString());

		model.addAttribute("allCategoriees", allCategoriees);

		List<Coupons> coupons = couponRepository.findAll();

		// Optionally: Filter by current date if you want only active coupons
		LocalDateTime now = LocalDateTime.now();
		List<Coupons> activeCoupons = coupons.stream()
				.filter(c -> c.getcStartDateTime().isBefore(now) && c.getcEndDateTime().isAfter(now))
				.collect(Collectors.toList());

		System.out.println(coupons.getFirst().getcName());
		model.addAttribute("coupons", activeCoupons);

		return "userpages/userhome";
	}

	@GetMapping("/Home")
	public String homePage(Model model) {
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		List<Coupons> coupons = couponRepository.findAll();

		// Optionally: Filter by current date if you want only active coupons
		LocalDateTime now = LocalDateTime.now();
		List<Coupons> activeCoupons = coupons.stream()
				.filter(c -> c.getcStartDateTime().isBefore(now) && c.getcEndDateTime().isAfter(now))
				.collect(Collectors.toList());

		System.out.println(coupons.getFirst().getcName());

		model.addAttribute("coupons", activeCoupons);
		return "userpages/userhome";
	}

	@GetMapping("/shop")
	public String shopView(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());

		model.addAttribute("allCategoriees", allCategoriees);

		model.addAttribute("pageType", "cart");

		List<Product> products = productRepo.findAll();
		Optional<List<Product>> optionalProducts = products.isEmpty() ? Optional.empty() : Optional.of(products);

		model.addAttribute("products", optionalProducts);
		System.out.println("Successful");
		return "userpages/shop";
	}

	@GetMapping("/checkout")
	public String checkoutView(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		return "userpages/checkout";
	}

	@GetMapping("/contact")
	public String contactView(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		return "userpages/contact";
	}

}

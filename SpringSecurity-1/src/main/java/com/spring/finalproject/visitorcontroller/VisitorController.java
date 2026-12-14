package com.spring.finalproject.visitorcontroller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.finalproject.entity.Coupons;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.Rating_Feedback;
import com.spring.finalproject.entity.Role;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.CouponRepository;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ReviewRepositiory;
import com.spring.finalproject.repositiory.RoleRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;
import com.spring.finalproject.repositiory.WishlistRepositiory;
import com.spring.finalproject.usercontroller.OrderController;

@Controller
public class VisitorController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	private RoleRepositiory roleRepositiory;

	@Autowired
	public ProductRepository productRepo;

	@Autowired
	public CouponRepository couponRepo;

	@Autowired
	private WishlistRepositiory wishlistRepositiory;

	@Autowired
	private OrderController OrderController;

	@Autowired
	private ProductCategoryRepositiory productCatRepo;

	@Autowired
	private ReviewRepositiory reviewRepositiory;

	@Autowired
	private CouponRepository couponRepository;

	@GetMapping("/")
	public String homePages(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);

		List<Coupons> coupons = couponRepository.findAll();

		// Optionally: Filter by current date if you want only active coupons
		LocalDateTime now = LocalDateTime.now();
		List<Coupons> activeCoupons = coupons.stream()
				.filter(c -> c.getcStartDateTime().isBefore(now) && c.getcEndDateTime().isAfter(now))
				.collect(Collectors.toList());

		System.out.println(coupons.getFirst().getcName());
		model.addAttribute("coupons", activeCoupons);

		List<Product> products = productRepo.findAll();
		Collections.shuffle(products);
		List<Product> limitedProducts = products.stream().limit(4).collect(Collectors.toList());

		// Maps to store calculated prices and discounts
		Map<Integer, Double> originalPriceMap = new HashMap<>();
		Map<Integer, Integer> discountMap = new HashMap<>();

		Random random = new Random();

		for (Product product : limitedProducts) {
			if (!product.getpStock().isEmpty()) {
				double salePrice = product.getpStock().get(0).getPsPrice();
				int discount = 10 + random.nextInt(31); // Random discount between 10% and 40%
				double originalPrice = salePrice / (1 - discount / 100.0);

				originalPriceMap.put(product.getpId(), originalPrice);
				discountMap.put(product.getpId(), discount);
			}
		}

		model.addAttribute("products", limitedProducts);
		model.addAttribute("originalPriceMap", originalPriceMap);
		model.addAttribute("discountMap", discountMap);

		return "userpages/userhome";
	}

	@GetMapping("/login")
	public String login(org.springframework.ui.Model model) {
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);
		model.addAttribute("pageType", "login");
		return "userpages/login";
	}

	@GetMapping("/showusercoupons")
	public String showCoupons(Model model) {
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);
		List<Coupons> coupons = couponRepository.findAll(); // Fetch all coupons from DB
		model.addAttribute("coupons", coupons); // Add coupons list to the model
		return "userpages/showcoupons"; // View name
	}

	@GetMapping("/adminlogin")
	public String adminLogin(org.springframework.ui.Model model) {
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);
		model.addAttribute("pageType", "login");
		return "adminpages/adminlogin";
	}

//	@PostMapping("/loginprocess")
//	public String loginProcess(@RequestParam("uEmail") String Email, @RequestParam("uPassword") String password,
//			org.springframework.ui.Model model) {
//		User user = userRepositiory.findByUEmail(Email);
//
//		String sPassword = user.getuPassword();
//		System.out.println(user.getRole().getrName());
//		if (user.getRole().getrName().equals("USER")) {
//			model.addAttribute("user", user);
//			return "Home";
//		} else {
//			return "adminpages/admindashboard";
//		}
//
//	}

	@GetMapping("/register")
	public String register(Model model) {
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);
		model.addAttribute("pageType", "registration");
		return "userpages/register";
	}

	@PostMapping("/registerprocess")
	public String registerProcess(@ModelAttribute("User") User user, Model model) {

		Boolean isBoolean = Boolean.TRUE;
		List<Product_category> allCategories = productCatRepo.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategories);

		model.addAttribute("pageType", "login");
		Role role = roleRepositiory.findByRId(0);
		user.setRole(role);
		user.setuPassword(passwordEncoder.encode(user.getuPassword()));
		user.setuRegistrationDate(LocalDateTime.now());
		user.setuShippingAddress(user.getuAddress());
		userRepositiory.save(user);
		return "userpages/login";
	}

	@GetMapping("/shop")
	public String shopView(@RequestParam(value = "categoryId", required = false) Integer categoryId, Model model) {
		Boolean isBoolean = Boolean.TRUE;
		List<Product_category> allCategories = productCatRepo.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategories);
		model.addAttribute("pageType", "cart");

		List<Product> products;

		if (categoryId != null) {
			Optional<Product_category> category = productCatRepo.findById(categoryId);
			if (category.isPresent()) {
				// Fetch only active products of the selected category
				products = productRepo.findBypCategoryAndIsActive(category.get(), true);
			} else {
				products = new ArrayList<>(); // Empty list if category is not found
			}
		} else {
			// Fetch all active products if no category is selected
			products = productRepo.findByIsActive(true);
		}

		model.addAttribute("products", products);
		System.out.println("Successful");
		return "userpages/shop";
	}

	@GetMapping("/userproductdetails/{id}")
	public String userShowProductdetails(@PathVariable("id") String pid, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);

		int productId = Integer.parseInt(pid);
		System.out.println(productId);
		model.addAttribute("pageType", "showproductdetails");
		Optional<Product> product = productRepo.findByPId(productId);
		System.out.println(product.get().getpName());

		List<Rating_Feedback> productallrf = Optional.ofNullable(reviewRepositiory.findByProduct(product.get()))
				.orElse(Collections.emptyList());

		model.addAttribute("product", product);
		model.addAttribute("productallrfs", productallrf);

		return "userpages/usershowproductdetails";
	}

	@GetMapping("/category/{id}")
	public String showCategoryProduct(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);

		int cId = Integer.parseInt(id);

		Optional<Product_category> category = productCatRepo.findById(cId);

		if (category.isPresent()) {
			redirectAttributes.addAttribute("categoryId", cId); // Pass categoryId to shop
		}

		return "redirect:/shop";
	}

	@GetMapping("/contact")
	public String showContactPage(Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCatRepo.findByIsActive(isBoolean);
		System.out.println("System.out.println(allCategoriees.toString());" + allCategoriees.toString());
		model.addAttribute("allCategoriees", allCategoriees);

		model.addAttribute("pageType", "usercss/contact");
		return "userpages/contact";
	}

}

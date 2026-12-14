package com.spring.finalproject.usercontroller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/user")
public class UserProfileController {

	@Autowired
	private UserRepositiory userRepositiory;
	
	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@GetMapping("/profile")
	public String profileView(Principal principal, Model model) {

		String email = principal.getName();
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		User user = userRepositiory.findByUEmail(email);

		model.addAttribute("users", user);

		model.addAttribute("pageType", "profile");
		return "userpages/profile";
	}
	
	@GetMapping("/edit")
	public String showEditForm(Model model, Principal principal) {
		String email = principal.getName();
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		User user = userRepositiory.findByUEmail(email);

		model.addAttribute("users", user);

		model.addAttribute("pageType", "admincss/editadminprofile");

		return "userpages/edituserprofile"; // This is the Thymeleaf template for editing the profile
	}

	@PostMapping("/update")
	public String updateProfile(@RequestParam String name, @RequestParam String gender, @RequestParam String email,
			@RequestParam String mobile, @RequestParam String address, Principal principal,Model model) {
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);
		
		
		String email1 = principal.getName();

		User user = userRepositiory.findByUEmail(email1);
		user.setuName(name);
		user.setuGender(gender);
		user.setuEmail(email);
		user.setuContactNumber(mobile);
		user.setuAddress(address);

		// Save the updated user object
		userRepositiory.save(user); // Update user data in DB

		return "redirect:/user/profile"; // Redirect to profile page to view updated info
	}

}

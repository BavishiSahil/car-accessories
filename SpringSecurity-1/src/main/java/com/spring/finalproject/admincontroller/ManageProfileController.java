package com.spring.finalproject.admincontroller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/admin")
public class ManageProfileController {

	@Autowired
	private UserRepositiory userRepositiory;

	@GetMapping("/manageprofile")
	public String adminProfile(Principal principal, Model model) {
		String email = principal.getName();

		User user = userRepositiory.findByUEmail(email);

		model.addAttribute("users", user);

		model.addAttribute("pageType", "profile");
		return "adminpages/adminprofile";
	}

	@GetMapping("/edit")
	public String showEditForm(Model model, Principal principal) {
		String email = principal.getName();

		User user = userRepositiory.findByUEmail(email);

		model.addAttribute("users", user);

		model.addAttribute("pageType", "admincss/editadminprofile");

		return "adminpages/editadminprofile"; // This is the Thymeleaf template for editing the profile
	}

	@PostMapping("/update")
	public String updateProfile(@RequestParam String name, @RequestParam String gender, @RequestParam String email,
			@RequestParam String mobile, @RequestParam String address, Principal principal) {
		String email1 = principal.getName();

		User user = userRepositiory.findByUEmail(email1);
		user.setuName(name);
		user.setuGender(gender);
		user.setuEmail(email);
		user.setuContactNumber(mobile);
		user.setuAddress(address);

		// Save the updated user object
		userRepositiory.save(user); // Update user data in DB

		return "redirect:/admin/manageprofile"; // Redirect to profile page to view updated info
	}
}

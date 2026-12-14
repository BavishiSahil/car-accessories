package com.spring.finalproject.usercontroller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/user")
public class ResetpasswordController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@GetMapping("/changepassword")
	public String resetPassword(Principal principal, Model model) {
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		String email = principal.getName();

		User user = userRepositiory.findByUEmail(email);

		model.addAttribute("user", user);
		model.addAttribute("pageType", "usercss/changepassword");
		return "userpages/changepassword";
	}

	@PostMapping("/changepasswordprocess")
	public String Reset_password(Principal principal, @RequestParam("currentPassword") String currentPassword,
			@RequestParam("newPassword") String newPassword, @RequestParam("confirmPassword") String confirmPassword,
			Model model, RedirectAttributes redirectAttributes) {
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		String email = principal.getName();

		User user = userRepositiory.findByUEmail(email);

		if (user == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "User not found!");
			return "redirect:/user/changepassword";
		}

		String storedEncodedPassword = user.getuPassword();
		

		if (!passwordEncoder.matches(currentPassword, storedEncodedPassword)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Current password is incorrect!");
			return "redirect:/user/changepassword";
		}

		if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Password fields cannot be empty!");
			return "redirect:/user/changepassword";
		}

		if (!newPassword.equals(confirmPassword)) {
			redirectAttributes.addFlashAttribute("errorMessage", "New passwords do not match!");
			return "redirect:/user/changepassword";
		}

		user.setuPassword(passwordEncoder.encode(newPassword));
		userRepositiory.save(user);

		System.out.println("Password updated successfully!");

		return "redirect:/login?successMsg=Your Password has been updated successfully!";
	}

}

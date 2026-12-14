package com.spring.finalproject.admincontroller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.finalproject.entity.Role;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.RoleRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/admin")
public class ManageAdmin {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	private RoleRepositiory roleRepositiory;

	@GetMapping("/showadmin")
	public String showAllAdmin(Model model) {

		List<User> usersByRole = userRepositiory.findUsersByRole(1);

		model.addAttribute("allAdmin", usersByRole);

		return "adminpages/showadmin";
	}

	@GetMapping("/registeradmin")
	public String register(Model model) {
		model.addAttribute("pageType", "registration");
		return "adminpages/registeradmin";
	}

	@PostMapping("/registerprocess")
	public String registerProcess(@ModelAttribute("User") User user, Model model) {
		model.addAttribute("pageType", "login");
		Role role = roleRepositiory.findByRId(1);
		user.setRole(role);
		user.setuPassword(passwordEncoder.encode(user.getuPassword()));
		user.setuRegistrationDate(LocalDateTime.now());
		userRepositiory.save(user);
		return "redirect:/admin/";
	}

	// Delete admin by userId
	@GetMapping("/removeadmin/{userId}")
	public String deleteAdmin(@PathVariable String userId, Model model, RedirectAttributes redirectAttributes) {

		int uId = Integer.parseInt(userId);

		List<User> totalAdmin = userRepositiory.findUsersByRole(1);

		// Find user by id
		User user = userRepositiory.findByUId(uId);

		if (user == null) {
			redirectAttributes.addFlashAttribute("errorMsg", "Admin not found!");
		} else if (totalAdmin.size() <= 1) {
			redirectAttributes.addFlashAttribute("errorMsg", "Only one admin is present. Deletion not allowed.");
		} else {
			try {
				userRepositiory.delete(user);
				redirectAttributes.addFlashAttribute("successMsg", "Admin deleted successfully!");
			} catch (Exception e) {
				redirectAttributes.addFlashAttribute("errorMsg", "An error occurred while deleting the admin.");
				System.out.println(e);
			}
		}

		return "redirect:/admin/showadmin";
	}
}

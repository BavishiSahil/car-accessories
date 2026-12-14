package com.spring.finalproject.usercontroller;

import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.emailsender.EmailsSenderService;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

@Controller
public class ForgetPasswordController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	PasswordEncoder passwordEncoder;

	private EmailsSenderService emailsSenderService;
	
	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	public ForgetPasswordController(EmailsSenderService emailsSenderService) {
		this.emailsSenderService = emailsSenderService;
	}

	@GetMapping("/forgetpassword")
	public String showEmailPage(Model model) {
		
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);
		
		return "userpages/forgetpassword";
	}

	// Forget Password with OTP
	@PostMapping("/forgetpasswordprocess")
	public String Forget_password(@RequestParam("f_email") String Email, HttpSession session, Model model) {
		System.out.println("Received email: " + Email);
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		// Fetch the user from the database
		User user = userRepositiory.findByUEmail(Email);

		// If user is null, redirect to forget password page
		if (user == null) {
			System.out.println("User not found for email: " + Email);
			model.addAttribute("errorMessage", "Email address not found. Please try again.");
			return "userpages/forgetpassword";
		}

		// If user is not null, check if the email matches
		if (user.getuEmail() != null && user.getuEmail().equals(Email)) {
			System.out.println("Email matches: " + Email);
			// Add logic here if OTP needs to be generated and sent
			// Example:
			Random rnd = new Random();
			int otp = rnd.nextInt(999999);
			session.setAttribute("Otp", otp);
			String message = "Forget Password";
			String content = "Your One Time Password Is: " + otp;
			try {
			    emailsSenderService.sendEmail(Email, message, content);
			} catch (MessagingException e) {
			    e.printStackTrace(); // Print error details
			    System.err.println("Error sending email: " + e.getMessage());
			}
			model.addAttribute("Otp", otp);
			model.addAttribute("email", user.getuEmail());
			return "userpages/forgetotppage"; // Redirects to the OTP page
		} else {
			System.out.println("Email does not match for user: " + user.getuEmail());
			model.addAttribute("errorMessage", "Email address mismatch. Please try again.");
			return "userpages/forgetpassword";
		}
	}

	// Verify OTP
	@PostMapping("/verifyotp")
	public String Verification(@RequestParam("otp") String otp, @RequestParam("tmp_email") String email,
			HttpSession session, Model model) {
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);
		
		int stringOpt = Integer.parseInt(otp);
		int sessionOtp = (int) session.getAttribute("Otp");
		if (stringOpt == sessionOtp) {
			System.out.println("Verification Complete....!");
			model.addAttribute("email", email);
			session.removeAttribute("Otp");

			return "userpages/resetpassword";
		}
		model.addAttribute("email", email);
		model.addAttribute("errorMessage", "Invalid OTP. Please try again.");
		return "userpages/forgetotppage";
	}

	// Reset Password
	@PostMapping("/resetpassword")
	public String Reset_password(@RequestParam("reset_email") String Email,
			@RequestParam("new_password") String newPassword, @RequestParam("confirm_password") String confirmPassword,
			Model model) {
		
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);
		
		User user = userRepositiory.findByUEmail(Email);
		System.out.println(user.getuEmail());
		
		if (newPassword.equals(confirmPassword)) 
		{
			user.setuPassword(passwordEncoder.encode(newPassword));
			userRepositiory.save(user);
			System.out.println("Password Update Successfully....!");
			
		} else if (newPassword.isEmpty() || confirmPassword.isEmpty()) 
		{
			model.addAttribute("email", Email);
			model.addAttribute("errorMessage", "Both Password Cant Matches...");
			return "userpages/resetpassword";
			
		}else if (!newPassword.equals(confirmPassword))
		{
			model.addAttribute("email", Email);
			model.addAttribute("errorMessage", "Both Password Cant Matches...");
			return "userpages/resetpassword";
		}
		
		return "redirect:/login?errorMsg=Your Password Update Successfully..."; // Redirects to the login page after submission
	}
	
	
	
	

}
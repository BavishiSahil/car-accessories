package com.spring.finalproject.usercontroller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Rating_Feedback;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ReviewRepositiory;
import com.spring.finalproject.repositiory.UserRepositiory;

@Controller
@RequestMapping("/user")
public class ReviewController {

	@Autowired
	private UserRepositiory userRepositiory;
	
	@Autowired
	private ReviewRepositiory reviewRepositiory;
	
	@Autowired
	private ProductRepository productRepository;

	@GetMapping("/leavereview/{userid}/{productid}")
	public String showReviewPage(@PathVariable("userid") String uid,@PathVariable("productid") String pid, Model model) {
		model.addAttribute("pageType", "usercss/review");
		int userId = Integer.parseInt(uid);
		System.out.println(userId);
		User user = userRepositiory.findByUId(userId);
		model.addAttribute("user", user);
		model.addAttribute("pId", pid);
		return "userpages/review";
	}
	
	@PostMapping("/submitreview")
	public String submitReview(Principal principal,@RequestParam int rating,@RequestParam String feedbackContent,@RequestParam String pId) {
		String email = principal.getName();
		User user = userRepositiory.findByUEmail(email);
		int proId = Integer.parseInt(pId);
		Optional<Product> product = productRepository.findByPId(proId);
		
		Rating_Feedback rating_Feedback = new Rating_Feedback();
		rating_Feedback.setDateTime(LocalDateTime.now());
		rating_Feedback.setRate(rating);
		rating_Feedback.setProduct(product.get());
		rating_Feedback.setFeedbackContent(feedbackContent);
		rating_Feedback.setUser(user);
		
		reviewRepositiory.save(rating_Feedback);
		
		return "redirect:/user/showuserorders";
	}
	

}

package com.spring.finalproject.admincontroller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Rating_Feedback;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ReviewRepositiory;

@Controller
@RequestMapping("/admin")
public class ManageReview {

	@Autowired
	private ReviewRepositiory reviewRepositiory;

	@Autowired
	private ProductRepository productRepository;

	@GetMapping("/managereviews")
	public String manageReview(Model model) {

		List<Rating_Feedback> reviews = reviewRepositiory.findAll();

		// Group by product and calculate average rating
		Map<Product, Double> productAvgRating = reviews.stream()
				.collect(Collectors.groupingBy(Rating_Feedback::getProduct, Collectors.averagingDouble(Rating_Feedback::getRate)));

		model.addAttribute("productRatings", productAvgRating);

		return "adminpages/managereview";
	}

	@PostMapping("/showProductFeedback/{pid}")
	public String showProductReview(@PathVariable String pid, Model model) {

		int pId = Integer.parseInt(pid);

		Optional<Product> product = productRepository.findByPId(pId);

		List<Rating_Feedback> reviews = reviewRepositiory.findByProduct(product.get());

		// ✅ Calculate the average rating
		double avgRating = reviews.stream().mapToInt(Rating_Feedback::getRate).average().orElse(0.0);

		model.addAttribute("reviews", reviews);
		model.addAttribute("avgRating", avgRating);

		return "adminpages/showproductreview";
	}
	
	
	@PostMapping("/deletereview/{rfid}")
	public String deleteReview(@PathVariable String rfid) {
		
		int rfId = Integer.parseInt(rfid);
		
		reviewRepositiory.deleteById(rfId);
		
		return "redirect:/admin/managereviews";
	}

}

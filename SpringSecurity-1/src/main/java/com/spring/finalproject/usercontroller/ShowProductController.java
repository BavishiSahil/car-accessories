package com.spring.finalproject.usercontroller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.Rating_Feedback;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ReviewRepositiory;

@Controller
@RequestMapping("/user")
public class ShowProductController {

	@Autowired
	ProductRepository productRepo;

	@Autowired
	private ReviewRepositiory reviewRepositiory;
	
	@Autowired
	private ProductCategoryRepositiory productCatRepo;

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

}

package com.spring.finalproject.usercontroller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;

@Controller
@RequestMapping("/user")
public class ProductSearchController {

	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	ProductCategoryRepositiory productCategoryRepositiory;

	@GetMapping("/search")
	public ResponseEntity<List<Product>> searchProducts(@RequestParam String query) {
		List<Product> products = productRepository.findByPNameContainingIgnoreCase(query);
		return ResponseEntity.ok(products);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Product> getProductById(@PathVariable int id) {
		return productRepository.findByPId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/product/{id}")
	public String getProductPage(@PathVariable int id, Model model) {
		
		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);
		
		Optional<Product> product = productRepository.findByPId(id);
		model.addAttribute("pageType", "cart");
		if (product != null) {
			model.addAttribute("products", product.get());
			System.out.println(product.get().getpName());
			return "userpages/shop";
		}
		return "";
	}
}

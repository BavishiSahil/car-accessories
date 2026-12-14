package com.spring.finalproject.admincontroller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.Product_stock;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ProductStockRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class ManageStockController {

	@Autowired
	private ProductRepository productRepo;

	@Autowired
	private ProductCategoryRepositiory productCatRepo;

	@Autowired
	private ProductStockRepository productStockRepo;

	@GetMapping("/managestock")
	public String adminStock(HttpSession session, Model model) {

		model.addAttribute("pageType", "manageStock");

		List<Product> allProducts = productRepo.findAll();
		model.addAttribute("products", allProducts);

//		List<Product_stock> allProductStock = productStockRepo.findAll();
//		model.addAttribute("product_stock", allProductStock);

//		List<Product_category> categories = productCatRepo.findAll();
//		model.addAttribute("categories", categories);

		return "adminpages/adminstock";
	}

	@GetMapping("/adminmanagestock/{id}")
	public String manageStock(@PathVariable("id") String pId, HttpSession session, Model model) {
		model.addAttribute("pageType", "manageStock");

		int id = Integer.parseInt(pId);

		System.out.println(id);

//		List<Product> allProducts = productRepo.findAll();
//		model.addAttribute("products", allProducts);

		Optional<Product> product = productRepo.findByPId(id);
		model.addAttribute("selectedproduct", product);

		List<Product_stock> byProduct = productStockRepo.findByProduct(product.get());
		model.addAttribute("products", byProduct);

//		List<Product_stock> allProductStock = productStockRepo.findAll();
//		model.addAttribute("product_stock", allProductStock);

//		List<Product_category> categories = productCatRepo.findAll();
//		model.addAttribute("categories", categories);

		return "adminpages/managestock";
	}

	@PostMapping("/savestock")
	public String saveStock(@RequestParam("productId") int productId, // Assuming we now use the product ID to identify
																		// the product
			@RequestParam("productQuantity") int productQuantity, @RequestParam("productPrice") float productPrice,
			Model model) {

		// Find the product by its ID
		Optional<Product> product = productRepo.findByPId(productId);

		if (product == null) {
			// Handle the case where the product is not found
			model.addAttribute("error", "Product not found.");
			return "managestock"; // Redirect or display an error view
		}

		product.get().setTotalQty(productQuantity + product.get().getTotalQty());
		productRepo.save(product.get());

		// Create a new Product_stock entry
		Product_stock stock = new Product_stock();
		stock.setPsPrice(productPrice); // Set the price for this stock
		stock.setPsQty(productQuantity); // Set the quantity for this stock
		stock.setProduct(product.get()); // Link this stock to the product

		// Add the stock to the product's stock list (not necessary for saving, but
		// keeps the list updated)
		product.get().getpStock().add(stock);

		// Save the stock (the product will be saved too due to cascading)
		productRepo.save(product.get()); // This will save both the product and the associated stock due to cascading

		// Optionally, update the model with all products and categories
		List<Product> allProducts = productRepo.findAll();
		model.addAttribute("products", allProducts);

		List<Product_category> categories = productCatRepo.findAll();
		model.addAttribute("categories", categories);

		return "redirect:/admin/managestock"; // Redirect or display the updated stock management page
	}

	@GetMapping("/deletestock/{stockId}")
	public String removeStock(@PathVariable("stockId") int stockId, Model model) {

		model.addAttribute("pageType", "updatestock");

		// Fetch the stock by ID
		Optional<Product_stock> optionalStock = productStockRepo.findById(stockId);

		if (optionalStock.isPresent()) {
			Product_stock stock = optionalStock.get();
			Product product = stock.getProduct();

			int totalQty = product.getTotalQty();
			int stockQty = stock.getPsQty();
			product.setTotalQty(totalQty - stockQty);
			productRepo.save(product);
//			if (product.getpStock().size() > 1) {
//				// Remove the stock from the product's list
//				product.getpStock().remove(stock);
//				productRepo.save(product); // Save changes to the product
//
//				// Delete the stock from the repository
//				productStockRepo.deleteById(stockId);
//			} else {
//				// Redirect with an error message if it's the only stock
//				model.addAttribute("error", "Cannot delete the last stock of a product.");
//			}
			product.getpStock().remove(stock);
			productRepo.save(product);
			productStockRepo.deleteById(stockId);
		} else {
			model.addAttribute("error", "Stock not found.");
		}

		// Update the model with all products and categories
		List<Product> allProducts = productRepo.findAll();
		model.addAttribute("products", allProducts);

		List<Product_category> categories = productCatRepo.findAll();
		model.addAttribute("categories", categories);

		return "redirect:/admin/managestock";
	}

	@GetMapping("/editstock/{id}")
	public String editStockForm(@PathVariable("id") int stockId, Model model) {

		model.addAttribute("pageType", "updatestock");
		
		// Fetch the stock details by ID
		Optional<Product_stock> optionalStock = productStockRepo.findById(stockId);

		if (optionalStock.isPresent()) {
			Product_stock stock = optionalStock.get();
			// Add stock details to the model
			model.addAttribute("stock", stock);

			// Add product name and category if needed
			Product product = stock.getProduct();
			model.addAttribute("productName", product.getpName());

		} else {
			model.addAttribute("error", "Stock not found.");
		}

		return "adminpages/updatestock"; // Return the name of the edit form view
	}

	@PostMapping("/updatestock")
	public String updateStock(@RequestParam("stockId") int stockId, @RequestParam("quantity") int quantity,
			@RequestParam("price") float price, Model model) {

		model.addAttribute("pageType", "updatestock");

		// Fetch the stock by ID
		Optional<Product_stock> optionalStock = productStockRepo.findById(stockId);

		if (optionalStock.isPresent()) {
			Product_stock stock = optionalStock.get();
			Product product = stock.getProduct();

			int totalQty = product.getTotalQty();
			int stockQty = stock.getPsQty();
			product.setTotalQty(totalQty - stockQty + quantity);

			productRepo.save(product);

			// Update stock details
			stock.setPsQty(quantity);
			stock.setPsPrice(price);

			// Save updated stock
			productStockRepo.save(stock);
		} else {
			model.addAttribute("error", "Stock not found.");
		}

		return "redirect:/admin/managestock"; // Redirect to the manage stock page
	}

}

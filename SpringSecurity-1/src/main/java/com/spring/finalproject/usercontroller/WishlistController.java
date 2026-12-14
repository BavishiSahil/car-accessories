package com.spring.finalproject.usercontroller;

import java.security.Principal;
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
import com.spring.finalproject.entity.User;
import com.spring.finalproject.entity.Wishlist;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.UserRepositiory;
import com.spring.finalproject.repositiory.WishlistRepositiory;

@Controller
@RequestMapping("/user")
public class WishlistController {

	@Autowired
	private UserRepositiory userRepositiory;

	@Autowired
	private ProductRepository productRepositiory;

	@Autowired
	private WishlistRepositiory wishlistRepositiory;

	@Autowired
	private ProductCategoryRepositiory productCategoryRepositiory;

	@GetMapping("/wishlist/{pid}")
	public String addProductToWishlist(Principal principal, @PathVariable("pid") String npId, Model model) {
		System.out.println("Product id: " + npId);

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		int productId = Integer.parseInt(npId);
		User user = null;

		try {
			// Get the currently logged-in user's email
			String email = principal.getName();

			// Fetch the user
			user = userRepositiory.findByUEmail(email);

			if (user == null) {
				throw new RuntimeException("User not found");
			}

			System.out.println("User Id: " + user.getuId());

			// Fetch the product
			Product product = productRepositiory.findById(productId)
					.orElseThrow(() -> new RuntimeException("Product not found"));

			System.out.println(product.getpName());

			// Check if the product is already in the user's wishlist
			Optional<Wishlist> existingWishlistItem = wishlistRepositiory.findByUserAndProduct(user, product);

			if (existingWishlistItem.isPresent()) {
				System.out.println("Product is already in the wishlist. Not adding again.");
				model.addAttribute("errorMsg", "Product is already in your wishlist.");
				return "redirect:/user/wishlists";
			} else {
				// Add product to wishlist
				Wishlist wishlist = new Wishlist();
				wishlist.setProduct(product);
				wishlist.setUser(user);
				wishlistRepositiory.save(wishlist);
				model.addAttribute("successMsg", "Product is already in your wishlist.");
				System.out.println("Product added to wishlist");
			}

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}

		// Fetch the updated wishlist for the user
		List<Wishlist> byUser = wishlistRepositiory.findByUser(user);
		model.addAttribute("userwishlists", byUser);
		model.addAttribute("pageType", "wishlist");

		// Redirect to the wishlist page
		return "redirect:/user/wishlists";
	}

	@GetMapping("/wishlists")
	public String wishlistView(Principal principal, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		String email = principal.getName();

		// Fetch user
		User user = userRepositiory.findByUEmail(email);

		if (user == null) {
			throw new RuntimeException();
		}

		System.out.println("User Id show" + user.getuId());

		List<Wishlist> userwishlist = wishlistRepositiory.findByUser(user);

		if (userwishlist.size() > 0) {
			model.addAttribute("pageType", "wishlist");

			model.addAttribute("userwishlists", userwishlist);
		}
		return "userpages/wishlist";
	}

	@GetMapping("/removewishlist/{id}")
	public String getMethodName(@PathVariable("id") String id, Model model) {

		Boolean isBoolean = new Boolean(true);
		List<Product_category> allCategoriees = productCategoryRepositiory.findByIsActive(isBoolean);
		model.addAttribute("allCategoriees", allCategoriees);

		int wId = Integer.parseInt(id);
		wishlistRepositiory.deleteById(wId);
		model.addAttribute("pageType", "wishlist");
		List<Wishlist> byUser = wishlistRepositiory.findAll();
		model.addAttribute("userwishlists", byUser);
		return "redirect:/user/wishlists";
	}

}

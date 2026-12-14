package com.spring.finalproject.admincontroller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.spring.finalproject.entity.Image;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.entity.Product_feature;
import com.spring.finalproject.entity.Product_stock;
import com.spring.finalproject.entity.Rating_Feedback;
import com.spring.finalproject.repositiory.CouponRepository;
import com.spring.finalproject.repositiory.ImageRepositiory;
import com.spring.finalproject.repositiory.ProductCategoryRepositiory;
import com.spring.finalproject.repositiory.ProductFeatureRepository;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.ReviewRepositiory;
import com.spring.finalproject.repositiory.WishlistRepositiory;

import jakarta.transaction.Transactional;

@Controller
@RequestMapping("/admin")
public class ManageProductController {

	@Autowired
	public ProductRepository productRepo;

	@Autowired
	public CouponRepository couponRepo;

	@Autowired
	private WishlistRepositiory wishlistRepositiory;

	@Autowired
	private ProductCategoryRepositiory productCatRepo;

	@Autowired
	private ProductFeatureRepository productFeatureRepo;
	
	@Autowired
	private ReviewRepositiory reviewRepositiory;

	@Autowired
	private ImageRepositiory imageRepository;

	@GetMapping("/manageproduct")
	public String manageProduct(Model model) {
		model.addAttribute("pageType", "manageproduct");
		List<Product> allProducts = productRepo.findAll();
		model.addAttribute("products", allProducts);
		return "adminpages/manageproduct";
	}

	@GetMapping("/addproduct")
	public String addProduct(Model model) {
		model.addAttribute("pageType", "addProduct");

		List<Product_category> allCategory = productCatRepo.findByIsActive(true);
		model.addAttribute("categories", allCategory);

		return "adminpages/addproduct";
	}

	@PostMapping("/addproductdetail")
	public String addProductDetails(@RequestParam("productName") String productName,
			@RequestParam("productDescription") String productDescription,
			@RequestParam("productCategory") String productCategory,
			@RequestParam("productPrices") List<Float> productPrices,
			@RequestParam("productStocks") List<Integer> productStocks,
			@RequestParam("featureNames") List<String> featureNames,
			@RequestParam("featureDescriptions") List<String> featureDescriptions,
			@RequestParam("imageDescription") List<String> imageDescriptions, // Multiple descriptions for each image
			@RequestParam("productImage") List<MultipartFile> productImages, // Multiple images
			@RequestParam(value = "isActive", required = false, defaultValue = "true") Boolean isActive, // Accept //
																											// isActive
			Model model) {

		model.addAttribute("pageType", "manageproduct");

		// Set default value if null
		if (isActive == null) {
			isActive = true; // Default inactive
		}

		// Create new product entity
		Product newProduct = new Product();
		newProduct.setpName(productName);
		newProduct.setpDescription(productDescription);
		newProduct.setIsActive(isActive); // Set status

		// Create and save the product category
		int cId = Integer.parseInt(productCategory);
		Optional<Product_category> category = productCatRepo.findById(cId);
		String category1 = category.get().getpCatDesc();
		category.get().setpCatDesc(category1);
		newProduct.setpCategory(category.get());

		// Create and save product stock (List of stocks)
		List<Product_stock> pStocks = new ArrayList<>();
		for (int i = 0; i < productPrices.size(); i++) {
			Product_stock pStock = new Product_stock();
			pStock.setPsPrice(productPrices.get(i)); // Correct parsing of float price
			pStock.setPsQty(productStocks.get(i)); // Quantity for this stock entry
			pStock.setProduct(newProduct); // Associate this stock with the product
			pStocks.add(pStock); // Add stock to the list
		}

		int totalQty = 0;
		for (Product_stock stock1 : pStocks) {
			totalQty += stock1.getPsQty();
		}

		newProduct.setTotalQty(totalQty);
		newProduct.setpStock(pStocks); // Set the stock list to the product

		// Process features
		List<Product_feature> features = new ArrayList<>();
		for (int i = 0; i < featureNames.size(); i++) {
			Product_feature feature = new Product_feature();
			feature.setfName(featureNames.get(i));
			feature.setfDescription(featureDescriptions.get(i));
			feature.setIs_active(true);
			features.add(feature);
		}
		newProduct.setpFeature(features);

		// Process multiple images
		final String UPLOAD_DIR = "src/main/resources/static/img/product/";
		File dir = new File(UPLOAD_DIR);
		if (!dir.exists()) {
			dir.mkdir();
		}
		List<Image> imageList = new ArrayList<>();
		for (int i = 0; i < productImages.size(); i++) {
			MultipartFile file = productImages.get(i);
			String imageName = file.getOriginalFilename();
			String imageDescription = imageDescriptions.get(i);

			try {
				Path targetLocation = Paths.get(UPLOAD_DIR + File.separator + imageName);
				Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.printStackTrace();
				return "error";
			}

			// Create an image entity for each uploaded image
			Image img = new Image();
			img.setiDescription(imageDescription); // Description for each image
			img.setiName(imageName);
			img.setiPath("/img/product/" + imageName); // Set the relative path or URL
			imageList.add(img);
		}
		newProduct.setpImage(imageList); // Set images to product
		
		newProduct.setListedDate(LocalDateTime.now());

		// Save the product with images and features
		productRepo.save(newProduct);

		return "redirect:/admin/manageproduct"; // or any other success view
	}

	@GetMapping("/updateproduct/{id}")
	public String updateProduct(@PathVariable("id") String pid, Model model) {
		model.addAttribute("pageType", "updateproduct");
		int oid = Integer.parseInt(pid);
		List<Product_category> allCategory = productCatRepo.findAll();
		model.addAttribute("categories", allCategory);
		Optional<Product> product1 = productRepo.findByPId(oid);
		Product product = product1.get();
		model.addAttribute("product", product);
		return "adminpages/updateproduct";
	}

	@GetMapping("/deleteproduct/{id}")
	public String deleteProduct(@PathVariable("id") String pid, Model model) {
		model.addAttribute("pageType", "manageproduct");
		int oid = Integer.parseInt(pid);
		productRepo.deleteById(oid);
		List<Product> allProducts = productRepo.findAll();
		model.addAttribute("products", allProducts);
		return "adminpages/manageproduct";
	}

	@PostMapping("/updatesuccess")
	
	public String updateProductProccess(@RequestParam("productId") String productId,
			@RequestParam("productName") String productName,
			@RequestParam("productDescription") String productDescription,
			@RequestParam("productCategory") String productCategory,
			@RequestParam("productPrices") List<Float> productPrices,
			@RequestParam("productStocks") List<Integer> productStocks,
			@RequestParam("featureNames") List<String> featureNames,
			@RequestParam("featureDescriptions") List<String> featureDescriptions,
			@RequestParam("imageDescriptions") List<String> imageDescriptions,
			@RequestParam(value = "isActive", required = false, defaultValue = "true") Boolean isActive,
			@RequestParam(value = "productImage", required = false) List<MultipartFile> productImages) {

		int pId = Integer.parseInt(productId);
		Optional<Product> productOpt = productRepo.findByPId(pId);

		if (!productOpt.isPresent()) {
			return "Product Not Found!";
		}

		Product product = productOpt.get();

		// Update product details
		product.setpName(productName);
		product.setpDescription(productDescription);
		product.setIsActive(isActive); // Set active/deactive status

		// Update Product Category
		int cId = Integer.parseInt(productCategory);
		Optional<Product_category> category = productCatRepo.findById(cId);
		category.ifPresent(product::setpCategory);

		// Handle Stock Updates
		List<Product_stock> existingStocks = product.getpStock() != null ? product.getpStock() : new ArrayList<>();
		int totalQty = 0;
		for (int i = 0; i < productPrices.size(); i++) {
			Product_stock pStock = (i < existingStocks.size()) ? existingStocks.get(i) : new Product_stock();
			pStock.setProduct(product);
			pStock.setPsPrice(productPrices.get(i));
			pStock.setPsQty(productStocks.get(i));
			totalQty += productStocks.get(i);

			if (i >= existingStocks.size()) {
				existingStocks.add(pStock);
			}
		}
		product.setTotalQty(totalQty);
		product.setpStock(existingStocks);

		// Handle Features
		List<Product_feature> updatedFeatures = new ArrayList<>();
		for (int i = 0; i < featureNames.size(); i++) {
			Product_feature feature = new Product_feature();
			feature.setfName(featureNames.get(i));
			feature.setfDescription(featureDescriptions.get(i));
			feature.setIs_active(true);
			updatedFeatures.add(feature);
		}
		product.setpFeature(updatedFeatures);

		// **1. Update Only Descriptions If No New Images Are Provided**
		List<Image> existingImages = product.getpImage() != null ? product.getpImage() : new ArrayList<>();

		if (productImages == null && imageDescriptions != null) {
			System.out.println("productImages is either NULL or EMPTY, but imageDescriptions is NOT NULL");
		}

		if (!imageDescriptions.isEmpty()) {
			System.out.println("Product Images is null ");
			for (int i = 0; i < existingImages.size(); i++) {
				if (i < imageDescriptions.size()) {
					System.out.println(imageDescriptions.get(i));
					existingImages.get(i).setiDescription(imageDescriptions.get(i));
				}
			}
			product.setpImage(existingImages);
			imageRepository.saveAll(existingImages); // 🔥 Ensure updates are persisted in DB
		}

		// **2. Handle Image Upload Only If New Images Are Provided**
		if (productImages != null && !productImages.isEmpty()) {
			final String UPLOAD_DIR = "src/main/resources/static/img/product/";
			File dir = new File(UPLOAD_DIR);
			if (!dir.exists()) {
				dir.mkdirs();
			}

			List<Image> newImages = new ArrayList<>();
			int j = existingImages.size();
			for (int i = 0; i < productImages.size(); i++) {
				MultipartFile file = productImages.get(i);
				if (file.isEmpty()) {
					continue; // Skip empty files
				}

				String imageName = file.getOriginalFilename();
				try {
					Path targetLocation = Paths.get(UPLOAD_DIR + File.separator + imageName);
					Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException e) {
					e.printStackTrace();
					return "File Upload Error";
				}

				Image existingImage = null;

				for (Image img : existingImages) {
					if (img.getiName().equals(imageName)) {
						existingImage = img;
						break; // Stop looping once the match is found
					}
				}

				if (existingImage == null) {
					Image img = new Image();
					img.setiName(imageName);
					img.setiPath("/img/product/" + imageName);

					// **Fix: Assign a new description only if it exists in the list**
					if (i < j) {
						img.setiDescription(imageDescriptions.get(j));
						j++;
					} else {
						img.setiDescription("gfvvhbvbgv");
						// Default description
					}

					List<Product> productList = new ArrayList<>();
					productList.add(product);
					img.setProduct(productList);

					newImages.add(img);
				} else {
					// **Fix: Prevent overwriting descriptions for existing images**
					if (i < imageDescriptions.size()
							&& (existingImage.getiDescription() == null || existingImage.getiDescription().isEmpty())) {
						existingImage.setiDescription(imageDescriptions.get(i));
					}
					imageRepository.save(existingImage); // ✅ Save single image update
				}
			}

			existingImages.addAll(newImages);
			product.setpImage(existingImages);
			imageRepository.saveAll(newImages); // ✅ Save new images in DB
		}

		productRepo.save(product);
		return "redirect:/admin/manageproduct";
	}

	@GetMapping("/productdetails/{id}")
	public String showProductdetails(@PathVariable("id") int pid, Model model) {
		model.addAttribute("pageType", "showproductdetails");
		Optional<Product> product = productRepo.findByPId(pid);
		List<Rating_Feedback> productallrf = Optional.ofNullable(reviewRepositiory.findByProduct(product.get()))
				.orElse(Collections.emptyList());

		model.addAttribute("productallrfs", productallrf);
		model.addAttribute("product", product);
		return "adminpages/showproductdetails";
	}

	@Transactional
	@PostMapping("/deleteFeature")
	public ResponseEntity<String> deleteFeature(@RequestParam("featureId") Integer featureId) {
		try {
			if (featureId == null) {
				return ResponseEntity.badRequest().body("Feature ID is required.");
			}

			Optional<Product_feature> feature = productFeatureRepo.findById(featureId);
			if (feature.isPresent()) {
				// Step 1: Remove feature associations
				productFeatureRepo.removeFeatureFromProducts(featureId);

				// Step 2: Delete feature
				productFeatureRepo.deleteFeatureById(featureId);

				return ResponseEntity.ok("Feature deleted successfully.");
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feature not found.");
			}
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error deleting feature: " + e.getMessage());
		}
	}

	@Transactional
	@DeleteMapping("/removeProductImage/{productId}/{imageId}")
	public ResponseEntity<String> removeProductImage(@PathVariable("productId") int productId,
			@PathVariable("imageId") int imageId) {
		try {
			Optional<Product> productOpt = productRepo.findById(productId);
			Optional<Image> imageOpt = imageRepository.findById(imageId);

			if (productOpt.isPresent() && imageOpt.isPresent()) {
				Product product = productOpt.get();
				Image image = imageOpt.get();

				// Remove the image from the product's image list
				product.getpImage().remove(image);

				// Save the updated product (without the removed image)
				productRepo.save(product);

				return ResponseEntity.ok("Image removed successfully.");
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product or Image not found.");
			}
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error removing image: " + e.getMessage());
		}
	}

}

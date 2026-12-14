package com.spring.finalproject.admincontroller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.finalproject.entity.Product_category;
import com.spring.finalproject.repositiory.CategoryRepository;

@Controller
@RequestMapping("/admin")
public class ManageCategoriesController {

	@Autowired
	private CategoryRepository categoryRepo;

	@GetMapping("/managecategory")
	public String manageCategory(Model model) {
		model.addAttribute("pageType", "managecategory");
		List<Product_category> categories = categoryRepo.findAll();
		model.addAttribute("categories", categories);
		return "adminpages/managecategories";
	}

	@PostMapping("/categoryprocess")
	public String categoryProcess(@ModelAttribute Product_category proCat, RedirectAttributes redirectAttributes) {
	    Optional<Product_category> existingCategory = categoryRepo.findByPCatDescIgnoreCase(proCat.getpCatDesc());

	    if (existingCategory.isPresent()) {
	        redirectAttributes.addFlashAttribute("errorMessage", "Category already exists!");
	        return "redirect:/admin/managecategory";
	    }

	    categoryRepo.save(proCat);
	    redirectAttributes.addFlashAttribute("successMessage", "Category added successfully!");
	    return "redirect:/admin/managecategory";
	}


	@GetMapping("/deletecategory/{id}")
	public String deleteCategory(@PathVariable("id") String id, Model model) {
		model.addAttribute("pageType", "managecategory");
		int nid = Integer.parseInt(id);
		categoryRepo.deleteById(nid);
		List<Product_category> categories = categoryRepo.findAll();
		model.addAttribute("categories", categories);
		return "redirect:/admin/managecategory";
	}

	@GetMapping("/selectcategory/{categoryId}")
	public String selectCategoryUpdate(@PathVariable String categoryId, Model model) {
		model.addAttribute("pageType", "updatecategory");
		int nid = Integer.parseInt(categoryId);
		Product_category categories = categoryRepo.findByPCatId(nid);
		model.addAttribute("categories", categories);
		return "adminpages/updatecategory"; // Thymeleaf template
	}

	// Update the Category (POST Request)
	@PostMapping("/updatecategory/{categoryId}")
	public String updateCategory(@PathVariable String categoryId, @ModelAttribute Product_category proCat,
			Model model) {
		model.addAttribute("pageType", "managecategory");
		// Update the category in the database
		int nid = Integer.parseInt(categoryId);
		Product_category categories = categoryRepo.findByPCatId(nid);
		categories.setpCatDesc(proCat.getpCatDesc());
		categories.setIsActive(proCat.getIsActive());

		categoryRepo.save(categories);
		model.addAttribute("categories", categoryRepo.findAll());
		return "adminpages/managecategories"; // Redirect to categories list page
	}

}

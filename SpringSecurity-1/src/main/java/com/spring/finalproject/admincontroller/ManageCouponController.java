package com.spring.finalproject.admincontroller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.finalproject.entity.Coupons;
import com.spring.finalproject.repositiory.CouponRepository;

@Controller
@RequestMapping("/admin")
public class ManageCouponController {
	
	@Autowired
	private CouponRepository couponRepo;
	
	@GetMapping("/managecoupons")
	public String manageCoupons(Model model) {
		model.addAttribute("pageType","managecoupon");
		List<Coupons> coupons1 = couponRepo.findAll();
		model.addAttribute("coupons",coupons1);
		return "adminpages/managecoupons";
	}
	
	@PostMapping("/addcoupon")
	public String addCoupon(@ModelAttribute Coupons coupons,Model model) {
		model.addAttribute("pageType","managecoupon");
		couponRepo.save(coupons);
		List<Coupons> coupons2 = couponRepo.findAll();
		model.addAttribute("coupons",coupons2);
		return "adminpages/managecoupons";
	}
	
	// Mapping for deleting the offer by couponId
    @PostMapping("/deletecoupon")
    public String deleteCoupon(@RequestParam("deleteCouponId") String couponId,Model model) {
    	model.addAttribute("pageType","managecoupon");
    	int id = Integer.parseInt(couponId);
    	couponRepo.deleteById(id);
        // Redirect to the offers list or another page
        List<Coupons> coupons3 = couponRepo.findAll();
		model.addAttribute("coupons",coupons3);
		return "adminpages/managecoupons"; 
    }
    
    @GetMapping("/updatecoupon")
    public String editOffer(@RequestParam("editCouponId") String couponId, Model model) {
    	model.addAttribute("pageType","managecoupon");
    	int id = Integer.parseInt(couponId);
        Coupons coupons = couponRepo.findBycId(id);
        model.addAttribute("coupons", coupons);  // Add coupon to the model
        return "adminpages/editcoupons";  // Return the page where the modal is defined
    }
    
    @PostMapping("/updatecoupondetails")
    public String editOfferSave(Model model,@RequestParam("tcId") String id,
            @RequestParam("cName") String cName, 
            @RequestParam("cStartDateTime") String cStartDateTime,
            @RequestParam("cEndDateTime") String cEndDateTime,
            @RequestParam("cDiscountRate") int cDiscountRate,
            @RequestParam("cMaxDiscount") int cMaxDiscount,
            @RequestParam("cMinAmount") Double cMinAmount,
            @RequestParam("cDescription") String cDescription) {
    	
    	model.addAttribute("pageType","managecoupon");
    	
    	// Update coupon logic (similar to previous example)
        LocalDateTime startDate = LocalDateTime.parse(cStartDateTime);
        LocalDateTime endDate = LocalDateTime.parse(cEndDateTime);
    	
    	int cId = Integer.parseInt(id);
    	Coupons coupons = couponRepo.findBycId(cId);
    	
    	coupons.setcName(cName);
    	coupons.setcDescription(cDescription);
    	coupons.setcDiscountRate(cDiscountRate);
    	coupons.setcStartDateTime(startDate);
    	coupons.setcEndDateTime(endDate);
    	coupons.setcMaxDiscount(cMaxDiscount);
    	coupons.setcMinAmount(cMinAmount);
    	
    	couponRepo.save(coupons);
    	
    	List<Coupons> coupons4 = couponRepo.findAll();
		model.addAttribute("coupons",coupons4);
    	
        return "adminpages/managecoupons";
    }
	
	

}

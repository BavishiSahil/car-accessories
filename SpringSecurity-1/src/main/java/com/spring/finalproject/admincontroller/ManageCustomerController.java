package com.spring.finalproject.admincontroller;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.UserRepositiory;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin")
public class ManageCustomerController {

	@Autowired
	private UserRepositiory userRepositiory;

	@GetMapping("/managecustomer")
	public String getMethodName(Model model) {
		model.addAttribute("pageType", "managecustomer");
		List<User> allUser = userRepositiory.findUsersByRole(0);
		model.addAttribute("customers", allUser);
		return "adminpages/managecustomer";
	}

	@GetMapping("/removecustomer/{id}")
	public String removeCustomer(@PathVariable("id") String id, Model model) {
		model.addAttribute("pageType", "managecustomer");
		int nId = Integer.parseInt(id);
		userRepositiory.deleteById(nId);
		List<User> allUser = userRepositiory.findUsersByRole(1);
		model.addAttribute("customers", allUser);
		return "adminpages/managecustomer";
	}

	@GetMapping("/exportUsers")
	public void exportUsersToPdf(HttpServletResponse response) throws IOException {
		List<User> users = userRepositiory.findUsersByRole(0);
		exportUserList(users, response);
	}

	public void exportUserList(List<User> users, HttpServletResponse response) throws IOException {
		Document document = new Document();
		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "attachment; filename=users.pdf");

		PdfWriter.getInstance(document, response.getOutputStream());
		document.open();

		Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
		Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
		Font normalFont = new Font(Font.HELVETICA, 12);

		Paragraph title = new Paragraph("User List", titleFont);
		title.setAlignment(Element.ALIGN_CENTER);
		document.add(title);
		document.add(new Paragraph("\n"));

		PdfPTable table = new PdfPTable(5);
		table.setWidthPercentage(100);
		table.setSpacingBefore(10);

		table.addCell(new Phrase("ID", headerFont));
		table.addCell(new Phrase("Name", headerFont));
		table.addCell(new Phrase("Email", headerFont));
		table.addCell(new Phrase("Contact", headerFont));
		table.addCell(new Phrase("Registration Date", headerFont));

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

		for (User user : users) {
			table.addCell(new Phrase(String.valueOf(user.getuId()), normalFont));
			table.addCell(new Phrase(user.getuName(), normalFont));
			table.addCell(new Phrase(user.getuEmail(), normalFont));
			table.addCell(new Phrase(user.getuContactNumber(), normalFont));
			table.addCell(new Phrase(user.getuRegistrationDate().format(formatter), normalFont));
		}

		document.add(table);
		document.close();
	}

	@GetMapping("/searchuserbydates")
	public String adminDashboard(Model model,
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam(value = "month", required = false) Integer month,
			@RequestParam(value = "year", required = false) Integer year, Principal principal) {

		model.addAttribute("pageType", "managecustomer");

		List<User> filteredUsers;

		if (date != null) {
			LocalDateTime dateTime = date.atStartOfDay();
			filteredUsers = userRepositiory.findUsersByRegistrationDate(dateTime);
		} else if (month != null && year != null) {
			filteredUsers = userRepositiory.findUsersByRegistrationMonth(month, year);
		} else {
			filteredUsers = userRepositiory.findAll();
		}

		// ✅ Filter only users with role "USER"
		filteredUsers = filteredUsers.stream().filter(user -> "USER".equals(user.getRole().getrName()))
				.collect(Collectors.toList());

		model.addAttribute("customers", filteredUsers);
		model.addAttribute("totalFilteredUsers", filteredUsers.size());

		return "adminpages/managecustomer";
	}

	@GetMapping("/search-users")
	public String searchUsersByDate(@RequestParam("startDate") String startDateStr,
			@RequestParam("endDate") String endDateStr, Model model, Principal principal) {

		model.addAttribute("pageType", "managecustomer");

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
		LocalDateTime startDate = LocalDateTime.parse(startDateStr + "T00:00", formatter);
		LocalDateTime endDate = LocalDateTime.parse(endDateStr + "T23:59", formatter);

		List<User> users = userRepositiory.findUsersByuRegistrationDateBetween(startDate, endDate);

		// ✅ Filter only users with role "USER"
		users = users.stream().filter(user -> "USER".equals(user.getRole().getrName())).collect(Collectors.toList());

		model.addAttribute("customers", users);
		model.addAttribute("startDate", startDateStr);
		model.addAttribute("endDate", endDateStr);

		return "adminpages/managecustomer";
	}

}

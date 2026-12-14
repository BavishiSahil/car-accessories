package com.spring.finalproject.admincontroller;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.spring.finalproject.entity.ManagePayment;
import com.spring.finalproject.entity.Order;
import com.spring.finalproject.entity.Product;
import com.spring.finalproject.entity.Product_stock;
import com.spring.finalproject.entity.User;
import com.spring.finalproject.repositiory.OrderRepositiory;
import com.spring.finalproject.repositiory.PaymentRepositiory;
import com.spring.finalproject.repositiory.ProductRepository;
import com.spring.finalproject.repositiory.UserRepositiory;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {

	@Autowired
	private final OrderRepositiory orderRepository;
	@Autowired
	private final PaymentRepositiory paymentRepository;
	@Autowired
	private final ProductRepository productRepository;
	@Autowired
	private final UserRepositiory userRepository;

	public ReportController(OrderRepositiory orderRepository, PaymentRepositiory paymentRepository,
			ProductRepository productRepository, UserRepositiory userRepository) {
		this.orderRepository = orderRepository;
		this.paymentRepository = paymentRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
	}

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	@GetMapping("/generatereports")
	public String showReportPage() {
		return "adminpages/report";
	}

	// --- ORDER REPORT PDF ---
	@GetMapping("/orders/pdf")
	public void generateOrderReportPdf(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws DocumentException, IOException {

		List<Order> orders = (startDate != null && endDate != null)
				? orderRepository.findByDateTimeBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59))
				: orderRepository.findAll();

		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "attachment; filename=orders_report.pdf");

		Document document = new Document(PageSize.A4);
		PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());

		// Attach the custom event for page numbering
		writer.setPageEvent(new FooterPageEvent());

		document.open();

		// ========== HEADER ==========
		PdfPTable headerTable = new PdfPTable(2);
		headerTable.setWidthPercentage(100);
		headerTable.setWidths(new int[] { 1, 4 });
		headerTable.setSpacingAfter(10f);

		try {
			InputStream is = getClass().getResourceAsStream("/static/img/logo/Companylogo.png");
			Image logo = null;
			if (is != null) {
				byte[] imageBytes = is.readAllBytes();
				logo = Image.getInstance(imageBytes);
				logo.scaleAbsolute(90, 90); // Larger logo for better visibility
			}

			PdfPCell logoCell = (logo != null) ? new PdfPCell(logo, false) : new PdfPCell(new Phrase("No Logo"));
			logoCell.setBorder(Rectangle.NO_BORDER);
			logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
			logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			logoCell.setPaddingLeft(10f);
			headerTable.addCell(logoCell);

			// Company Details
			com.lowagie.text.Font companyNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			com.lowagie.text.Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
			com.lowagie.text.Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); // For labels

			Phrase companyDetails = new Phrase();
			companyDetails.add(new Chunk("Shreeji Car Decor\n", companyNameFont)); // Bold & big
			companyDetails.add(new Chunk(
					"Shop No-5, Sai Residency, below Ashish Restaurant,\n"
							+ "Kailashdham Society, Mahavir Nagar Society,\n" + "Katargam, Surat, Gujarat 395004.\n\n",
					addressFont));
			companyDetails.add(new Chunk("Email: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("support@cardecor.com\n", addressFont)); // Normal Text
			companyDetails.add(new Chunk("Phone: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("+91 93747 26821", addressFont)); // Normal Text

			PdfPCell companyCell = new PdfPCell(companyDetails);
			companyCell.setBorder(Rectangle.NO_BORDER);
			companyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			companyCell.setPaddingLeft(10f);
			headerTable.addCell(companyCell);

			document.add(headerTable);
		} catch (Exception e) {
			e.printStackTrace();
		}

		document.add(new Paragraph("\n")); // Space after header

		// ========== TITLE ==========
		Paragraph title = new Paragraph("Order Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
		title.setAlignment(Element.ALIGN_CENTER);
		title.setSpacingAfter(10f);
		document.add(title);

		document.add(new Paragraph("\n"));
		// ========== TABLE ==========
		PdfPTable table = new PdfPTable(5);
		table.setWidthPercentage(100);
		table.setSpacingBefore(10f);
		table.setWidths(new float[] { 1.5f, 3f, 2f, 2.5f, 3f });

		// Table Headers
		com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
		PdfPCell[] headers = { new PdfPCell(new Phrase("Order ID", headerFont)),
				new PdfPCell(new Phrase("User", headerFont)), new PdfPCell(new Phrase("Total Price", headerFont)),
				new PdfPCell(new Phrase("Payment Status", headerFont)), new PdfPCell(new Phrase("Date", headerFont)) };

		for (PdfPCell header : headers) {
			header.setBackgroundColor(new Color(230, 230, 230));
			header.setHorizontalAlignment(Element.ALIGN_CENTER);
			header.setPadding(5);
			table.addCell(header);
		}

		// Table Data
		for (Order order : orders) {
			table.addCell(String.valueOf(order.getOrderId()));
			table.addCell(order.getUser().getuName());
			table.addCell(String.valueOf(order.getSubTotalPrice()));
			table.addCell(order.getManagePayment().getStatus());
			table.addCell(order.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		}

		document.add(table);

		// ========== FOOTER ==========
		document.add(new Paragraph("\n"));
		PdfPTable footerTable = new PdfPTable(1);
		footerTable.setWidthPercentage(100);

		PdfPCell footerCell = new PdfPCell(new Phrase(
				"Thank you for doing business with us!\nWebsite: support@cardecor.com | Contact: +91 93747 26821",
				FontFactory.getFont(FontFactory.HELVETICA, 10)));
		footerCell.setBorder(Rectangle.NO_BORDER);
		footerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		footerCell.setPaddingTop(10f);
		footerTable.addCell(footerCell);

		document.add(footerTable);
		document.close();
	}

	// ================== PAGE NUMBER EVENT ==================
	class FooterPageEvent extends PdfPageEventHelper {
		@Override
		public void onEndPage(PdfWriter writer, Document document) {
			PdfContentByte cb = writer.getDirectContent();
			ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
					new Phrase("Page " + writer.getPageNumber(), FontFactory.getFont(FontFactory.HELVETICA, 10)),
					document.right() - 30, document.bottom() - 20, 0);
		}
	}

	// --- PAYMENT REPORT PDF ---
	@GetMapping("/payments/pdf")
	public void generatePaymentReportPdf(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws DocumentException, IOException {

		List<ManagePayment> payments = (startDate != null && endDate != null)
				? paymentRepository.findByPaymentDateTimeBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59))
				: paymentRepository.findAll();

		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "attachment; filename=payments_report.pdf");

		Document document = new Document(PageSize.A4);
		PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());

		// Attach the custom event for page numbering
		writer.setPageEvent(new FooterPageEvent());

		document.open();

		// ========== HEADER ==========
		PdfPTable headerTable = new PdfPTable(2);
		headerTable.setWidthPercentage(100);
		headerTable.setWidths(new int[] { 1, 4 });
		headerTable.setSpacingAfter(10f);

		try {
			InputStream is = getClass().getResourceAsStream("/static/img/logo/Companylogo.png");
			Image logo = null;
			if (is != null) {
				byte[] imageBytes = is.readAllBytes();
				logo = Image.getInstance(imageBytes);
				logo.scaleAbsolute(90, 90); // Larger logo for better visibility
			}

			PdfPCell logoCell = (logo != null) ? new PdfPCell(logo, false) : new PdfPCell(new Phrase("No Logo"));
			logoCell.setBorder(Rectangle.NO_BORDER);
			logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
			logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			logoCell.setPaddingLeft(10f);
			headerTable.addCell(logoCell);

			// Company Details
			com.lowagie.text.Font companyNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			com.lowagie.text.Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
			com.lowagie.text.Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); // For labels

			Phrase companyDetails = new Phrase();
			companyDetails.add(new Chunk("Shreeji Car Decor\n", companyNameFont)); // Bold & big
			companyDetails.add(new Chunk(
					"Shop No-5, Sai Residency, below Ashish Restaurant,\n"
							+ "Kailashdham Society, Mahavir Nagar Society,\n" + "Katargam, Surat, Gujarat 395004.\n\n",
					addressFont));
			companyDetails.add(new Chunk("Email: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("support@cardecor.com\n", addressFont)); // Normal Text
			companyDetails.add(new Chunk("Phone: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("+91 93747 26821", addressFont)); // Normal Text

			PdfPCell companyCell = new PdfPCell(companyDetails);
			companyCell.setBorder(Rectangle.NO_BORDER);
			companyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			companyCell.setPaddingLeft(10f);
			headerTable.addCell(companyCell);

			document.add(headerTable);
		} catch (Exception e) {
			e.printStackTrace();
		}

		document.add(new Paragraph("\n")); // Space after header

		// ========== TITLE ==========
		Paragraph title = new Paragraph("Payment Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
		title.setAlignment(Element.ALIGN_CENTER);
		title.setSpacingAfter(10f);
		document.add(title);

		// ========== TABLE ==========
		PdfPTable table = new PdfPTable(5);
		table.setWidthPercentage(100);
		table.setSpacingBefore(10f);
		table.setWidths(new float[] { 2.5f, 2f, 3f, 2f, 3.5f }); // Adjusted column widths

		// Table Headers
		com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
		PdfPCell[] headers = { new PdfPCell(new Phrase("Payment ID", headerFont)),
				new PdfPCell(new Phrase("Order ID", headerFont)), new PdfPCell(new Phrase("User", headerFont)),
//				new PdfPCell(new Phrase("Amount", headerFont)), 
				new PdfPCell(new Phrase("Status", headerFont)), new PdfPCell(new Phrase("Payment Date", headerFont)) };

		for (PdfPCell header : headers) {
			header.setBackgroundColor(new Color(230, 230, 230));
			header.setHorizontalAlignment(Element.ALIGN_CENTER);
			header.setPadding(5);
			table.addCell(header);
		}

		// Table Data
		for (ManagePayment payment : payments) {
			table.addCell(createNoWrapCell(payment.getPaymentId())); // No wrap for Payment ID
			table.addCell(createNoWrapCell(
					payment.getOrder() != null ? String.valueOf(payment.getOrder().getOrderId()) : "N/A"));
			table.addCell(
					createWrappedCell(payment.getOrder() != null ? payment.getOrder().getUser().getuName() : "N/A"));
//			table.addCell(createNoWrapCell(String.valueOf(payment.getTotalAmount())));
			table.addCell(createNoWrapCell(payment.getStatus()));
			table.addCell(createWrappedCell(
					payment.getPaymentDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
		}

		document.add(table);

		// ========== FOOTER ==========
		document.add(new Paragraph("\n"));
		PdfPTable footerTable = new PdfPTable(1);
		footerTable.setWidthPercentage(100);

		PdfPCell footerCell = new PdfPCell(new Phrase(
				"Thank you for doing business with us!\nWebsite: support@cardecor.com | Contact: +91 93747 26821",
				FontFactory.getFont(FontFactory.HELVETICA, 10)));
		footerCell.setBorder(Rectangle.NO_BORDER);
		footerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		footerCell.setPaddingTop(10f);
		footerTable.addCell(footerCell);

		document.add(footerTable);
		document.close();
	}

	// Utility method to create no-wrap cells (for short data like Payment ID)
	private PdfPCell createNoWrapCell(String text) {
		PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA, 10)));
		cell.setNoWrap(true); // Prevent text from breaking into a new line
		return cell;
	}

	// Utility method to create wrapped cells (for longer text)
	private PdfPCell createWrappedCell(String text) {
		PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA, 10)));
		cell.setNoWrap(false); // Allow wrapping for longer text
		return cell;
	}

	// --- PRODUCT REPORT PDF ---
	@GetMapping("/products/pdf")
	public void generateProductReportPdf(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws DocumentException, IOException {

		List<Product> products = (startDate == null || endDate == null) ? productRepository.findAll()
				: productRepository.findPByListedDateBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));

		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "attachment; filename=product_report.pdf");

		Document document = new Document(PageSize.A4);
		PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());

		// Attach custom footer with page numbers
		writer.setPageEvent(new FooterPageEvent());

		document.open();

		// =================== HEADER ===================
		PdfPTable headerTable = new PdfPTable(2);
		headerTable.setWidthPercentage(100);
		headerTable.setWidths(new int[] { 1, 4 });
		headerTable.setSpacingAfter(10f);

		try {
			InputStream is = getClass().getResourceAsStream("/static/img/logo/Companylogo.png");
			Image logo = null;
			if (is != null) {
				byte[] imageBytes = is.readAllBytes();
				logo = Image.getInstance(imageBytes);
				logo.scaleAbsolute(90, 90);
			}

			PdfPCell logoCell = (logo != null) ? new PdfPCell(logo, false) : new PdfPCell(new Phrase("No Logo"));
			logoCell.setBorder(Rectangle.NO_BORDER);
			logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
			logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			logoCell.setPaddingLeft(10f);
			headerTable.addCell(logoCell);

			com.lowagie.text.Font companyNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			com.lowagie.text.Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

			Phrase companyDetails = new Phrase();
			companyDetails.add(new Chunk("Shreeji Car Decor\n", companyNameFont));
			companyDetails.add(new Chunk("Shop No-5, Sai Residency, below Ashish Restaurant,\n"
					+ "Kailashdham Society, Mahavir Nagar Society,\n" + "Katargam, Surat, Gujarat 395004.\n\n"
					+ "Email: support@cardecor.com\n" + "Phone: +91 93747 26821", addressFont));

			PdfPCell companyCell = new PdfPCell(companyDetails);
			companyCell.setBorder(Rectangle.NO_BORDER);
			companyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			companyCell.setPaddingLeft(10f);
			headerTable.addCell(companyCell);

			document.add(headerTable);
		} catch (Exception e) {
			e.printStackTrace();
		}

		document.add(new Paragraph("\n"));

		// =================== TITLE ===================
		Paragraph title = new Paragraph("Product Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
		title.setAlignment(Element.ALIGN_CENTER);
		title.setSpacingAfter(10f);
		document.add(title);

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		// =================== TABLE FOR PRODUCT DETAILS ===================
		for (Product product : products) {
			addProductDetails(document, product, formatter);
			document.add(new Paragraph(
					"\n----------------------------------------------------------------------------------------------------------------------------------\n"));
		}

		document.close();
	}

	private void addProductDetails(Document document, Product product, DateTimeFormatter formatter)
			throws DocumentException {
		// Create product details table
		PdfPTable productTable = new PdfPTable(2);
		productTable.setWidthPercentage(100);

		productTable.addCell(getStyledCell("Product ID:", true));
		productTable.addCell(getStyledCell(String.valueOf(product.getpId()), false));
		productTable.addCell(getStyledCell("Name:", true));
		productTable.addCell(getStyledCell(product.getpName(), false));
		productTable.addCell(getStyledCell("Listed Date:", true));
		productTable.addCell(getStyledCell(
				product.getListedDate() != null ? product.getListedDate().format(formatter) : "No Date", false));

		document.add(productTable);
		document.add(new Paragraph("\n"));

		// Create stock details table
		PdfPTable stockTable = new PdfPTable(3);
		stockTable.setWidthPercentage(100);
		stockTable.addCell(getStyledCell("Price", true));
		stockTable.addCell(getStyledCell("Stock Quantity", true));
		stockTable.addCell(getStyledCell("Availability", true));

		List<Product_stock> stocks = product.getpStock();
		if (stocks != null && !stocks.isEmpty()) {
			for (Product_stock stock : stocks) {
				stockTable.addCell(getStyledCell(String.valueOf(stock.getPsPrice()), false));
				stockTable.addCell(getStyledCell(String.valueOf(stock.getPsQty()), false));
				stockTable.addCell(getStyledCell(stock.getPsQty() > 0 ? "Available" : "Out of Stock", false));
			}
		} else {
			stockTable.addCell(getStyledCell("No Price Data", false));
			stockTable.addCell(getStyledCell("No Stock Data", false));
			stockTable.addCell(getStyledCell("Not Available", false));
		}

		document.add(stockTable);
	}

	// Helper method to create styled table cells
	private PdfPCell getStyledCell(String text, boolean isHeader) {
		com.lowagie.text.Font font = isHeader
				? com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 12)
				: com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 10);
		PdfPCell cell = new PdfPCell(new Phrase(text, font));
		cell.setPadding(5);
		if (isHeader) {
			cell.setBackgroundColor(Color.LIGHT_GRAY);
		}
		return cell;
	}

	// --- CUSTOMER REPORT PDF ---
	@GetMapping("/customers/pdf")
	public void generateCustomerReportPdf(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws DocumentException, IOException {

		List<User> users = (startDate == null || endDate == null) ? userRepository.findUsersByRole(0)
				: userRepository.findUsersByuRegistrationDateBetween(startDate.atStartOfDay(),
						endDate.atTime(23, 59, 59));

		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "attachment; filename=customers_report.pdf");

		Document document = new Document(PageSize.A4);
		PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());

		// Attach the custom event for footer page numbering
		writer.setPageEvent(new FooterPageEvent());

		document.open();

		// ========== HEADER ==========
		PdfPTable headerTable = new PdfPTable(2);
		headerTable.setWidthPercentage(100);
		headerTable.setWidths(new int[] { 1, 4 });
		headerTable.setSpacingAfter(10f);

		try {
			InputStream is = getClass().getResourceAsStream("/static/img/logo/Companylogo.png");
			Image logo = null;
			if (is != null) {
				byte[] imageBytes = is.readAllBytes();
				logo = Image.getInstance(imageBytes);
				logo.scaleAbsolute(90, 90); // Larger logo for better visibility
			}

			PdfPCell logoCell = (logo != null) ? new PdfPCell(logo, false) : new PdfPCell(new Phrase("No Logo"));
			logoCell.setBorder(Rectangle.NO_BORDER);
			logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
			logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			logoCell.setPaddingLeft(10f);
			headerTable.addCell(logoCell);

			// Company Details
			com.lowagie.text.Font companyNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			com.lowagie.text.Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
			com.lowagie.text.Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11); // For labels

			Phrase companyDetails = new Phrase();
			companyDetails.add(new Chunk("Shreeji Car Decor\n", companyNameFont)); // Bold & big
			companyDetails.add(new Chunk(
					"Shop No-5, Sai Residency, below Ashish Restaurant,\n"
							+ "Kailashdham Society, Mahavir Nagar Society,\n" + "Katargam, Surat, Gujarat 395004.\n\n",
					addressFont));
			companyDetails.add(new Chunk("Email: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("support@cardecor.com\n", addressFont)); // Normal Text
			companyDetails.add(new Chunk("Phone: ", boldFont)); // Bold Label
			companyDetails.add(new Chunk("+91 93747 26821", addressFont)); // Normal Text

			PdfPCell companyCell = new PdfPCell(companyDetails);
			companyCell.setBorder(Rectangle.NO_BORDER);
			companyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
			companyCell.setPaddingLeft(10f);
			headerTable.addCell(companyCell);

			document.add(headerTable);
		} catch (Exception e) {
			e.printStackTrace();
		}

		document.add(new Paragraph("\n")); // Space after header

		// ========== TITLE ==========
		Paragraph title = new Paragraph("Customer Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
		title.setAlignment(Element.ALIGN_CENTER);
		title.setSpacingAfter(10f);
		document.add(title);

		// ========== TABLE ==========
		PdfPTable table = new PdfPTable(4);
		table.setWidthPercentage(100);
		table.setSpacingBefore(10f);
		table.setWidths(new float[] { 1.5f, 3.5f, 4f, 3f });

		// Table Headers
		com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
		PdfPCell[] headers = { new PdfPCell(new Phrase("User ID", headerFont)),
				new PdfPCell(new Phrase("Name", headerFont)), new PdfPCell(new Phrase("Email", headerFont)),
				new PdfPCell(new Phrase("Registration Date", headerFont)) };

		for (PdfPCell header : headers) {
			header.setBackgroundColor(new Color(230, 230, 230));
			header.setHorizontalAlignment(Element.ALIGN_CENTER);
			header.setPadding(5);
			table.addCell(header);
		}

		// Table Data
		for (User user : users) {
			table.addCell(String.valueOf(user.getuId()));
			table.addCell(user.getuName());
			table.addCell(user.getuEmail());
			table.addCell(user.getuRegistrationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		}

		document.add(table);

		// ========== FOOTER ==========
		document.add(new Paragraph("\n"));
		PdfPTable footerTable = new PdfPTable(1);
		footerTable.setWidthPercentage(100);

		PdfPCell footerCell = new PdfPCell(new Phrase(
				"Thank you for trusting Shreeji Car Decor!\nWebsite:  support@cardecor.com | Contact: +91 93747 26821",
				FontFactory.getFont(FontFactory.HELVETICA, 10)));
		footerCell.setBorder(Rectangle.NO_BORDER);
		footerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		footerCell.setPaddingTop(10f);
		footerTable.addCell(footerCell);

		document.add(footerTable);
		document.close();
	}

	// --- EXCEL REPORT FOR ORDERS ---
	@GetMapping("/orders/excel")
	public void generateOrderReportExcel(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<Order> orders;
		if (startDate != null && endDate != null) {
			orders = orderRepository.findByDateTimeBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
		} else {
			orders = orderRepository.findAll();
		}

		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		response.setHeader("Content-Disposition", "attachment; filename=orders_report.xlsx");

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Orders");

		Row headerRow = sheet.createRow(0);
		headerRow.createCell(0).setCellValue("Order ID");
		headerRow.createCell(1).setCellValue("User");
		headerRow.createCell(2).setCellValue("Total Price");
		headerRow.createCell(3).setCellValue("Payment Status");
		headerRow.createCell(4).setCellValue("Date");

		int rowNum = 1;
		for (Order order : orders) {
			Row row = sheet.createRow(rowNum++);
			row.createCell(0).setCellValue(order.getOrderId());
			row.createCell(1).setCellValue(order.getUser().getuName());
			row.createCell(2).setCellValue(order.getSubTotalPrice().doubleValue());
			row.createCell(3).setCellValue(order.getManagePayment().getStatus());
			row.createCell(4)
					.setCellValue(order.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		}

		workbook.write(response.getOutputStream());
		workbook.close();
	}

	// --- EXCEL REPORT FOR PAYMENTS ---
	@GetMapping("/payments/excel")
	public void generatePaymentReportExcel(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<ManagePayment> payments;
		if (startDate != null && endDate != null) {
			payments = paymentRepository.findByPaymentDateTimeBetween(startDate.atStartOfDay(),
					endDate.atTime(23, 59, 59));
		} else {
			payments = paymentRepository.findAll();
		}

		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		response.setHeader("Content-Disposition", "attachment; filename=payments_report.xlsx");

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Payments");

		Row headerRow = sheet.createRow(0);
		headerRow.createCell(0).setCellValue("Payment ID");
		headerRow.createCell(1).setCellValue("Order ID");
		headerRow.createCell(2).setCellValue("User");
//		headerRow.createCell(3).setCellValue("Amount");
		headerRow.createCell(3).setCellValue("Status");
		headerRow.createCell(4).setCellValue("Payment Date");

		int rowNum = 1;
		for (ManagePayment payment : payments) {
			Row row = sheet.createRow(rowNum++);
			row.createCell(0).setCellValue(payment.getPaymentId());
			row.createCell(1)
					.setCellValue(payment.getOrder() != null ? String.valueOf(payment.getOrder().getOrderId()) : "N/A");
			row.createCell(2)
					.setCellValue(payment.getOrder() != null ? payment.getOrder().getUser().getuName() : "N/A");
//			row.createCell(3).setCellValue(payment.getTotalAmount());
			row.createCell(3).setCellValue(payment.getStatus());
			row.createCell(4).setCellValue(payment.getPaymentDateTime().format(DATE_FORMATTER));
		}

		workbook.write(response.getOutputStream());
		workbook.close();
	}

	// --- EXCEL REPORT FOR PRODUCTS ---
	@GetMapping("/products/excel")
	public void generateProductReportExcel(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<Product> products = (startDate == null || endDate == null) ? productRepository.findAll()
				: productRepository.findPByListedDateBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));

		response.setContentType("application/vnd.ms-excel");
		response.setHeader("Content-Disposition", "attachment; filename=product_report.xlsx");

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Products");
		Row headerRow = sheet.createRow(0);
		String[] headers = { "Product ID", "Name", "Listed Date", "Price", "Stock Quantity", "Availability" };

		for (int i = 0; i < headers.length; i++) {
			headerRow.createCell(i).setCellValue(headers[i]);
		}

		int rowNum = 1;
		for (Product product : products) {
			for (Product_stock stock : product.getpStock()) {
				Row row = sheet.createRow(rowNum++);
				row.createCell(0).setCellValue(product.getpId());
				row.createCell(1).setCellValue(product.getpName());
				row.createCell(2)
						.setCellValue(product.getListedDate() != null ? product.getListedDate().toString() : "No Date");
				row.createCell(3).setCellValue(stock.getPsPrice());
				row.createCell(4).setCellValue(stock.getPsQty());
				row.createCell(5).setCellValue(stock.getPsQty() > 0 ? "Available" : "Out of Stock");
			}
		}

		workbook.write(response.getOutputStream());
		workbook.close();
	}

	// --- EXCEL REPORT FOR CUSTOMERS ---
	@GetMapping("/customers/excel")
	public void generateCustomerReportExcel(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<User> users;

		if (startDate == null || endDate == null) {
			// If no date range is provided, fetch all customers with role 0
			users = userRepository.findUsersByRole(0);
		} else {
			// Convert LocalDate to LocalDateTime
			LocalDateTime startDateTime = startDate.atStartOfDay(); // 2025-03-07 00:00:00
			LocalDateTime endDateTime = endDate.atTime(23, 59, 59); // 2025-03-07 23:59:59

			// Fetch users registered within the date range AND with role 0
			users = userRepository.findUsersByuRegistrationDateBetween(startDateTime, endDateTime);
		}

		// Set response type for Excel
		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		response.setHeader("Content-Disposition", "attachment; filename=customers_report.xlsx");

		// Create Excel workbook and sheet
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Customers Report");

		// Create header row
		Row headerRow = sheet.createRow(0);
		String[] headers = { "User ID", "Name", "Email", "Registration Date" };

		CellStyle headerStyle = workbook.createCellStyle();
		Font headerFont = workbook.createFont();
		headerFont.setBold(true);
		headerStyle.setFont(headerFont);

		for (int i = 0; i < headers.length; i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellValue(headers[i]);
			cell.setCellStyle(headerStyle);
		}

		// Fill data rows
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		int rowIdx = 1;
		for (User user : users) {
			Row row = sheet.createRow(rowIdx++);
			row.createCell(0).setCellValue(user.getuId());
			row.createCell(1).setCellValue(user.getuName());
			row.createCell(2).setCellValue(user.getuEmail());
			row.createCell(3).setCellValue(user.getuRegistrationDate().format(formatter));
		}

		// Auto-size columns for better readability
		for (int i = 0; i < headers.length; i++) {
			sheet.autoSizeColumn(i);
		}

		// Write workbook to response output stream
		workbook.write(response.getOutputStream());
		workbook.close();
	}

	@GetMapping("/orders/csv")
	public void generateOrderCSV(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<Order> orders;
		if (startDate != null && endDate != null) {
			orders = orderRepository.findByDateTimeBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
		} else {
			orders = orderRepository.findAll(); // If no date is selected, fetch all orders
		}

		response.setContentType("text/csv");
		response.setHeader("Content-Disposition", "attachment; filename=orders_report.csv");

		CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
				.setHeader("Order ID", "Date Time", "Customer Name", "Total Price", "Payment Status").build();

		try (PrintWriter writer = response.getWriter(); CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			for (Order order : orders) {
				csvPrinter.printRecord(order.getOrderId(), order.getDateTime().format(formatter),
						order.getUser().getuName(), order.getSubTotalPrice(), order.getManagePayment().getStatus());
			}
			csvPrinter.flush();
		}
	}

	@GetMapping("/products/csv")
	public void generateProductReportCsv(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<Product> products = (startDate == null || endDate == null) ? productRepository.findAll()
				: productRepository.findPByListedDateBetween(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));

		response.setContentType("text/csv");
		response.setHeader("Content-Disposition", "attachment; filename=product_report.csv");

		PrintWriter writer = response.getWriter();
		writer.println("Product ID,Name,Listed Date,Price,Stock Quantity,Availability");

		for (Product product : products) {
			for (Product_stock stock : product.getpStock()) {
				writer.println(String.join(",", String.valueOf(product.getpId()), product.getpName(),
						product.getListedDate() != null ? product.getListedDate().toString() : "No Date",
						String.valueOf(stock.getPsPrice()), String.valueOf(stock.getPsQty()),
						stock.getPsQty() > 0 ? "Available" : "Out of Stock"));
			}
		}
		writer.flush();
		writer.close();
	}

	// --- CUSTOMER REPORT CSV ---
	@GetMapping("/customers/csv")
	public void generateCustomerReportCsv(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<User> users;

		if (startDate == null || endDate == null) {
			// If startDate or endDate is missing, fetch all customers
			users = userRepository.findUsersByRole(0);
		} else {
			// Convert LocalDate to LocalDateTime
			LocalDateTime startDateTime = startDate.atStartOfDay(); // 2025-03-07 00:00:00
			LocalDateTime endDateTime = endDate.atTime(23, 59, 59); // 2025-03-07 23:59:59

			// Fetch users within the provided date range
			users = userRepository.findUsersByuRegistrationDateBetween(startDateTime, endDateTime);
		}

		// Set response type for CSV
		response.setContentType("text/csv");
		response.setHeader("Content-Disposition", "attachment; filename=customers_report.csv");

		// Write CSV data
		PrintWriter writer = response.getWriter();
		writer.println("User ID, Name, Email, Registration Date");

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		for (User user : users) {
			writer.println(user.getuId() + "," + user.getuName() + "," + user.getuEmail() + ","
					+ user.getuRegistrationDate().format(formatter));
		}

		writer.flush();
		writer.close();
	}

	@GetMapping("/payments/csv")
	public void generatePaymentCSV(
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
			HttpServletResponse response) throws IOException {

		List<ManagePayment> payments;
		if (startDate != null && endDate != null) {
			payments = paymentRepository.findByPaymentDateTimeBetween(startDate.atStartOfDay(),
					endDate.atTime(23, 59, 59));
		} else {
			payments = paymentRepository.findAll();
		}

		response.setContentType("text/csv");
		response.setHeader("Content-Disposition", "attachment; filename=payments_report.csv");

		CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
				.setHeader("Payment ID", "Date Time", "Method", "Status", "Order ID").build();

		try (PrintWriter writer = response.getWriter(); CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
			for (ManagePayment payment : payments) {
				csvPrinter.printRecord(payment.getPaymentId(), payment.getPaymentDateTime().format(DATE_FORMATTER),
						payment.getPaymentMethod(), payment.getStatus(),
						payment.getOrder() != null ? payment.getOrder().getOrderId() : "N/A");
			}
			csvPrinter.flush();
		}
	}

}

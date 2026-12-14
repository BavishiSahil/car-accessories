document.addEventListener('DOMContentLoaded', function() {
	document.getElementById('featureFields').addEventListener('click', function(event) {
		if (event.target.classList.contains('remove-feature-btn')) {
			let featureDiv = event.target.closest('.feature-field');
			let featureId = featureDiv.getAttribute('data-feature-id');

			if (featureId) {
				// Send request to delete feature from DB
				fetch('/admin/deleteFeature?featureId=' + featureId, {
					method: 'POST'
				})
					.then(response => response.text())
					.then(result => {
						console.log("Server response:", result); // Debugging log
						if (result.includes("successfully")) {
							featureDiv.remove();
							// Allow page refresh only when deletion is successful
							window.location.reload();
						} else {
							alert("Failed to delete feature: " + result);
						}
					})
					.catch(error => console.error('Error:', error));
			} else {
				// Only remove from UI if it's not saved in DB
				featureDiv.remove();
			}
		}
	});
});





// Update file input label
$(".custom-file-input").on("change", function() {
	let fileName = $(this).val().split("\\").pop();
	$(this).siblings(".custom-file-label").addClass("selected").html(fileName);
});



function deleteImage(button) {
	let imageId = button.getAttribute("data-image-id");
	let productId = button.getAttribute("data-product-id");

	if (!confirm("Are you sure you want to delete this image?")) {
		return; // Stop if the user cancels
	}

	fetch(`/admin/removeProductImage/${productId}/${imageId}`, {
		method: "DELETE"
	})
		.then(response => {
			if (response.ok) {
				// Remove the image from the UI
				button.parentElement.remove();
			} else {
				alert("Failed to delete image.");
			}
		})
		.catch(error => {
			console.error("Error deleting image:", error);
			alert("Something went wrong.");
		});
}



document.addEventListener("DOMContentLoaded", function() {
	const form = document.getElementById("editProductForm");

	const productNameField = document.getElementById("productName");
	const productDescription = document.getElementById("productDescription");
	const productStockField = document.getElementById("productStock");
	const productPriceField = document.getElementById("productPrice");
	const featureNameFields = document.querySelectorAll("input[name='featureNames[]']");
	const featureDescriptionFields = document.querySelectorAll("input[name='featureDescriptions[]']");
	const imageDescriptionFields = document.querySelectorAll("textarea[name='imageDescriptions[]']");

	// Regular expressions for validation
	const namePattern = /^[a-zA-Z0-9 ]+$/; // Only letters, numbers, and spaces
	const quantityPattern = /^[1-9]\d{0,3}$/; // Whole numbers, max 9999
	const pricePattern = /^\d+\.\d{1,2}$/; // Decimal number with at least one digit before and after the dot
	const featurePattern = /^[a-zA-Z0-9\s\-\_\.,&@#!'"]+$/;	// Only letters, numbers, and spaces for feature names
	const minImageDescLength = 10; // Minimum 10 characters for image descriptions

	// Real-time validation
	function validateField(field, pattern, errorMessage) {
		field.addEventListener("input", function() {
			if (!pattern.test(field.value)) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = errorMessage;
			} else {
				field.classList.remove("is-invalid");
				field.nextElementSibling.innerText = "";
			}
		});
	}

	// Apply real-time validation
	validateField(productNameField, namePattern, "Product name cannot contain special characters.");
	validateField(productStockField, quantityPattern, "Quantity must be a whole number between 1 and 9999.");
	validateField(productPriceField, pricePattern, "Price must be a valid decimal (e.g., 10.99).");

	featureNameFields.forEach(field => {
		validateField(field, featurePattern, "Feature name cannot contain special characters or dots.");
	});

	featureDescriptionFields.forEach(field => {
		validateField(field, featurePattern, "Feature description cannot contain special characters.");
	});

	// Real-time Validation for Product Description (Minimum 20 characters)
	productDescription.addEventListener("input", function() {
		if (productDescription.value.length < 20) {
			productDescription.classList.add("is-invalid");
		} else {
			productDescription.classList.remove("is-invalid");
		}
	});

	imageDescriptionFields.forEach(field => {
		field.addEventListener("input", function() {
			if (field.value.length < minImageDescLength) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = "Description must be at least 10 characters.";
			} else {
				field.classList.remove("is-invalid");
				field.nextElementSibling.innerText = "";
			}
		});
	});

	// Form submission validation
	form.addEventListener("submit", function(event) {
		let isValid = true;

		// Clear previous errors
		document.querySelectorAll(".is-invalid").forEach(el => el.classList.remove("is-invalid"));

		// Validate Product Name
		if (!namePattern.test(productNameField.value)) {
			productNameField.classList.add("is-invalid");
			productNameField.nextElementSibling.innerText = "Product name cannot contain special characters.";
			isValid = false;
		}

		// Validate Product Description
		if (productDescription.value.length < 20) {
			productDescription.classList.add("is-invalid");
			isValid = false;
		}

		// Validate Quantity
		if (!quantityPattern.test(productStockField.value)) {
			productStockField.classList.add("is-invalid");
			productStockField.nextElementSibling.innerText = "Quantity must be a whole number between 1 and 9999.";
			isValid = false;
		}

		// Validate Price
		if (!pricePattern.test(productPriceField.value)) {
			productPriceField.classList.add("is-invalid");
			productPriceField.nextElementSibling.innerText = "Price must be a valid decimal (e.g., 10.99).";
			isValid = false;
		}

		// Validate Features
		featureNameFields.forEach(field => {
			if (!featurePattern.test(field.value)) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = "Feature name cannot contain dots.";
				isValid = false;
			}
		});

		featureDescriptionFields.forEach(field => {
			if (!featurePattern.test(field.value)) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = "Feature description cannot contain special characters.";
				isValid = false;
			}
		});

		// Validate Image Descriptions
		imageDescriptionFields.forEach(field => {
			if (field.value.length < minImageDescLength) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = "Description must be at least 10 characters.";
				isValid = false;
			}
		});

		document.querySelectorAll("textarea[name='imageDescriptions[]']").forEach(field => {
			if (field.value.length < minImageDescLength) {
				field.classList.add("is-invalid");
				field.nextElementSibling.innerText = "Description must be at least 10 characters.";
				isValid = false;
			}
		});

		// Prevent form submission if validation fails
		if (!isValid) {
			event.preventDefault();
		}
	});


	// Add Feature Fields
	document.getElementById('addFeatureBtn').addEventListener('click', () => {
		const featureFields = document.getElementById('featureFields');
		const newField = document.createElement('div');
		newField.classList.add('row', 'feature-field', 'mb-3');

		newField.innerHTML = `
	        <div class="col-md-5">
	            <input type="text" class="form-control feature-name" name="featureNames[]"
	                placeholder="Enter feature name" required>
	            <div class="invalid-feedback">Feature name should only contain letters, numbers, spaces, and hyphens.</div>
	        </div>
	        <div class="col-md-5">
	            <input type="text" class="form-control feature-description" name="featureDescriptions[]"
	                placeholder="Enter feature description" required>
	            <div class="invalid-feedback">Feature description must be at least 5 characters long.</div>
	        </div>
	        <div class="col-md-2">
	            <button type="button" class="btn btn-danger remove-feature-btn">Remove</button>
	        </div>`;

		featureFields.appendChild(newField);

		// Add validation to the new fields
		const newFeatureNameField = newField.querySelector('.feature-name');
		const newFeatureDescriptionField = newField.querySelector('.feature-description');

		validateField(newFeatureNameField, /^[a-zA-Z0-9\s\-\_,&@#!().'"]+$/, "Feature name cannot contain invalid special characters.");
		validateField(newFeatureDescriptionField, /^[a-zA-Z0-9\s\-\_,&@#!().'"]+$/, "Feature description cannot contain invalid special characters.");


		// Attach event listener to remove button
		newField.querySelector('.remove-feature-btn').addEventListener('click', () => newField.remove());
	});



	// Image Upload Handling
	const productImageInput = document.getElementById('productImage');
	const imageDescriptionContainer = document.getElementById('imageDescriptionFields');

	// Function to generate image description fields dynamically
	function generateDescriptionFields(fileCount) {
		//		imageDescriptionContainer.innerHTML = ''; // Clear existing fields
		for (let i = 0; i < fileCount; i++) {
			const descriptionField = document.createElement('div');
			descriptionField.classList.add('form-group');
			descriptionField.innerHTML = `
	                <label for="imageDescription${i + 1}">Image Description ${i + 1}</label>
	                <textarea class="form-control" id="imageDescription${i + 1}" name="imageDescriptions[]"
	                    rows="3" placeholder="Enter description for image ${i + 1}" required minlength="10"
	                    title="Image description should be at least 10 characters long.">No description</textarea>
	                <div class="invalid-feedback">Image description should be at least 10 characters long.</div>
	            `;
			imageDescriptionContainer.appendChild(descriptionField);
		}
	}

	// Event listener for file input change
	//	productImageInput.addEventListener('change', function() {
	//		const fileCount = productImageInput.files.length;
	//		generateDescriptionFields(fileCount);
	//	});

	document.getElementById('productImage').addEventListener('change', function() {
		const fileCount = this.files.length;
		const currFileCount = document.querySelectorAll(".img-thumbnail").length;
		const imageDescriptionContainer = document.getElementById('imageDescriptionFields');

		// Preserve existing descriptions
		const existingDescriptions = document.querySelectorAll('[name="imageDescriptions[]"]');
		let savedDescriptions = [];

		existingDescriptions.forEach((descField, index) => {
			savedDescriptions[index] = descField.value; // Store old descriptions
		});

		//		imageDescriptionContainer.innerHTML = ''; // Clear existing fields

		for (let i = 0; i < fileCount; i++) {


			const descriptionField = document.createElement('div');
			descriptionField.classList.add('form-group');

			descriptionField.innerHTML = `
						            <label for="imageDescription${currFileCount + i + 1}">Image Description ${currFileCount + i + 1}</label>
						            <textarea class="form-control" id="imageDescription${currFileCount + i + 1}" name="imageDescriptions[]" rows="3"
						                placeholder="Enter description for image ${currFileCount + i + 1}" required minlength="10"
						                title="Image description should be at least 10 characters long.">Write somethig...</textarea>
						            <div class="invalid-feedback">Image description should be at least 10 characters long.</div>
						        `;
			imageDescriptionContainer.appendChild(descriptionField);


		}
	});



});






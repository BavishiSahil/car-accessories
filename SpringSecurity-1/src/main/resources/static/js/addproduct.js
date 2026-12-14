document.addEventListener('DOMContentLoaded', function() {
	const form = document.getElementById('addProductForm');

	function validateField(field, regex, errorMessage) {
		const value = field.value.trim();
		if (!regex.test(value)) {
			field.classList.add("is-invalid");
			field.nextElementSibling.textContent = errorMessage;
			return false;
		} else {
			field.classList.remove("is-invalid");
			field.nextElementSibling.textContent = "";
			return true;
		}
	}

	function validateProductName() {
		return validateField(
			document.getElementById("productName"),
			/^[a-zA-Z0-9\s_-]+$/,
			"Product name should only contain letters, numbers, spaces, and hyphens."
		);
	}

	function validateProductDescription() {
		return validateField(
			document.getElementById("productDescription"),
			/^.{20,}$/,
			"Description should be at least 20 characters long."
		);
	}

	function validateProductPrice() {
		return validateField(
			document.getElementById("productPrice"),
			/^\d+(\.\d{1,2})?$/,
			"Price must be a valid number with up to two decimal places."
		);
	}

	function validateProductStock() {
		return validateField(
			document.getElementById("productStock"),
			/^\d+$/,
			"Stock must be a whole number between 1 and 30."
		);
	}

	function validateFeatures() {
		let valid = true;
		document.querySelectorAll("input[name='featureNames[]']").forEach(field => {
			if (!validateField(field, /^[a-zA-Z0-9\s-]+$/, "Feature name should not contain special characters.")) {
				valid = false;
			}
		});
		return valid;
	}

	function validateFeatureDescriptions() {
		let valid = true;
		document.querySelectorAll("input[name='featureDescriptions[]']").forEach(field => {
			if (!validateField(field, /^.{3,}$/, "Feature description should be at least 3 characters long.")) {
				valid = false;
			}
		});
		return valid;
	}

	function validateImageDescription() {
		return validateField(
			document.getElementById("imageDescription"),
			/^.{10,}$/,
			"Image description should be at least 10 characters long."
		);
	}

	function validateImageFile() {
		const fileInput = document.getElementById("productImage");
		const validExtensions = ["jpg", "jpeg", "png"];
		if (fileInput.files.length > 0) {
			const fileName = fileInput.files[0].name;
			const fileExt = fileName.split(".").pop().toLowerCase();
			if (!validExtensions.includes(fileExt)) {
				fileInput.classList.add("is-invalid");
				fileInput.nextElementSibling.textContent = "Only JPG, JPEG, and PNG files are allowed.";
				return false;
			}
		}
		fileInput.classList.remove("is-invalid");
		return true;
	}

	function validateForm() {
		return (
			validateProductName() &&
			validateProductDescription() &&
			validateProductPrice() &&
			validateProductStock() &&
			validateFeatures() &&
			validateFeatureDescriptions() &&
			validateImageDescription() &&
			validateImageFile()
		);
	}

	document.getElementById("productName").addEventListener("input", validateProductName);
	document.getElementById("productDescription").addEventListener("input", validateProductDescription);
	document.getElementById("productPrice").addEventListener("input", validateProductPrice);
	document.getElementById("productStock").addEventListener("input", validateProductStock);
	document.getElementById("imageDescription").addEventListener("input", validateImageDescription);
	document.getElementById("productImage").addEventListener("change", validateImageFile);



	form.addEventListener("submit", function(event) {
		if (!validateForm()) {
			event.preventDefault();
			event.stopPropagation();
		}
	});


	document.getElementById('addFeatureBtn').addEventListener('click', () => {
		const featureFields = document.getElementById('featureFields');
		const newField = document.createElement('div');
		newField.classList.add('row', 'feature-field', 'mb-3');
		newField.innerHTML = `
	                        <div class="col-md-5">
	                            <input type="text" class="form-control" name="featureNames[]"
	                                placeholder="Enter feature name" required pattern="^[a-zA-Z0-9\s\-]+$"
	                                title="Feature name should only contain letters, numbers, spaces, and hyphens.">
	                            <div class="invalid-feedback">Feature name should only contain letters, numbers, spaces, and hyphens.</div>
	                        </div>
	                        <div class="col-md-5">
	                            <input type="text" class="form-control" name="featureDescriptions[]"
	                                placeholder="Enter feature description" required minlength="5"
	                                title="Feature description must be at least 5 characters long.">
	                            <div class="invalid-feedback">Feature description must be at least 5 characters long.</div>
	                        </div>
	                        <div class="col-md-2">
	                            <button type="button" class="btn btn-danger remove-feature-btn">Remove</button>
	                        </div>`;
		featureFields.appendChild(newField);

		newField.querySelector('.remove-feature-btn').addEventListener('click', () => newField.remove());

		newField.querySelector("input[name='featureNames[]']").addEventListener("input", validateFeatures);
		newField.querySelector("input[name='featureDescriptions[]']").addEventListener("input", validateFeatureDescriptions);
	});


	document.querySelectorAll("input[name='featureNames[]']").forEach(field => {
		field.addEventListener("input", validateFeatures);
	});
	document.querySelectorAll("input[name='featureDescriptions[]']").forEach(field => {
		field.addEventListener("input", validateFeatureDescriptions);
	});

	const productImageInput = document.getElementById('productImage');
	const imageDescriptionContainer = document.getElementById('imageDescriptionFields');

	// Function to generate image description fields
	function generateDescriptionFields(fileCount) {
		imageDescriptionContainer.innerHTML = ''; // Clear existing fields
		for (let i = 0; i < fileCount; i++) {
			const descriptionField = document.createElement('div');
			descriptionField.classList.add('form-group');
			descriptionField.innerHTML = `
	                    <label for="imageDescription${i + 1}">Image Description ${i + 1}</label>
	                    <textarea class="form-control" id="imageDescription${i + 1}" name="imageDescription"
	                        rows="3" placeholder="Enter description for image ${i + 1}" required minlength="10"
	                        title="Image description should be at least 10 characters long."></textarea>
	                    <div class="invalid-feedback">Image description should be at least 10 characters long.</div>
	                `;
			imageDescriptionContainer.appendChild(descriptionField);
		}
	};

	// Event listener for file input change
	productImageInput.addEventListener('change', function() {
		const fileCount = productImageInput.files.length;
		generateDescriptionFields(fileCount);
	});
});
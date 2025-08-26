package com.tuespotsolutions.models;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

@Data
public class ContactUsModel {
	
	private Long id;
	@NotEmpty(message = "firstName field is required")
	private String firstName;
	@NotEmpty(message = "lastName field is required")
	private String lastName;
	@NotEmpty(message = "Mobile Number field is required")
	@Size(min = 10, max = 10 , message = "Mobile number must contain 10 digits")
	private String mobileNumber;
	@NotEmpty(message = "organizationName field is required")
	private String organizationName;
	@NotEmpty(message = "email field is required")
	private String email;
	private String message;
	private java.util.Date createdOn;
	private java.util.Date modifiedOn;
}

package com.tuespotsolutions.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ResetPasswordModel {

	@Email(message = "Email address is not valid")
	@NotEmpty(message = "Email field is required")
	private String email;
	
	@NotEmpty(message = "Candidate/Company Field is required !")
	private String chooseFlag;
	
	@NotEmpty(message = "Rest Password Field is required !")
	private String resetPassword;
	
	@NotEmpty(message = "Conform Password Field is required !")
	private String conformPassword;
	
}

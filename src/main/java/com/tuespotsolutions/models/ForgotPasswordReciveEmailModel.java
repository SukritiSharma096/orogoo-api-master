package com.tuespotsolutions.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ForgotPasswordReciveEmailModel {

	@NotEmpty(message = "Candidate/Company Field is required !")
	private String chooseFlag;
	
	@Email(message = "Email address is not valid")
	@NotEmpty(message = "Email field is required")
	private String email;
	
}

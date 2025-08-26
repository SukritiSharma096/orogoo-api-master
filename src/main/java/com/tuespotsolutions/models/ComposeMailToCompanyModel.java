package com.tuespotsolutions.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComposeMailToCompanyModel {

	private Long jobId;
	private Long companyId;

	@NotNull(message = "Subject must not be null. Kindly select template or fill subject")
	@NotBlank(message = "Subject must not be blank. Kindly select template or fill subject")
	private String subject;
	
	@NotNull(message = "Eamil message must not be null. Kindly select template or fill message")
	@NotBlank(message = "Email message must not be blank. Kindly select template or fill message")
	private String message;

	@NotNull(message = "To email must not be null")
	@NotBlank(message = "To email must not be blank")
	private String actualEmail;
	private String actualCCEamil;
	private String actualBCCEmail;

}

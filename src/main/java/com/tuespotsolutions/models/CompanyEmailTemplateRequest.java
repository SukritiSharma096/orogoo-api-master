package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class CompanyEmailTemplateRequest {

	private Long jobId;
	private Long companyId;
	private String templateName;
	
}

package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.CompanyEmailTemplateRequest;
import com.tuespotsolutions.models.CompanyEmailTemplateResponse;
import com.tuespotsolutions.models.EmailTemplateResponse;

public interface CompanyEmailTemplateService {

	public CompanyEmailTemplateResponse getCompanyEmailTemplate(
			CompanyEmailTemplateRequest companyEmailTemplateRequest);

	public List<EmailTemplateResponse> getEmailTemplate();

}

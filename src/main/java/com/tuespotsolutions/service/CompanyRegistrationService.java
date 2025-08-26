package com.tuespotsolutions.service;

import java.util.List;
import java.util.Map;

import com.tuespotsolutions.models.*;

public interface CompanyRegistrationService {

	public Map<String, String> registerCompany(CompanyRequest companyRequest);
	public Map<String, String> registerCompanyWithoutOtp(CompanyRequest companyRequest);
	
	public CompanyProfileResponse getCompanyProfileDetails(long companyId);
	public Map<String, String> updateCompanyProfile(CompanyProfileRequest companyProfileResponse);
	public Map<String, String> updateCompanyActuallEamilConfigRequest(CompanyActuallEamilConfigRequest companyActuallEamilConfigRequest);
	public Map<String, String> updateComanyStatus(CompanyStatusRequest companyStatusResponse);
	public CompanyListWithPagination getCompanyList(String keyword,Integer page, Integer size);
	public CompanyListWithPagination getBotCompanyList(String keyword ,Integer page, Integer size);
	public CompanyListWithPagination getorogoCompanyList(String keyword ,Integer page, Integer size);
	public CompanyDetailResponse getCompanyDetailById(long companyId);
	public Map<String, String> updateInterViewLink(UpdateCompanyInterViewLink companyInterViewLink);
	public CompanyIdModel getCompanyByCompanyName(String companyName);
	public List<CompanyProfileResponse> getCompanyList();
	public Map<String, String> deleteCompany(Long companyId);
}

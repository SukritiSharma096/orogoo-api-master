package com.tuespotsolutions.service;

import java.util.List;
import java.util.Map;

import com.tuespotsolutions.models.ContactUsModel;
import com.tuespotsolutions.models.ContactUsModelWithPagination;

public interface ContactUsService {
	
	public ContactUsModel saveContactUsData(ContactUsModel contactUsModel);
	
	public ContactUsModel updateContactUsData(ContactUsModel contactUsModel);
	
	public ContactUsModelWithPagination getContactUsData(String keyword, Integer page, Integer size);
	
	public ContactUsModel getContactUsDataById(Long UserId);
	
	public Map<String,String> deleteContactUsData(Long userId);
 
}

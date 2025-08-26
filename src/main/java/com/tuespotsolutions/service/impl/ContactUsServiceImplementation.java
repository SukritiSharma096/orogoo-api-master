package com.tuespotsolutions.service.impl;

import java.util.*;

import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.models.ContactUsModelWithPagination;
import com.tuespotsolutions.specifications.ContactUsSpecification;
import com.tuespotsolutions.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.ContactUs;
import com.tuespotsolutions.models.ContactUsModel;
import com.tuespotsolutions.repository.ContactUsRespository;
import com.tuespotsolutions.service.ContactUsService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class ContactUsServiceImplementation implements ContactUsService {

	@Autowired
	private ContactUsRespository contactUsRespository;

	@Override
	public ContactUsModel saveContactUsData(ContactUsModel contactUsModel) {
		ContactUsModel response = new ContactUsModel();
         try {
		ContactUs contactUs = new ContactUs();
		contactUs.setFirstName(contactUsModel.getFirstName());
		contactUs.setLastName(contactUsModel.getLastName());
		contactUs.setMobileNumber(contactUsModel.getMobileNumber());
		contactUs.setOrganizationName(contactUsModel.getOrganizationName());
		contactUs.setEmail(contactUsModel.getEmail());
		contactUs.setMessage(contactUsModel.getMessage());
		contactUs.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
		contactUs.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
		ContactUs save = this.contactUsRespository.save(contactUs);

		response.setId(save.getId());
		response.setFirstName(save.getFirstName());
		response.setLastName(save.getLastName());
		response.setMobileNumber(save.getMobileNumber());
		response.setOrganizationName(save.getOrganizationName());
		response.setEmail(save.getEmail());
		response.setMessage(save.getMessage());
		response.setCreatedOn(save.getCreatedOn());
		response.setModifiedOn(save.getModifiedOn());
		
 		} catch (Exception e) {
           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
 		}
		return response;
	}

	@Override
	public ContactUsModel updateContactUsData(ContactUsModel contactUsModel) {
		ContactUsModel response = new ContactUsModel();
		try {
		ContactUs orElseThrow = this.contactUsRespository.findById(contactUsModel.getId()).orElseThrow(
				() -> new ResourceNotFoundException("Contact not exist with this is id: " + contactUsModel.getId()));
		ContactUs contactUs = new ContactUs();
		contactUs.setId(contactUsModel.getId());
		contactUs.setFirstName(contactUsModel.getFirstName());
		contactUs.setLastName(contactUsModel.getLastName());
		contactUs.setMobileNumber(contactUsModel.getMobileNumber());
		contactUs.setOrganizationName(contactUsModel.getOrganizationName());
		contactUs.setEmail(contactUsModel.getEmail());
		contactUs.setMessage(contactUsModel.getMessage());
		contactUs.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
		ContactUs save = this.contactUsRespository.save(contactUs);

		response.setId(save.getId());
		response.setFirstName(save.getFirstName());
		response.setLastName(save.getLastName());
		response.setMobileNumber(save.getMobileNumber());
		response.setOrganizationName(save.getOrganizationName());
		response.setEmail(save.getEmail());
		response.setMessage(save.getMessage());
		response.setCreatedOn(save.getCreatedOn());
		response.setModifiedOn(save.getModifiedOn());
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public ContactUsModelWithPagination getContactUsData(String keyword, Integer page, Integer size) {
		ArrayList<ContactUsModel> arrayList = new ArrayList<ContactUsModel>();
		ContactUsModelWithPagination contactUsModelWithPagination = new ContactUsModelWithPagination();
		try {

			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
			Page<ContactUs> findAlls = null;
			if ("N/A".equalsIgnoreCase(keyword)) {
				findAlls = this.contactUsRespository.findAll(pageable);
			} else {
				Specification<ContactUs> contactUsspecification = Specification.where(ContactUsSpecification
						.containsEmail(keyword).or(ContactUsSpecification.containsMobileNumber(keyword))
						.or(ContactUsSpecification.containsfirstName(keyword))
						.or(ContactUsSpecification.containslastName(keyword))
						.or(ContactUsSpecification.organizationName(keyword))
				);

				findAlls = this.contactUsRespository.findAll(contactUsspecification, pageable);
			}
				List<ContactUs> findAll = findAlls.getContent();
			List<ContactUsModel> contentList = new LinkedList<ContactUsModel>();
				findAll.forEach(data -> {
					ContactUsModel response = new ContactUsModel();
					response.setId(data.getId());
					response.setFirstName(data.getFirstName());
					response.setLastName(data.getLastName());
					response.setMobileNumber(data.getMobileNumber());
					response.setOrganizationName(data.getOrganizationName());
					response.setEmail(data.getEmail());
					response.setMessage(data.getMessage());
					if (data.getCreatedOn() != null) {
						response.setCreatedOn(data.getCreatedOn());

					} else {
						response.setCreatedOn(new java.util.Date(0));
					}

					if (data.getModifiedOn() != null) {
						response.setModifiedOn(data.getModifiedOn());
					} else {
						response.setModifiedOn(new java.util.Date(0));
					}

					contentList.add(response);
				});
			contactUsModelWithPagination.setContent(contentList);
			contactUsModelWithPagination.setLastPage(findAlls.isLast());
			contactUsModelWithPagination.setPageNumber(findAlls.getNumber());
			contactUsModelWithPagination.setPageSize(findAlls.getSize());
			contactUsModelWithPagination.setTotalElement(findAlls.getTotalElements());
			contactUsModelWithPagination.setTotalPages(findAlls.getTotalPages());


			} catch(Exception e){
				MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			}

		return contactUsModelWithPagination;
	}

	@Override
	public ContactUsModel getContactUsDataById(Long userId) {
		ContactUsModel response = new ContactUsModel();
		try {
		ContactUs data = this.contactUsRespository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Contact not exist with this is id: " + userId));
		response.setId(data.getId());
		response.setFirstName(data.getFirstName());
		response.setLastName(data.getLastName());
		response.setMobileNumber(data.getMobileNumber());
		response.setOrganizationName(data.getOrganizationName());
		response.setEmail(data.getEmail());
		response.setMessage(data.getMessage());
		response.setCreatedOn(data.getCreatedOn());
		response.setModifiedOn(data.getModifiedOn());
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public Map<String, String> deleteContactUsData(Long userId) {
		try {
		ContactUs data = this.contactUsRespository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Contact Us Query not exist with this is id: " + userId));
		this.contactUsRespository.delete(data);

		Map<String, String> resp = new HashMap<String, String>();
		resp.put("message", "Contact Us Query Deleted Successfully");
		return resp;
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;
	}

}

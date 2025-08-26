package com.tuespotsolutions.models;

import java.util.List;
import lombok.Data;

@Data
public class BotJobRequest {
									
	private String title;
	private String description;
	private String type;
	private String location;
	private String jobType;
	private String experience;
	private String skills;
	private String department;
	private String botName;
	private List<BotJobFilterRequest> filters;
	private String companyName;
	private String companyEmail;
	private String companyMobileNumber;
	private String companyAcctualEmail;
	private String companyWhatsAppNumber;
	private String companyAddress;
	private String companyCity;
	private String companyDistrict;
	private String companyState;
	private Long companyPinCode;
	private String companyPanCard;
	private String companyBussinessLocation;
	private String companyGstNo;
	private String companyLogo;
	private String companyRegisteredFrom;
	
}

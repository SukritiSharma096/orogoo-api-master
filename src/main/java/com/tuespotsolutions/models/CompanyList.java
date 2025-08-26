package com.tuespotsolutions.models;

import java.sql.Date;

import lombok.Data;

@Data
public class CompanyList {

	private Long id;
	private String name;
	private String email;
	private String mobileNumber;
	private String address;
	private String city;
	private String district;
	private String state;
	private Long pinCode;
	private String panCard;
	private String bussinessLocation;
	private String gstNo;
	private String flag;
	private String logo;
	private boolean status;
	private String imageName;
	private java.util.Date createdOn;
	private java.util.Date modifiedOn;
	private boolean jobListStatus;
	
}

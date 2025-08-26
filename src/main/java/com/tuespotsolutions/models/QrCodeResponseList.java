package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class QrCodeResponseList {

	private Long id;
	private String name;
	private String userType;
	private String email;
	private String mobileNumber;
	private String packageName;
	private String packageAmount;
	private String totalDays;
	private String assignDate;
	private String endDate;
	private String status;
	
}

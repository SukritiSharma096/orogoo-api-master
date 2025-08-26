package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class CompanyInboxNotificationAll {
	
	private Long id;
	private String jobName;
	private String candidateName;
	private String location;
	private String activeHour;
	private String description;
	private String candidateImage;
	private String resume;
	private String status;
	private String statusSeen;
	private boolean selfCheck;
	private String address;
	private String cityName;
	private String districtTitle;
	private String stateTitle;
	private String pincode;
	private String currentStatus;
	private String approved;
}

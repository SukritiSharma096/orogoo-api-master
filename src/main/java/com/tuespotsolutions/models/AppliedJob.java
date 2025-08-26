package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class AppliedJob {
	
	private Long id;
	private String title;
	private String description;
	private String workMode;
	private Long workModeId;
	private String location;
	private String jobType;
	private String experience;
	private String skills;
	private String activeHours;
	private String department;
	private String logo;
	private String createdOn;
	private String modifiedOn;
	private boolean status;
	private Integer cityId;
	private Integer appliedCount;
	private String jobLink;
	private String applierCount;
	private CompanyResponse company;

}

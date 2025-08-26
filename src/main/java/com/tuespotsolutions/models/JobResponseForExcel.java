package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class JobResponseForExcel {

	Long id;
	String title;
	String description;
	String location;
	String jobType;
	String experience;
	String skills;
	String activeTime;
	String department;
	String createdOn;
	String modifiedOn;
	
}

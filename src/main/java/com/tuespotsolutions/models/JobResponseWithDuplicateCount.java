package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class JobResponseWithDuplicateCount {
	
	private Long id;
	private String title;
	private String companyName;
	private String botName;
	private String status;
	private String logo;
	private String createdOn;
	private String modifiedOn;

}

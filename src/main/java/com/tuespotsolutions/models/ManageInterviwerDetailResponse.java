package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class ManageInterviwerDetailResponse {
	
	private long id;
	private String jobName;
	private String candidateName;
	private String companyName;
	private String createdOn;
	private String modifiedOn;
	private String remark;

}

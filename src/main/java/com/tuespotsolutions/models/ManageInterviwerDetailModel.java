package com.tuespotsolutions.models;

import java.sql.Date;

import lombok.Data;
@Data
public class ManageInterviwerDetailModel {
	private long id;
	private long jobId;
	private long candidateId;
	private long companyId;
	private Date createdOn;
	private Date modifiedOn;
	private String remarks;
}

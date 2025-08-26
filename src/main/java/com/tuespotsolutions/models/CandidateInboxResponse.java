package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class CandidateInboxResponse {
	
	private Long id;
	private String jobName;
	private String companyName;
	private String location;
	private String companyLogo;
	private String description;
	private String experience;
	private String activeHour;
	private String status;
	private String statusSeen;
	private boolean selfCheck;
	private String message;
	private String subject;
	private String currentStatus;
	private String approved;
}

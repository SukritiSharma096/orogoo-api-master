package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class CandidateDashboardModel {


	private int accepted;
	private int rejected;
	private int totalInterview;
	private int packageActive;
	private int totalAppliedJobs;
	private String name;
	private String email;
	private String image;
	
}

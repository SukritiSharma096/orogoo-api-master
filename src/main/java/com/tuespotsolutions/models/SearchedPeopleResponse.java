package com.tuespotsolutions.models;

import lombok.Data;

import java.util.Date;

@Data
public class SearchedPeopleResponse {
	
	private Long id;
	private String name;
	private String experience;
	private String education;
	private String college;
	private String location;
	private String profileImage;
	private String profileHeadline;
	private String skills;
	private String lastSeen;
	private Date lastSeenDate;

}

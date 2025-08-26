package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class InboxTimelineStatusResponse {
	
	private Long id;
	private String status;
	private String role;
	private String name;
	private String createdOn;
	private String modifiedOn;
}

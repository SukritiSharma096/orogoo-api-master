package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class CandidateInboxDetailResponse {
	
	private Long notificationId;
	private String candidateName;
	private String companyName;
	private String location;
	private String JobName;
	private String interviewUrl;
	private String jobType;
	private String workMode;
	private String date;
	private String companyEmail;
	private String companyMobileNumber;
	private String companyLogo;
	private String experiece;
	private String skillSet;
	private String discription;
	private String activeHour;
	private String subject;
	private String message;
	private boolean selfCheck;
	private String currentStatus;
	private List<InboxTimelineStatusResponse> timeLine;
	private String approved;
	private String meetingBetween;
	private String meetingLink;
	private String startTime;
	private String endTime;
}

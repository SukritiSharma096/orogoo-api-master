package com.tuespotsolutions.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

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
	private Long commentCount;
	private Long likeCount;
	private String appliedStatus;
	private List<PostCommentResponse> comments;
	private CompanyResponse company;
	private List<FiltersListForJobPost> filterWithValues;
	
}

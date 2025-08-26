package com.tuespotsolutions.models;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostCommentsRequest {

	private Long id;
	private Long jobId;
	private Long companyId;
	private Long candidateId;
	private String image;
	private String message;
	private Date createdAt;
	private Date modifiedAt;
	private boolean status ;
	
}

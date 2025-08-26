package com.tuespotsolutions.models;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PostCommentResponse {

	private Long id;
	private String candidateName;
	private String image;
	private Long candiateId;
	private String message;
	private Date createdAt;
	private Date modifiedAt;
	private boolean status ;
	
}

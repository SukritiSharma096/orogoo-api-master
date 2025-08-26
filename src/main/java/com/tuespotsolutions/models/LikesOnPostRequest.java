package com.tuespotsolutions.models;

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
public class LikesOnPostRequest {

	private Long id;
	private Long jobId;
	private Long companyId;
	private Long candidateId;

	
}

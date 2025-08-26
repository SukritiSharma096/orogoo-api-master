package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class SendInviteByCompany {
	
	private Long companyId;
	private Long candidateId;
	private Long jobId;
	private String subject;
	private String message;

}

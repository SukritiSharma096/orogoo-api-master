package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class SentMailToCompaniesRequest {

	private String subject;
	private String message;

}

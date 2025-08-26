package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class Test {
	
	private String id;
	private String endpoint;
	private String authKey;
	private String authCode;
	private TestProperties properties;

}

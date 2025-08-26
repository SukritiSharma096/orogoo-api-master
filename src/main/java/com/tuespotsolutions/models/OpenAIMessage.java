package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class OpenAIMessage {

	private String role;
    private String content;
    private Object refusal;
	
}

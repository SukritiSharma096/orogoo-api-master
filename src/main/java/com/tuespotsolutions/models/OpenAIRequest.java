package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class OpenAIRequest {

	private String model;
    private List<Message> messages;
    private double temperature;
    private double top_p;
    private int n;
    private boolean stream;
    private int max_tokens;
    private double presence_penalty;
    private double frequency_penalty;
    
    @Data
    public static class Message {
        private String role;
        private String content;
    }
	
}

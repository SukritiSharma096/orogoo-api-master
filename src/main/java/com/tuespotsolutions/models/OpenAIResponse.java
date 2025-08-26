package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class OpenAIResponse {

	private String id;
    private String object;
    private long created;
    private String model;
    private List<OpenAIChoice> choices;
    private Usage usage;
    private String system_fingerprint;

    @Data
    public static class Usage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;
    }
	
}

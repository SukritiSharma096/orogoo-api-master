package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class OpenAIChoice {
	private int index;
    private OpenAIMessage message;
    private List<Object> logprobs;
    private String finish_reason;
}

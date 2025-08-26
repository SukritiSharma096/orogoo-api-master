package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class AIReauest {

	private String text;
	private String apiKey;
	private String sound;
	private String candidateIntroductionPrompt;
	
}

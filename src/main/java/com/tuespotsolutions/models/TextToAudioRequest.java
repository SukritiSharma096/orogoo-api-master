package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class TextToAudioRequest {

	private String model;
    private String input;
    private String voice;
	
}

package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class JobFilterResponseV2 {

	private List<String> titles;
    private List<String> locations;
    private List<String> experiences;
	
}

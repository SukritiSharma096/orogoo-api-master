package com.tuespotsolutions.service;

import java.util.Map;

import com.tuespotsolutions.models.LikesOnPostRequest;

public interface LikesOnPostService {

	public Map<String, Boolean> like(LikesOnPostRequest like); 
	
}

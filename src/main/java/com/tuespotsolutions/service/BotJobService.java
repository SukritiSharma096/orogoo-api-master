package com.tuespotsolutions.service;

import java.util.Map;
import com.tuespotsolutions.models.BotJobRequest;

public interface BotJobService {
	
	public Map<String, String> saveJob(BotJobRequest botJobRequest);

}

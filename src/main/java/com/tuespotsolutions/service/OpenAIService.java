package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.AIReauest;
import com.tuespotsolutions.models.AIReauestForCrossQuestion;
import com.tuespotsolutions.models.AIResponse;

public interface OpenAIService {
	
	public List<AIResponse> getAudioFromOpenAI(AIReauest aiReauest);
	
	public List<AIResponse> getCrossQuestionsAudioFromOpenAI(AIReauestForCrossQuestion aiReauestForCrossQuestion);

}

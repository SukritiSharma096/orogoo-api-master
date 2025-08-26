package com.tuespotsolutions.service.impl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.models.AIReauest;
import com.tuespotsolutions.models.AIReauestForCrossQuestion;
import com.tuespotsolutions.models.AIResponse;
import com.tuespotsolutions.models.OpenAIMessage;
import com.tuespotsolutions.models.OpenAIRequest;
import com.tuespotsolutions.models.OpenAIResponse;
import com.tuespotsolutions.models.TextToAudioRequest;
import com.tuespotsolutions.service.OpenAIService;

@Service
public class OpenAIServiceImpl implements OpenAIService {

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@Value("${audio.files.location}")
	private String audioStoreLcoation;

	@Value("${audio.files.get}")
	private String getAudioUrl;

	@Override
	public List<AIResponse> getAudioFromOpenAI(AIReauest aiReauest) {
		List<AIResponse> aiResponse = new LinkedList<AIResponse>();
		try {
			deleteAudioFiles();
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			// Prepare message
			OpenAIRequest.Message message = new OpenAIRequest.Message();
			message.setRole("user");
			message.setContent(aiReauest.getText());

			// Prepare request
			OpenAIRequest request = new OpenAIRequest();
			request.setModel("gpt-4o");
			request.setMessages(List.of(message));
			request.setTemperature(1.0);
			request.setTop_p(1.0);
			request.setN(1);
			request.setStream(false);
			request.setMax_tokens(250);
			request.setPresence_penalty(0.0);
			request.setFrequency_penalty(0.0);

			// Prepare headers
			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(aiReauest.getApiKey()); // Set Authorization header
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Exclude-Token", "true");

			// Prepare HTTP entity with headers
			HttpEntity<OpenAIRequest> httpEntity = new HttpEntity<>(request, headers);

			// Make HTTP POST request to OpenAI API
			String apiUrl = "https://api.openai.com/v1/chat/completions";
			ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, httpEntity, String.class);

			// Print response for debugging
			System.out.println("Response: " + response.getBody());

			OpenAIResponse openAIResponse = objectMapper.readValue(response.getBody(), OpenAIResponse.class);

			// Access the content
			if (openAIResponse.getChoices() != null && !openAIResponse.getChoices().isEmpty()) {
				OpenAIMessage messageFromAI = openAIResponse.getChoices().get(0).getMessage();
				String content = messageFromAI.getContent();
				System.out.println("Content: " + content);
				String[] questionsArray = content.split(", ");

				try {

					if (aiReauest.getCandidateIntroductionPrompt() != null
							&& !aiReauest.getCandidateIntroductionPrompt().equalsIgnoreCase("")) {

						byte[] generateTextToAudio = generateTextToAudio(aiReauest.getCandidateIntroductionPrompt(),
								aiReauest.getSound(), aiReauest.getApiKey());
						String fileName = "audio_" + System.currentTimeMillis() + ".mp3";
						String filePath = audioStoreLcoation + "/" + fileName;
						Files.write(Paths.get(filePath), generateTextToAudio);
						aiResponse.add(AIResponse.builder().question(aiReauest.getCandidateIntroductionPrompt())
								.audio(getAudioUrl + fileName).build());

					}

					for (String question : questionsArray) {

						// Delay for 5 seconds before each call to handle the To Many Request
						Thread.sleep(20000);

						byte[] generateTextToAudio = generateTextToAudio(question, aiReauest.getSound(),
								aiReauest.getApiKey());
						String fileName = "audio_" + System.currentTimeMillis() + ".mp3";
						String filePath = audioStoreLcoation + "/" + fileName;
						Files.write(Paths.get(filePath), generateTextToAudio);
						aiResponse.add(AIResponse.builder().question(question).audio(getAudioUrl + fileName).build());
					}
				} catch (Exception e) {
					e.printStackTrace();
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return aiResponse;
	}

	public byte[] generateTextToAudio(String text, String sound, String aiKey) {

		try {
			// Prepare request object
			TextToAudioRequest request = new TextToAudioRequest();
			request.setModel("tts-1-hd");
			request.setInput(text);
			request.setVoice(sound);

			// Prepare headers
			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(aiKey); // Set Authorization header
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Exclude-Token", "true");

			// Prepare HTTP entity with headers
			HttpEntity<TextToAudioRequest> httpEntity = new HttpEntity<>(request, headers);

			// Make HTTP POST request to OpenAI API
			String apiUrl = "https://api.openai.com/v1/audio/speech";
			ResponseEntity<byte[]> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, httpEntity,
					byte[].class);

			return responseEntity.getBody();

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private void deleteAudioFiles() {
		System.out.println("delete audio location :==> " + audioStoreLcoation);
		Path directoryPath = Paths.get(audioStoreLcoation);
		try (Stream<Path> paths = Files.walk(directoryPath)) {
			paths.filter(Files::isRegularFile).forEach(path -> {
				try {
					Files.delete(path);
					System.out.println("Deleted file: " + path);
				} catch (Exception e) {
					System.err.println("Failed to delete file: " + path + ", " + e.getMessage());
				}
			});
		} catch (Exception e) {
			System.err.println("Failed to walk through directory: " + e.getMessage());
		}
	}

	@Override
	public List<AIResponse> getCrossQuestionsAudioFromOpenAI(AIReauestForCrossQuestion aiReauestForCrossQuestion) {
		List<AIResponse> aiResponse = new LinkedList<AIResponse>();
		try {
			// Prepare message
			OpenAIRequest.Message message = new OpenAIRequest.Message();
			message.setRole("user");
			message.setContent(aiReauestForCrossQuestion.getText());

			// Prepare request
			OpenAIRequest request = new OpenAIRequest();
			request.setModel("gpt-4o");
			request.setMessages(List.of(message));
			request.setTemperature(1.0);
			request.setTop_p(1.0);
			request.setN(1);
			request.setStream(false);
			request.setMax_tokens(250);
			request.setPresence_penalty(0.0);
			request.setFrequency_penalty(0.0);

			// Prepare headers
			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(aiReauestForCrossQuestion.getApiKey()); // Set Authorization header
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Exclude-Token", "true");

			// Prepare HTTP entity with headers
			HttpEntity<OpenAIRequest> httpEntity = new HttpEntity<>(request, headers);

			// Make HTTP POST request to OpenAI API
			String apiUrl = "https://api.openai.com/v1/chat/completions";
			ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, httpEntity, String.class);

			// Print response for debugging
			System.out.println("Response: " + response.getBody());

			OpenAIResponse openAIResponse = objectMapper.readValue(response.getBody(), OpenAIResponse.class);

			// Access the content
			if (openAIResponse.getChoices() != null && !openAIResponse.getChoices().isEmpty()) {
				OpenAIMessage messageFromAI = openAIResponse.getChoices().get(0).getMessage();
				String content = messageFromAI.getContent();
				System.out.println("Content: " + content);
				String[] questionsArray = content.split(", ");

				try {
					for (String question : questionsArray) {

						// Delay for 5 seconds before each call to handle the To Many Request
						Thread.sleep(20000);

						byte[] generateTextToAudio = generateTextToAudio(question, aiReauestForCrossQuestion.getSound(),
								aiReauestForCrossQuestion.getApiKey());
						String fileName = "audio_" + System.currentTimeMillis() + ".mp3";
						String filePath = audioStoreLcoation + "/" + fileName;
						Files.write(Paths.get(filePath), generateTextToAudio);
						aiResponse.add(AIResponse.builder().question(question).audio(getAudioUrl + fileName).build());
					}
				} catch (Exception e) {
					e.printStackTrace();
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return aiResponse;
	}
}

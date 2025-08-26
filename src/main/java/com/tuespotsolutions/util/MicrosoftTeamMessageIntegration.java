package com.tuespotsolutions.util;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;

import jakarta.mail.internet.MimeMessage;

public class MicrosoftTeamMessageIntegration {
	
	
	public static void sendMicrosoftTeamsMessageAllert( Throwable message) {
		StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        message.printStackTrace(printWriter);
        try {
            
            // Send a POST request to the webhook URL
        	String webhookUrl = "https://tuespotsoution.webhook.office.com/webhookb2/9fe6aba7-4b67-4371-b4bc-15729fd81951@975ec2f1-f0b1-458a-bbd7-ba6adc816104/IncomingWebhook/8e06db10867f435ba9513067e6fa0d42/74cf89bb-955c-49b6-a960-2afb973b1e31";
            String jsonMessage = "{\"text\":\""+stringWriter+"\"}";

            // Create a URL object for the webhook URL
            URL webhookURL = new URL(webhookUrl);

            // Open a connection to the webhook URL
            HttpURLConnection webhookConnection = (HttpURLConnection) webhookURL.openConnection();

            // Set the request method to POST
            webhookConnection.setRequestMethod("POST");
            webhookConnection.setDoOutput(true);

            // Set request headers
            webhookConnection.setRequestProperty("Content-Type", "application/json");
            webhookConnection.setRequestProperty("Content-Length", Integer.toString(jsonMessage.length()));

            // Write the JSON message to the output stream
            try (DataOutputStream outputStream = new DataOutputStream(webhookConnection.getOutputStream())) {
                outputStream.writeBytes(jsonMessage);
                outputStream.flush();
            }

            // Get the HTTP response code for the POST request
            int webhookResponseCode = webhookConnection.getResponseCode();

            // Print the response code for the POST request
            System.out.println("Webhook HTTP Status Code: " + webhookResponseCode);

            if (webhookResponseCode == 200) {
                System.out.println("Message sent successfully!");
            } else {
                System.out.println("Error: Message not sent.");
            }

            // Close the webhook connection
            webhookConnection.disconnect();
      
    } catch (IOException e) {
        e.printStackTrace();
    }
	}

	
	public static void sendMicrosoftTeamsMessageAllertForPaymentConfirmation(String message) {
	
        try {
            
            // Send a POST request to the webhook URL
        	String webhookUrl = "https://tuespotsoution.webhook.office.com/webhookb2/9fe6aba7-4b67-4371-b4bc-15729fd81951@975ec2f1-f0b1-458a-bbd7-ba6adc816104/IncomingWebhook/8e06db10867f435ba9513067e6fa0d42/74cf89bb-955c-49b6-a960-2afb973b1e31";
            String jsonMessage = "{\"text\":\""+message+"\"}";

            // Create a URL object for the webhook URL
            URL webhookURL = new URL(webhookUrl);

            // Open a connection to the webhook URL
            HttpURLConnection webhookConnection = (HttpURLConnection) webhookURL.openConnection();

            // Set the request method to POST
            webhookConnection.setRequestMethod("POST");
            webhookConnection.setDoOutput(true);

            // Set request headers
            webhookConnection.setRequestProperty("Content-Type", "application/json");
            webhookConnection.setRequestProperty("Content-Length", Integer.toString(jsonMessage.length()));

            // Write the JSON message to the output stream
            try (DataOutputStream outputStream = new DataOutputStream(webhookConnection.getOutputStream())) {
                outputStream.writeBytes(jsonMessage);
                outputStream.flush();
            }

            // Get the HTTP response code for the POST request
            int webhookResponseCode = webhookConnection.getResponseCode();

            // Print the response code for the POST request
            System.out.println("Webhook HTTP Status Code: " + webhookResponseCode);

            if (webhookResponseCode == 200) {
                System.out.println("Message sent successfully!");
            } else {
                System.out.println("Error: Message not sent.");
            }

            // Close the webhook connection
            webhookConnection.disconnect();
      
    } catch (IOException e) {
        e.printStackTrace();
    }
	}
	
	
	public static void sendMicrosoftTeamsMessageOfCandidateAppledOnJob(String message) {
		
        try {
            
            // Send a POST request to the webhook URL
        	String webhookUrl = "https://tuespotsoution.webhook.office.com/webhookb2/9fe6aba7-4b67-4371-b4bc-15729fd81951@975ec2f1-f0b1-458a-bbd7-ba6adc816104/IncomingWebhook/1888ee272efe4ac29476b6094beb784d/77bcc8d8-61d4-4dd3-b311-95a54f388fe4";
            String jsonMessage = "{\"text\":\""+message+"\"}";

            // Create a URL object for the webhook URL
            URL webhookURL = new URL(webhookUrl);

            // Open a connection to the webhook URL
            HttpURLConnection webhookConnection = (HttpURLConnection) webhookURL.openConnection();

            // Set the request method to POST
            webhookConnection.setRequestMethod("POST");
            webhookConnection.setDoOutput(true);

            // Set request headers
            webhookConnection.setRequestProperty("Content-Type", "application/json");
            webhookConnection.setRequestProperty("Content-Length", Integer.toString(jsonMessage.length()));

            // Write the JSON message to the output stream
            try (DataOutputStream outputStream = new DataOutputStream(webhookConnection.getOutputStream())) {
                outputStream.writeBytes(jsonMessage);
                outputStream.flush();
            }

            // Get the HTTP response code for the POST request
            int webhookResponseCode = webhookConnection.getResponseCode();

            // Print the response code for the POST request
            System.out.println("Webhook HTTP Status Code: " + webhookResponseCode);

            if (webhookResponseCode == 200) {
                System.out.println("Message sent successfully!");
            } else {
                System.out.println("Error: Message not sent.");
            }

            // Close the webhook connection
            webhookConnection.disconnect();
      
    } catch (IOException e) {
        e.printStackTrace();
    }
	}

}

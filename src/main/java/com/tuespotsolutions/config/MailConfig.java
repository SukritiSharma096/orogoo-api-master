package com.tuespotsolutions.config;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;



@Configuration
public class MailConfig {
	
	
	@Value("${orogoo.mail.host}")
	private String host;
	
	@Value("${orogoo.mail.port}")
	private int port;
	
	@Value("${orogoo.mail.username}")
	private String userName;
	
	@Value("${orogoo.mail.password}")
	private String appPassword;
	
	@Value("${orogoo.two.mail.host}")
	private String hostTwo;
	
	@Value("${orogoo.two.mail.port}")
	private int portTwo;
	
	@Value("${orogoo.two.mail.username}")
	private String userNameTwo;
	
	@Value("${orogoo.two.mail.password}")
	private String appPasswordTwo;
	
	
	
	// Bean for the gmail server
	@Bean
	public JavaMailSender noReplaySender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(userName);
        mailSender.setPassword(appPassword);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        return mailSender;
	}
	
	@Bean
	public JavaMailSender infoSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(hostTwo);
        mailSender.setPort(portTwo);
        mailSender.setUsername(userNameTwo);
        mailSender.setPassword(appPasswordTwo);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        return mailSender;
	}
	

//    @Bean
//    public JavaMailSender javaMailSender() {
//    	JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//        mailSender.setHost("md-in-59.webhostbox.net");
//        mailSender.setPort(465);
//        mailSender.setUsername("no_reply@orogoo.com");
//        mailSender.setPassword("Test@10#10");
//
//        Properties props = mailSender.getJavaMailProperties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.ssl.enable", "true");
//        props.put("mail.smtps.sentitemsfolder", "Sent");
//        props.put("mail.smtps.host", "md-in-59.webhostbox.net");
//        props.put("mail.smtps.port", "465");
//        props.put("mail.smtps.socketFactory.port", "465");
//        props.put("mail.smtps.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
//        props.put("mail.smtps.socketFactory.fallback", "false");
//        props.put("mail.smtp.ssl.checkserveridentity", "false");
//        props.put("mail.smtp.ssl.trust", "*");
//
//        return mailSender;
//    }

//	@Bean
//	public JavaMailSender javaMailSender() {
//		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//		mailSender.setHost("smtp.gmail.com");
//		mailSender.setPort(587);
//		mailSender.setUsername("no_reply@orogoo.com");
//		mailSender.setPassword("Tuespot@100");
//
//		 Properties props = mailSender.getJavaMailProperties();
//	        props.put("mail.transport.protocol", "smtp");
//	        props.put("mail.smtp.auth", "true");
//	        props.put("mail.smtp.starttls.enable", "true");
//	        props.put("mail.smtp.ssl.enable", "false");
//	        props.put("mail.smtps.sentitemsfolder", "Sent");
//	        props.put("mail.smtps.host", "smtp.gmail.com");
//	        props.put("mail.smtps.port", "587");
//	        props.put("mail.smtps.socketFactory.port", "587");
//	        props.put("mail.smtps.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
//	        props.put("mail.smtps.socketFactory.fallback", "false");
//	        props.put("mail.smtp.ssl.checkserveridentity", "true");
//	        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
//
//		return mailSender;
//	}

}

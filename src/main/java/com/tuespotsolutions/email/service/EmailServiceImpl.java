package com.tuespotsolutions.email.service;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import jakarta.activation.DataSource;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;

import org.apache.pdfbox.io.IOUtils;
import org.apache.tika.Tika;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class EmailServiceImpl {

	@Autowired
	private JavaMailSender noReplaySender;

	@Autowired
	private JavaMailSender infoSender;

	@Value("noreplay.mail")
	private String fromNoReplayMail;

	Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

	public void sendSimpleMessage(String to, String subject, String text, String name, String username,
			String password) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			// helper.setCc(fromNoReplayMail);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("text", text);
			velocityContext.put("email", to);
			velocityContext.put("username", username);
			velocityContext.put("password", password);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			p.setProperty("mail.imaps.append", "true");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/company.vm");
			template.merge(velocityContext, stringWriter);
			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);
			helper.setSubject(subject);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

	public void sendSimpleEmailMessage(int otp, String to, String name) {
//		MimeMessage message = noReplaySender.createMimeMessage();
//		MimeMessageHelper helper = new MimeMessageHelper(message);
//		try {
//		
//			helper.setFrom(fromNoReplayMail);
//			helper.setTo(to);
//			VelocityContext velocityContext = new VelocityContext();
//			velocityContext.put("name", name);
//			velocityContext.put("OTP", otp);
//			velocityContext.put("email", to);
//			VelocityEngine engine = new VelocityEngine();
//			StringWriter stringWriter = new StringWriter();	
//			Properties p = new Properties();
//			p.setProperty("resource.loader", "class");
//			p.setProperty("class.resource.loader.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
//			Velocity.init( p );
//			Template template = Velocity.getTemplate("template/SendOtpViaEmail.vm");	
//			template.merge(velocityContext, stringWriter);
//			helper.setFrom("no_reply@orogoo.com");
//			helper.setText(stringWriter.toString(),true);
//			
//			
//			 String htmlContent = stringWriter.toString();
//			 String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo image
//			 String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath); // Use a placeholder in the template to replace with the logo URL
//
//			
//			helper.setSubject("OTP Verification");			
//			helper.setText(htmlContentWithLogo, true);
//			
//			noReplaySender.send(message);
//			System.err.println("mail sended !!");
//			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
//		} catch (Exception e) {
//			e.printStackTrace();
//			logger.info("line no : 46 sendSimpleMessage() method "+ e.getMessage());
//	        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
//
//		}

		try {
			System.out.println("============mail started =============");
			MimeMessagePreparator preparator = new MimeMessagePreparator() {
				public void prepare(MimeMessage mimeMessage) throws Exception {
					MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
					helper.setCc("no_reply@orogoo.com");
					helper.setFrom("no_reply@orogoo.com");
					helper.setTo(to);
					helper.setCc("no_reply@orogoo.com");
					VelocityContext velocityContext = new VelocityContext();
					velocityContext.put("name", name);
					velocityContext.put("OTP", otp);
					velocityContext.put("email", to);
					VelocityEngine engine = new VelocityEngine();
					StringWriter stringWriter = new StringWriter();
					Properties p = new Properties();
					p.setProperty("resource.loader", "class");
					p.setProperty("class.resource.loader.class",
							"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
					Velocity.init(p);
					Template template = Velocity.getTemplate("template/SendOtpViaEmail.vm");
					template.merge(velocityContext, stringWriter);
					helper.setSubject("OTP Verification");
					String htmlContent = stringWriter.toString();
					String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of
																							// your logo image
					String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath); // Use a placeholder in
																									// the template to
																									// replace with the
																									// logo URL
					helper.setText(htmlContentWithLogo, true);
				}
			};
			noReplaySender.send(preparator);

			System.err.println("Mail sent!! ******");
			logger.info("line no : 43 sendSimpleMessage() method, message: mail sent");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	public void sendEmailMessageOnForgotPassword(int otp, String to, String name) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			// helper.setCc(fromNoReplayMail);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("OTP", otp);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/forget.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("OTP Verification");
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

	public void sendEmailMessageOnPackageExpire(String to, String expireDate, String userName, String packageName) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		System.out.println("sechduler running!!");
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("packageName", packageName);
			velocityContext.put("expireDate", expireDate);
			velocityContext.put("name", userName);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/packagecompanyexp.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);
			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);
			helper.setSubject("Package Expire");
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

	public void sendInterviewInviteMailToCandidate(String name, String interViewLink, String to, String subject,
			String bodyMessage) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("link", interViewLink);
			velocityContext.put("email", to);
			velocityContext.put("body", bodyMessage);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/interviewInvite.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject(subject);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	/*
	 * Interview Invite to applied Job By Candiate
	 * 
	 */
	public void sendInviteMailToCandidate(String to, String subject, String bodyMessage) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("body", bodyMessage);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/reminderInterviewMail.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject(subject);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	public void sendInterviewUnscheduleMailToCandidate(String name, String to) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/unscheduleInterview.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);
			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("[CANCELED] Orogoo General Interview : " + name);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	public void sendRegistedEmail(String to, String subject, String text, String name, String username,
			String password) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("text", text);
			velocityContext.put("email", to);
			velocityContext.put("username", username);
			velocityContext.put("password", password);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/registered.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);
			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);
			helper.setSubject("Registerd Successfully : " + name);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	public void jobPostSendMailToCompany(String to, String jobName, String name) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			// helper.setFrom(fromNoReplayMail);
			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			// helper.setCc(fromNoReplayMail);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("jobName", jobName);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/jobpost.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("Job Posted : " + jobName);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	public void jobStatusSendMailToCompany(String to, String jobName, String name, String jobStatus,
			String statusColor) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);

			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("jobName", jobName);
			velocityContext.put("jobStatus", jobStatus);
			velocityContext.put("statusColor", statusColor);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/jobstatus.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("Job Status Changed : " + jobName);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}
	}

	public void sendEmailMessageJobApply(String to, String candidateName, String jobName) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {

			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("CandidateName", candidateName);
			velocityContext.put("JobName", jobName);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/Candidatejobapplyfor.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("OTP Verification");
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

	public void sendEmailMessagePackage(String to, String candidateName, String days) {
		MimeMessage message = noReplaySender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);
		try {
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			helper.setTo(to);
			// helper.setCc(fromNoReplayMail);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("CandidateName", candidateName);
			velocityContext.put("days", days);
			velocityContext.put("email", to);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/packagecompany.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			helper.setSubject("Package Detail");
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("package mail sended !!");
			logger.info("line no : 345 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

//=================== send mail to company with attachment of candidate resume zip ============================

	public void sendEmailToCompanyWithResumeListZipAttachemt(String to, String name, String subject, String mailContent,
			List<String> attachementUrl) {
		MimeMessage message = noReplaySender.createMimeMessage();

		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			// helper.setFrom(fromNoReplayMail);
			helper.setTo(to);
			helper.setCc("no_reply@orogoo.com");
			helper.setFrom("no_reply@orogoo.com");
			// helper.setCc(fromNoReplayMail);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("mailContent", mailContent);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/mailtocompany.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("no_reply@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			// Create a zip file and add PDF files to it
			ByteArrayOutputStream zipStream = new ByteArrayOutputStream();
			try (ZipOutputStream zipOut = new ZipOutputStream(zipStream)) {
				for (int i = 0; i < attachementUrl.size(); i++) {
					String pdfUrl = attachementUrl.get(i);

					// Create a ZipEntry for each PDF file
					ZipEntry zipEntry = new ZipEntry("candidateResume" + (i + 1) + ".pdf");
					zipOut.putNextEntry(zipEntry);

					// Fetch the content of the PDF file
					byte[] pdfContent = fetchPdfContent(pdfUrl);

					// Write the content to the zip file
					zipOut.write(pdfContent, 0, pdfContent.length);
					zipOut.closeEntry();
				}
			}

			// Attach the zip file to the email
			byte[] zipBytes = zipStream.toByteArray();
			DataSource source = new ByteArrayDataSource(zipBytes, "application/zip");
			helper.addAttachment("candidateResumes.zip", source);

			helper.setSubject(subject);
			helper.setText(htmlContentWithLogo, true);
			noReplaySender.send(message);
			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

		}

	}

	public int sendEmailToCompanyWithResumeListAttachemt(String to, String name, String subject, String mailContent,
			List<String> attachementUrls) {
		MimeMessage message = infoSender.createMimeMessage();

		try {
			logger.info("Mail ready to send == AcctualEmail : " + to + " === companyName : " + name
					+ " ====== Subject : " + subject + " ==== Message : " + mailContent + " == resume list : "
					+ attachementUrls.toString());
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setCc("info@orogoo.com");
			helper.setFrom("info@orogoo.com");
			helper.setTo(to);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("mailContent", mailContent);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/mailtocompany.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("info@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

			// Attach files to the email
			for (int i = 0; i < attachementUrls.size(); i++) {
				String fileUrl = attachementUrls.get(i);
				byte[] fileContent = fetchPdfContent(fileUrl);
				String fileName = determineFileName(fileUrl);

				logger.info(" fileName line no 618 : " + fileName);

				// Attach the file to the email
				DataSource source = new ByteArrayDataSource(fileContent, determineFileType(fileContent));

				System.out.println("file Name : " + i + " == " + fileName);
				logger.info("file Name : " + i + " == " + fileName);
				helper.addAttachment(fileName, source);
			}

			helper.setSubject(subject);
			helper.setText(htmlContentWithLogo, true);
			logger.info("message :=> " + message.toString());
			infoSender.send(message);

			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return 2;
		}

	}
	
	
	public int sendEmailToCompanyWithResumeListAttachemt(String[] to, String[] cc, String[] bcc, String name, String subject, String mailContent,
	        List<String> attachementUrls) {
	    MimeMessage message = infoSender.createMimeMessage();

	    try {
	        logger.info("Mail ready to send == AcctualEmail : " + Arrays.toString(to) + " === companyName : " + name
	                + " ====== Subject : " + subject + " ==== Message : " + mailContent + " == resume list : "
	                + attachementUrls.toString());
	        MimeMessageHelper helper = new MimeMessageHelper(message, true);

	        // Prepare CC
	        String[] ccArray = (cc != null && cc.length > 0) ? Arrays.copyOf(cc, cc.length + 1) : new String[1];
	        if (cc != null && cc.length > 0) {
	            System.arraycopy(cc, 0, ccArray, 0, cc.length);
	        }
	        ccArray[ccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setCc(ccArray);

	        // Prepare BCC
	        String[] bccArray = (bcc != null && bcc.length > 0) ? Arrays.copyOf(bcc, bcc.length + 1) : new String[1];
	        if (bcc != null && bcc.length > 0) {
	            System.arraycopy(bcc, 0, bccArray, 0, bcc.length);
	        }
	        bccArray[bccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setBcc(bccArray);

	        helper.setFrom("info@orogoo.com");
	        helper.setTo(to);

	        VelocityContext velocityContext = new VelocityContext();
	        velocityContext.put("name", name);
	        velocityContext.put("mailContent", mailContent);
	        VelocityEngine engine = new VelocityEngine();
	        StringWriter stringWriter = new StringWriter();
	        Properties p = new Properties();
	        p.setProperty("resource.loader", "class");
	        p.setProperty("class.resource.loader.class",
	                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
	        Velocity.init(p);
	        Template template = Velocity.getTemplate("template/mailtocompany.vm");
	        template.merge(velocityContext, stringWriter);
	        helper.setText(stringWriter.toString(), true);

	        String htmlContent = stringWriter.toString();
	        String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
	        String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

	        // Attach files to the email
	        for (String fileUrl : attachementUrls) {
	            byte[] fileContent = fetchPdfContent(fileUrl);
	            String fileName = determineFileName(fileUrl);
	            logger.info("fileName line no 618 : " + fileName);

	            // Attach the file to the email
	            DataSource source = new ByteArrayDataSource(fileContent, determineFileType(fileContent));
	            helper.addAttachment(fileName, source);
	        }

	        helper.setSubject(subject);
	        helper.setText(htmlContentWithLogo, true);
	        logger.info("message :=> " + message.toString());
	        infoSender.send(message);

	        System.err.println("mail sent !!");
	        logger.info("line no : 43 sendSimpleMessage() method, message : mail sent");
	        return 1;
	    } catch (Exception e) {
	        e.printStackTrace();
	        logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
	        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
	        return 2;
	    }
	}
	
	
	
	public int sendManuallyEmailToCompanyWithResumeListAttachemt(String[] to, String[] cc, String[] bcc, String name, String subject, String mailContent,
	        List<String> attachementUrls) {
	    MimeMessage message = infoSender.createMimeMessage();

	    try {
	        logger.info("Mail ready to send == AcctualEmail : " + Arrays.toString(to) + " === companyName : " + name
	                + " ====== Subject : " + subject + " ==== Message : " + mailContent + " == resume list : "
	                + attachementUrls.toString());
	        MimeMessageHelper helper = new MimeMessageHelper(message, true);

	        // Prepare CC
	        String[] ccArray = (cc != null && cc.length > 0) ? Arrays.copyOf(cc, cc.length + 1) : new String[1];
	        if (cc != null && cc.length > 0) {
	            System.arraycopy(cc, 0, ccArray, 0, cc.length);
	        }
	        ccArray[ccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setCc(ccArray);

	        // Prepare BCC
	        String[] bccArray = (bcc != null && bcc.length > 0) ? Arrays.copyOf(bcc, bcc.length + 1) : new String[1];
	        if (bcc != null && bcc.length > 0) {
	            System.arraycopy(bcc, 0, bccArray, 0, bcc.length);
	        }
	        bccArray[bccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setBcc(bccArray);

	        helper.setFrom("info@orogoo.com");
	        helper.setTo(to);

	        VelocityContext velocityContext = new VelocityContext();
	        velocityContext.put("name", name);
	        velocityContext.put("subject", subject);
	        velocityContext.put("mailContent", mailContent);
	        VelocityEngine engine = new VelocityEngine();
	        StringWriter stringWriter = new StringWriter();
	        Properties p = new Properties();
	        p.setProperty("resource.loader", "class");
	        p.setProperty("class.resource.loader.class",
	                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
	        Velocity.init(p);
	        Template template = Velocity.getTemplate("template/mailtocompany.vm");
	        template.merge(velocityContext, stringWriter);
	        helper.setText(stringWriter.toString(), true);

	        String htmlContent = stringWriter.toString();
	        String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
	        String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);

	        // Attach files to the email
	        for (String fileUrl : attachementUrls) {
	            byte[] fileContent = fetchPdfContent(fileUrl);
	            String fileName = determineFileName(fileUrl);
	            logger.info("fileName line no 618 : " + fileName);

	            // Attach the file to the email
	            DataSource source = new ByteArrayDataSource(fileContent, determineFileType(fileContent));
	            helper.addAttachment(fileName, source);
	        }

	        helper.setSubject(subject);
	        helper.setText(htmlContentWithLogo, true);
	        logger.info("message :=> " + message.toString());
	        infoSender.send(message);

	        System.err.println("mail sent !!");
	        logger.info("line no : 43 sendSimpleMessage() method, message : mail sent");
	        return 1;
	    } catch (Exception e) {
	        e.printStackTrace();
	        logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
	        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
	        return 2;
	    }
	}
	

	private String determineFileType(byte[] fileContent) {
		Tika tika = new Tika();

		// Detect the MIME type of the file based on its content
		String mimeType = "N/A";

		try {
			logger.info("line no : 653 determineFileType()");
			mimeType = tika.detect(fileContent);
		} catch (Exception e) {
			logger.info("line no : 656 determineFileType() " + e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			// TODO: handle exception
		}

		return mimeType;
	}

	private String determineFileName(String fileUrl) {
		try {
			// Parse the URL
			URL url = new URL(fileUrl);

			// Get the path from the URL
			String path = url.getPath();

			// Extract the file name from the path
			String fileName = path.substring(path.lastIndexOf('/') + 1);
			logger.info(" determineFileName line no 676 " + fileName);
			return fileName;
		} catch (Exception e) {
			// Handle URL parsing exceptions, if any
			logger.info(" determineFileName line no 680 " + e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return "unknownFileName"; // Default or placeholder name
		}
	}

	private byte[] fetchPdfContent(String pdfUrl) throws IOException {
		// Use a library or method to fetch the content of the PDF file from the given
		// URL
		// For example, you can use Apache HttpClient or another suitable library
		// Here, I'm using java.net.URL to demonstrate, but you may need to adjust based
		// on your actual setup
		URL url = new URL(pdfUrl);
		try (InputStream in = url.openStream()) {
			logger.info(" fetchPdfContent line no 678 ");
			return IOUtils.toByteArray(in);
		} catch (Exception e) {
			logger.info(" fetchPdfContent line no 681 " + e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;
	}

	public int sendEmailToCompanyWithResumeListAttachemt(String to, String name, List<String> attachementUrls, String jobUrl, String jobTitle) {
		MimeMessage message = infoSender.createMimeMessage();
		try {
			logger.info("Mail ready to send == AcctualEmail : " + to + " === companyName : " + name
					+ " ====== resume list : " + attachementUrls.toString());
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setCc("info@orogoo.com");
			helper.setBcc("info@orogoo.com");
			helper.setFrom("info@orogoo.com");
			helper.setTo(to.contains("orogoo.com") ? "info@orogoo.com" : to);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("jobTitle", jobTitle);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/sentMailToCompanyWithResume.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("info@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);
			String htmlContentWithJobLink = htmlContent.replace("{{jobUrl}}", jobUrl);

			// Attach files to the email
			for (int i = 0; i < attachementUrls.size(); i++) {
				String fileUrl = attachementUrls.get(i);
				byte[] fileContent = fetchPdfContent(fileUrl);
				String fileName = determineFileName(fileUrl);

				logger.info(" fileName line no 618 : " + fileName);

				// Attach the file to the email
				DataSource source = new ByteArrayDataSource(fileContent, determineFileType(fileContent));
				helper.addAttachment(fileName, source);
			}

			helper.setSubject("Top Candidates for Your "+jobTitle);
			helper.setText(htmlContentWithLogo, true);
			helper.setText(htmlContentWithJobLink, true);
			logger.info("message :=> " + message.toString());
			infoSender.send(message);

			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return 2;
		}

	}
	
	
	public int sendEmailToCompanyWithResumeListAttachemt(String[] to, String[] cc, String[] bcc, String name, List<String> attachementUrls, String jobUrl, String jobTitle) {
		MimeMessage message = infoSender.createMimeMessage();
		try {
			logger.info("Mail ready to send == AcctualEmail : " + to + " === companyName : " + name
					+ " ====== resume list : " + attachementUrls.toString());
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			 // Prepare CC
	        String[] ccArray = (cc != null && cc.length > 0) ? Arrays.copyOf(cc, cc.length + 1) : new String[1];
	        if (cc != null && cc.length > 0) {
	            System.arraycopy(cc, 0, ccArray, 0, cc.length);
	        }
	        ccArray[ccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setCc(ccArray);

	        // Prepare BCC
	        String[] bccArray = (bcc != null && bcc.length > 0) ? Arrays.copyOf(bcc, bcc.length + 1) : new String[1];
	        if (bcc != null && bcc.length > 0) {
	            System.arraycopy(bcc, 0, bccArray, 0, bcc.length);
	        }
	        bccArray[bccArray.length - 1] = "info@orogoo.com"; // Always add info@orogoo.com
	        helper.setBcc(bccArray);
			helper.setFrom("info@orogoo.com");
			helper.setTo(to);
			VelocityContext velocityContext = new VelocityContext();
			velocityContext.put("name", name);
			velocityContext.put("jobTitle", jobTitle);
			VelocityEngine engine = new VelocityEngine();
			StringWriter stringWriter = new StringWriter();
			Properties p = new Properties();
			p.setProperty("resource.loader", "class");
			p.setProperty("class.resource.loader.class",
					"org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
			Velocity.init(p);
			Template template = Velocity.getTemplate("template/sentMailToCompanyWithResume.vm");
			template.merge(velocityContext, stringWriter);
			helper.setFrom("info@orogoo.com");
			helper.setText(stringWriter.toString(), true);

			String htmlContent = stringWriter.toString();
			String logoPath = "https://appts.in/jobportalEmailLogo/logoOrogoo.png"; // Replace with the URL of your logo
																					// image
			String htmlContentWithLogo = htmlContent.replace("{{LOGO_PATH}}", logoPath);
			String htmlContentWithJobLink = htmlContent.replace("{{jobUrl}}", jobUrl);

			// Attach files to the email
			for (int i = 0; i < attachementUrls.size(); i++) {
				String fileUrl = attachementUrls.get(i);
				byte[] fileContent = fetchPdfContent(fileUrl);
				String fileName = determineFileName(fileUrl);

				logger.info(" fileName line no 618 : " + fileName);

				// Attach the file to the email
				DataSource source = new ByteArrayDataSource(fileContent, determineFileType(fileContent));
				helper.addAttachment(fileName, source);
			}

			helper.setSubject("Top Candidates for Your "+jobTitle);
			helper.setText(htmlContentWithLogo, true);
			helper.setText(htmlContentWithJobLink, true);
			logger.info("message :=> " + message.toString());
			infoSender.send(message);

			System.err.println("mail sended !!");
			logger.info("line no : 43 sendSimpleMessage() method, message : mail sended");
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("line no : 46 sendSimpleMessage() method " + e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return 2;
		}

	}

}

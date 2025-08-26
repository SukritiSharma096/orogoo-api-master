package com.tuespotsolutions.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.models.CompanyRequest;
import com.tuespotsolutions.service.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.OtpProcessNotCompleteException;
import com.tuespotsolutions.customexception.ResetPasswordConformPasswordNotMatchException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.RegistrationOtp;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.models.ForgotPasswordReciveEmailModel;
import com.tuespotsolutions.models.OtpConfirmedRequest;
import com.tuespotsolutions.models.ResetPasswordModel;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.RegistrationOtpRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.ForgotPasswordService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;
import com.tuespotsolutions.util.OtpSender;

@Service
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private RegistrationOtpRepository registrationOtpRepository;
	
	@Autowired
	EmailServiceImpl emailServiceImpl;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	KafkaProducerService kafkaProducerService;

	@Override
	public Map<String, String> forgotPasswordReviceEmail(
			ForgotPasswordReciveEmailModel forgotPasswordReciveEmailModel) {
		Map<String, String> map = new HashMap<String, String>();
          try {
		if (forgotPasswordReciveEmailModel.getChooseFlag().equalsIgnoreCase(ConstantConfiguration.COMPANY)) {

			User companyUser = this.userRepository
					.findByEmailAndUserType(forgotPasswordReciveEmailModel.getEmail(), ConstantConfiguration.COMPANY)
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));
			Company companyDetail = this.companyRepository.findById(companyUser.getTypeId())
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));
			Optional<RegistrationOtp> findByUserIdAndUserType = this.registrationOtpRepository
					.findByUserIdAndUserType(companyUser.getId(), ConstantConfiguration.COMPANY);
			if(findByUserIdAndUserType.isPresent()) {
				int otp = new Random().nextInt(900000) + 100000;
			//	String sendOtpSms = OtpSender.sendOtpSms(companyDetail.getMobileNumber(), "Job Solutions", otp + "");

				publishOtpMailContentToKafka(companyUser, otp);

				String sendOtpSms = otp+"";
				java.util.Date utilDate = new java.util.Date();
				java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
				findByUserIdAndUserType.get().setOtp(otp+"");
				findByUserIdAndUserType.get().setOtpRefrenceId(sendOtpSms);
				findByUserIdAndUserType.get().setModifiedOn(sqlDate);
				RegistrationOtp otpResp = registrationOtpRepository.save(findByUserIdAndUserType.get());
				map.put("message", "You have recieved your otp on this number : " + companyDetail.getMobileNumber());
				map.put("otpId", otpResp.getId() + "");

				return map;
			}else {
				int otp = new Random().nextInt(900000) + 100000;
				//	String sendOtpSms = OtpSender.sendOtpSms(companyDetail.getMobileNumber(), "Job Solutions", otp + "");

				publishOtpMailContentToKafka(companyUser, otp);

				String sendOtpSms = otp+"";
				java.util.Date utilDate = new java.util.Date();
				java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
				RegistrationOtp registrationOtp = new RegistrationOtp();
				registrationOtp.setOtp(otp + "");
				registrationOtp.setOtpRefrenceId(sendOtpSms);
				registrationOtp.setUserId(companyUser.getId());
				registrationOtp.setUserType(ConstantConfiguration.COMPANY);
				registrationOtp.setCreatedOn(sqlDate);
				registrationOtp.setModifiedOn(sqlDate);
				RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp);
				map.put("message", "You have recieved your otp on Email : "+companyDetail.getEmail());
				//map.put("message", "You have recieved your otp on this number : " + companyDetail.getMobileNumber());
				map.put("otpId", otpResp.getId() + "");
				return map;
			}
		}

		if (forgotPasswordReciveEmailModel.getChooseFlag().equalsIgnoreCase(ConstantConfiguration.CANDIDATE)) {

			User candidateUser = this.userRepository
					.findByEmailAndUserType(forgotPasswordReciveEmailModel.getEmail(), ConstantConfiguration.CANDIDATE)
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));
			Candidate candidateData = this.candidateRepository.findById(candidateUser.getTypeId())
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));
			int otp = new Random().nextInt(900000) + 100000;
			//	String sendOtpSms = OtpSender.sendOtpSms(companyDetail.getMobileNumber(), "Job Solutions", otp + "");

			publishOtpMailContentToKafka(candidateData, otp);

			String sendOtpSms = otp+"";
			java.util.Date utilDate = new java.util.Date();
			java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
			RegistrationOtp registrationOtp = new RegistrationOtp();
			registrationOtp.setOtp(otp + "");
			registrationOtp.setOtpRefrenceId(sendOtpSms);
			registrationOtp.setUserId(candidateUser.getId());
			registrationOtp.setUserType(ConstantConfiguration.CANDIDATE);
			registrationOtp.setCreatedOn(sqlDate);
			registrationOtp.setModifiedOn(sqlDate);
			RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp);
			map.put("message", "You have recieved your otp on Email : "+candidateData.getEmail());
			//map.put("message", "You have recieved your otp on this number : " + candidateData.getMobileNumber());
			map.put("otpId", otpResp.getId() + "");

			return map;
		}
		map.put("message", "Please choose at least one from COMPANY/CANDIDATE");
		
  		} catch (Exception e) {
  		}
		return map;

	}

	private void publishOtpMailContentToKafka(User companyUser, int otp) {
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("otp", otp +"");
			emailContent.put("email", companyUser.getEmail());
			emailContent.put("userName", companyUser.getUsername());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.OTP_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	private void publishOtpMailContentToKafka(Candidate candidateData, int otp) {
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("otp", otp +"");
			emailContent.put("email", candidateData.getEmail());
			emailContent.put("userName", candidateData.getUsername());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.OTP_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public Map<String, String> receiveOtp(OtpConfirmedRequest confirmedRequest) {
		Map<String, String> map = new HashMap<String, String>();
		try {
		RegistrationOtp otp = registrationOtpRepository.findById(confirmedRequest.getOtpId())
				.orElseThrow(() -> new ResourceNotFoundException("Expire Otp. Please Try Again."));
		if (Integer.parseInt(otp.getOtp()) == Integer.parseInt(confirmedRequest.getOtp())) {
			registrationOtpRepository.delete(otp);
			map.put("message", "OTP Success");
			return map;
		} else {
			map.put("message", "Wrong OTP. Please Try again");
		}
		} catch (Exception e) {
	        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
			return map;
		

	}

	@Override
	public Map<String, String> resetPassword(ResetPasswordModel resetPassword) {
		Map<String, String> map = new HashMap<String, String>();
         try {
		java.util.Date utilDate = new java.util.Date();
		java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
		
		if (resetPassword.getChooseFlag().equalsIgnoreCase(ConstantConfiguration.COMPANY)) {

			if (!resetPassword.getResetPassword().equals(resetPassword.getConformPassword())) {
				throw new ResetPasswordConformPasswordNotMatchException(
						"Conform password is not mateched with reset password");
			}

			User companyUser = this.userRepository
					.findByEmailAndUserType(resetPassword.getEmail(), ConstantConfiguration.COMPANY)
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));

			Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
					.findByUserIdAndUserType(companyUser.getId(), ConstantConfiguration.COMPANY);

			if (findByUserIdAndUserType.isPresent()) {
				throw new OtpProcessNotCompleteException(
						"Otp Verification is pending. Kindly complete the otp verification.");
			} else {
				companyUser.setModifiedOn(sqlDate);
				companyUser.setPassword(passwordEncoder.encode(resetPassword.getResetPassword()));
				this.userRepository.save(companyUser);
				map.put("message", "Password has been set successfully");
				return map;
			}

		}

		if (resetPassword.getChooseFlag().equalsIgnoreCase(ConstantConfiguration.CANDIDATE)) {
			if (!resetPassword.getResetPassword().equals(resetPassword.getConformPassword())) {
				throw new ResetPasswordConformPasswordNotMatchException(
						"Conform password is not mateched with reset password");
			}

			User candidateUser = this.userRepository
					.findByEmailAndUserType(resetPassword.getEmail(), ConstantConfiguration.CANDIDATE)
					.orElseThrow(() -> new ResourceNotFoundException("Wrong email ! Try again"));

			Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
					.findByUserIdAndUserType(candidateUser.getId(), ConstantConfiguration.CANDIDATE);

			if (findByUserIdAndUserType.isPresent()) {
				throw new OtpProcessNotCompleteException(
						"Otp Verification is pending. Kindly complete the otp verification.");
			} else {
				candidateUser.setPassword(passwordEncoder.encode(resetPassword.getResetPassword()));
				candidateUser.setModifiedOn(sqlDate);
				this.userRepository.save(candidateUser);
				map.put("message", "Password has been set successfully");
				return map;
			}
		}

		map.put("message", "Please choose at least one from COMPANY/CANDIDATE");
		
 		} catch (Exception e) {
           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
 		}
		return map;
	}

}

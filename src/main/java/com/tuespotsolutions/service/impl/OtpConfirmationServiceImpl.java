package com.tuespotsolutions.service.impl;


import java.text.SimpleDateFormat;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.models.SendInviteByCompany;
import com.tuespotsolutions.service.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.customexception.WrongOtpException;
import com.tuespotsolutions.entity.AssignedPackages;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.Packages;
import com.tuespotsolutions.entity.RegistrationOtp;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.models.CandidateRegistrationResponse;
import com.tuespotsolutions.models.CompanyResponse;
import com.tuespotsolutions.models.OtpConfirmedRequest;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.RegistrationOtpRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.OtpConfirmationService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class OtpConfirmationServiceImpl implements OtpConfirmationService {

	@Autowired
	private RegistrationOtpRepository registrationOtpRepository;
	
	@Autowired 
	private CompanyRepository companyRepository;
	
	@Autowired
	private CandidateRepository candidateRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private PackagesRepository packagesRepository;
	
	@Autowired
	private AssignedPackagesRepository assignedPackagesRepository;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	KafkaProducerService kafkaProducerService;

	@Override
	public CompanyResponse otpConfirmation(OtpConfirmedRequest confirmedRequest) {
		CompanyResponse companyResponse = new CompanyResponse();
		try {
		RegistrationOtp otp = this.registrationOtpRepository.findById(confirmedRequest.getOtpId()).orElseThrow(
				() -> new ResourceNotFoundException("Resource Not Found with id : " + confirmedRequest.getOtpId()));
		if(otp.getOtp().equalsIgnoreCase(confirmedRequest.getOtp())){		
			Company company = this.companyRepository.findById(otp.getUserId()).orElseThrow(
					() -> new ResourceNotFoundException("Company Not Found with id : " +otp.getUserId()));
			
			company.setStatus(true);	
			Company save = this.companyRepository.save(company);	
			if(save.isStatus()) {
				
				User existUser = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, save.getId()).orElseThrow(
						() -> new ResourceNotFoundException("User Not Found with UserId : " + save.getId()+" and User Type : "+ ConstantConfiguration.COMPANY));
				existUser.setStatus(true);
				
				java.util.Date utilDate = new java.util.Date();
				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat  timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				String format = timeStamp.format(utilDate.getTime());
				
//				Packages packages = this.packagesRepository.findById(1L)
//						.orElseThrow(() -> new ResourceNotFoundException("Free Pacakge is not exist"));
//				
				
				 Optional<Packages> andDefaultPackage = this.packagesRepository.findByCompanyAndDefaultPackage(true, true);				 
				 if(!andDefaultPackage.isPresent()) {
					 
				 }else {
					 Packages packages = andDefaultPackage.get();
					 Calendar c = Calendar.getInstance();
						c.setTime(new Date()); // Using today's date
						c.add(Calendar.DATE, packages.getDays()); 
						String endDate = timeStamp.format(c.getTime());
						AssignedPackages assignedPackages = new AssignedPackages();
						assignedPackages.setAssignDate(format);
						assignedPackages.setAssignedDays(packages.getDays());
						assignedPackages.setEndDate(endDate);
						assignedPackages.setPackageId(packages.getId());
						assignedPackages.setPendingDays(packages.getDays());
						assignedPackages.setStatus(true);
						assignedPackages.setUserId(existUser.getId());
						assignedPackages.setUserType(ConstantConfiguration.COMPANY);
						this.assignedPackagesRepository.save(assignedPackages);

					     publishEmailMessagePackage(save, packages);
				 }
				 
				this.registrationOtpRepository.delete(otp);

				publishRegistrationMail(existUser);

				companyResponse.setEmail(company.getEmail());
				companyResponse.setId(company.getId());
				companyResponse.setMobileNumber(company.getMobileNumber());
				companyResponse.setName(company.getName());
				
			}
		}else {
			throw new WrongOtpException("Wrong Otp : "+confirmedRequest.getOtp());
		}
		
		} catch (Exception e) {
          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyResponse;
	}

	private void publishRegistrationMail(User existUser)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("email", existUser.getEmail());
			emailContent.put("subject", "Regarding: Registration");
			emailContent.put("message", "You are registered on Job Solutions as below username");
			emailContent.put("name", existUser.getApplicantName());
			emailContent.put("userName", existUser.getUsername());
			emailContent.put("password", existUser.getPassword());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.REGISTRATION_EMAIL.name());
			String emailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(emailJson);
		}catch(Exception e)
		{
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	private void publishEmailMessagePackage(Company save, Packages packages)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("email", save.getEmail());
			emailContent.put("name", save.getName());
			emailContent.put("packageDays", packages.getDays()+"");
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.PACKAGE_DETAIL.name());
			String emailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(emailJson);
		}catch(Exception e)
		{
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public CandidateRegistrationResponse otpConfirmationForCandidate(OtpConfirmedRequest confirmedRequest) {
		CandidateRegistrationResponse candidateRegistrationResponse = new CandidateRegistrationResponse();
		try {
		RegistrationOtp otp = this.registrationOtpRepository.findById(confirmedRequest.getOtpId()).orElseThrow(
				() -> new ResourceNotFoundException("Resource Not Found with id : " + confirmedRequest.getOtpId()));
		if(otp.getOtp().equalsIgnoreCase(confirmedRequest.getOtp())){
			Candidate candidate = this.candidateRepository.findById(otp.getUserId()).orElseThrow(
					() -> new ResourceNotFoundException("Company Not Found with id : " +otp.getUserId()));
			
			candidate.setStatus(true);
			Candidate save = this.candidateRepository.save(candidate);
			if(save.isStatus()) {
				User existUser = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, save.getId()).orElseThrow(
						() -> new ResourceNotFoundException("User Not Found with UserId : " + save.getId()+" and User Type : "+ ConstantConfiguration.COMPANY));
				existUser.setStatus(true);
			
				
				java.util.Date utilDate = new java.util.Date();
				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat  timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				String format = timeStamp.format(utilDate.getTime());
				
			  Optional<Packages> findByCandidateAndDefaultPackage = this.packagesRepository.findByCandidateAndDefaultPackage(true, true);
					
			  if(!findByCandidateAndDefaultPackage.isPresent()) {
				 
			  }else {
				  Packages packages = findByCandidateAndDefaultPackage.get();
				  Calendar c = Calendar.getInstance();
					c.setTime(new Date()); // Using today's date
					c.add(Calendar.DATE, packages.getDays()); 
					String endDate = timeStamp.format(c.getTime());
					AssignedPackages assignedPackages = new AssignedPackages();
					assignedPackages.setAssignDate(format);
					assignedPackages.setAssignedDays(packages.getDays());
					assignedPackages.setEndDate(endDate);
					assignedPackages.setPackageId(packages.getId());
					assignedPackages.setPendingDays(packages.getDays());
					assignedPackages.setStatus(true);
					assignedPackages.setUserId(existUser.getId());
					assignedPackages.setUserType(ConstantConfiguration.CANDIDATE);
					this.assignedPackagesRepository.save(assignedPackages);
					this.userRepository.save(existUser);

				     publishEmailMessagePackage(save, packages);
			  }
				
				this.registrationOtpRepository.delete(otp);

				publishRegistrationMail(existUser);

				candidateRegistrationResponse.setEmail(candidate.getEmail());
				candidateRegistrationResponse.setId(candidate.getId());
				candidateRegistrationResponse.setMobileNumber(candidate.getMobileNumber());
				candidateRegistrationResponse.setName(candidate.getName());
			}
		}else {
			throw new WrongOtpException("Wrong Otp : "+confirmedRequest.getOtp());
		}	
		} catch (Exception e) {
	          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateRegistrationResponse;
	}

	private void publishEmailMessagePackage(Candidate save, Packages packages)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("email", save.getEmail());
			emailContent.put("name", "User");
			emailContent.put("packageDays", packages.getDays()+"");
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.PACKAGE_DETAIL.name());
			String emailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(emailJson);
		}catch(Exception e)
		{
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

}

package com.tuespotsolutions.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.models.*;
import com.tuespotsolutions.repository.*;
import com.tuespotsolutions.service.KafkaProducerService;
import com.tuespotsolutions.util.*;
import org.apache.commons.collections.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.FieldAlreadyExistException;
import com.tuespotsolutions.customexception.OtpNotSendedException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.AssignedPackages;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.District;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.JobFilter;
import com.tuespotsolutions.entity.Packages;
import com.tuespotsolutions.entity.RegistrationOtp;
import com.tuespotsolutions.entity.Roles;
import com.tuespotsolutions.entity.State;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CityRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.DistrictRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobFilterRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.RegistrationOtpRepository;
import com.tuespotsolutions.repository.RolesRepository;
import com.tuespotsolutions.repository.StateRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.CompanyRegistrationService;
import com.tuespotsolutions.specifications.CompanySpecification;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.DateUtils;
import com.tuespotsolutions.util.FileUpload;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

import static com.tuespotsolutions.util.ConstantConfiguration.IS_OROGOO;

@Service
public class CompanyRegistrationServiceImpl implements CompanyRegistrationService {

	Logger logger = LoggerFactory.getLogger(CompanyRegistrationServiceImpl.class);

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private StateRepository stateRepository;

	@Autowired
	private DistrictRepository districtRepository;

	@Autowired
	private CityRepository cityRepository;

	@Autowired
	private RolesRepository rolesRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	RegistrationOtpRepository registrationOtpRepository;

	@Autowired
	private PackagesRepository packagesRepository;

	@Autowired
	private AssignedPackagesRepository assignedPackagesRepository;

	@Autowired
	private CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	private CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	private JobFilterRepository jobFilterRepository;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private JobAppliedRepository jobAppliedRepository;

	@Autowired
	private InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	KafkaProducerService kafkaProducerService;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${application.bucket.name}")
	private String bucketName;

	@Value("${file.upload.path}")
	private String fileUploadUrl;

	@Value("${file.get.url}")
	private String fileGetUrl;

	@Value("${company.otp.email.flag}")
	private boolean optEamilFlag;

	@Override
	public Map<String, String> registerCompany(CompanyRequest companyRequest) {

		@SuppressWarnings("unchecked")
		Map<String, String> map = new HashedMap();
		try {
			// Check if the Storage Preference is active (either LOCAL or S3)
			boolean isS3Active = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.S3, true)
					.isPresent();
			boolean isLocalActive = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.LOCAL, true)
					.isPresent();

			CheckEmailExsits(companyRequest);

			// existsByMobileNumber(companyRequest);

			if (companyRepository.existsByName(companyRequest.getName())) {
				Optional<Company> findByName = companyRepository.findByName(companyRequest.getName());
				if (findByName.isPresent()) {
					if (findByName.get().isStatus()) {
						throw new FieldAlreadyExistException(
								"Company Name Already exist : " + companyRequest.getName());
					} else {
						Optional<User> findByUserTypeAndTypeId = userRepository
								.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, findByName.get().getId());
						userRepository.delete(findByUserTypeAndTypeId.get());
						Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
								.findByUserIdAndUserType(findByName.get().getId(), ConstantConfiguration.COMPANY);
						registrationOtpRepository.delete(findByUserIdAndUserType.get());
						companyRepository.delete(findByName.get());

					}
				}
			}

			if (candidateRepository.existsByUsername(companyRequest.getUserName())) {
				throw new FieldAlreadyExistException("Username Already exist : " + companyRequest.getUserName());
			}

			if (optEamilFlag) {

				if (companyRepository.existsByUsername(companyRequest.getUserName())) {
					Optional<Company> findByUsername = companyRepository.findByUsername(companyRequest.getUserName());
					if (findByUsername.isPresent()) {
						if (findByUsername.get().isStatus()) {
							throw new FieldAlreadyExistException(
									"Username Already exist : " + companyRequest.getUserName());
						} else {
							Optional<User> findByUserTypeAndTypeId = userRepository.findByUserTypeAndTypeId(
									ConstantConfiguration.COMPANY, findByUsername.get().getId());
							userRepository.delete(findByUserTypeAndTypeId.get());
							Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
									.findByUserIdAndUserType(findByUsername.get().getId(),
											ConstantConfiguration.COMPANY);
							registrationOtpRepository.delete(findByUserIdAndUserType.get());
							companyRepository.delete(findByUsername.get());
						}
					}
				}

				int otp = new Random().nextInt(900000) + 100000;
				// String sendOtpSms = OtpSender.sendOtpSms(companyRequest.getMobileNumber(),
				// "Job Solutions", otp + "");
				String sendOtpSms = otp + "";

				publishOtpMailContentToKafka(companyRequest, otp);

				if (!sendOtpSms.isEmpty()) {

					Optional<Company> exstCompanyUser = companyRepository.findByEmail(companyRequest.getEmail());
					if (exstCompanyUser.isPresent() && !exstCompanyUser.get().isStatus()) {

						if (sendOtpSms != null) {
							Optional<RegistrationOtp> registrationOtp = this.registrationOtpRepository
									.findByUserIdAndUserType(exstCompanyUser.get().getId(),
											ConstantConfiguration.COMPANY);

							if (registrationOtp.isPresent()) {
								registrationOtp.get().setOtp(otp + "");
								registrationOtp.get().setOtpRefrenceId(sendOtpSms);
								registrationOtp.get().setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								registrationOtp.get().setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp.get());
								map.put("message", "You have recieved your otp on this number : "
										+ exstCompanyUser.get().getMobileNumber());
								map.put("otpId", otpResp.getId() + "");

							}
						}

					} else {

						if (sendOtpSms != null) {

							Company company = new Company();
							company.setName(companyRequest.getName());
							company.setUsername(companyRequest.getUserName());
							company.setEmail(companyRequest.getEmail());
							company.setMobileNumber(companyRequest.getMobileNumber());
							company.setAddress(companyRequest.getAddress());

							if (companyRequest.getStateId() > 0 && companyRequest.getStateId() + "" != ""
									&& companyRequest.getStateId() != null) {
								State state = this.stateRepository.findById(companyRequest.getStateId())
										.orElseThrow(() -> new ResourceNotFoundException(
												"State Id " + companyRequest.getStateId() + " is not exist"));
								company.setState(state.getStateId());
							} else {
								company.setState(0);
							}

							if (companyRequest.getDistrictId() > 0 && companyRequest.getDistrictId() + "" != ""
									&& companyRequest.getDistrictId() != null) {
								District district = this.districtRepository.findById(companyRequest.getDistrictId())
										.orElseThrow(() -> new ResourceNotFoundException(
												"District Id " + companyRequest.getDistrictId() + " is not exist"));
								company.setDistrict(district.getDistrictId());
							} else {
								company.setDistrict(0);
							}

							if (companyRequest.getCityId() > 0 && companyRequest.getCityId() + "" != ""
									&& companyRequest.getCityId() != null) {
								City city = this.cityRepository.findById(companyRequest.getCityId())
										.orElseThrow(() -> new ResourceNotFoundException(
												"City Id " + companyRequest.getCityId() + " is not exist"));
								company.setCity(city.getId());
							} else {
								company.setCity(0);
							}

							company.setPinCode(companyRequest.getPinCode());
							company.setBussinessLocation(
									companyRequest.getBusinessLocation() != null ? companyRequest.getBusinessLocation()
											: " ");

							company.setPanCard(companyRequest.getPanCardNumber());
							company.setGstNo(companyRequest.getGstNumber());

							company.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
							company.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());

							company.setStatus(false);
							System.out.println("line no 144 " + companyRequest);
							System.out.println("line no 145 " + companyRequest.getLogo());
							if (companyRequest.getLogo() != null && companyRequest.getLogo() != ""
									&& companyRequest.getLogo().contains("data:image")) {
								if(isS3Active)
								{
									String fileLogoUrl = fileUploadS3.uploadFileToS3(companyRequest.getLogo(), bucketName);
									company.setLogo(fileLogoUrl);
									company.setStorage(StorageType.S3.name());
								} else if (isLocalActive) {
									String uploadFile = FileUpload.uploadFile(companyRequest.getLogo(), fileUploadUrl);
									company.setLogo(uploadFile);
									company.setStorage(StorageType.LOCAL.name());
								}else {
									throw new InvalidFileFormatException("Invalid Storage Configuration");
								}
							}
							company.setStatus(false);
							company.setFlag(IS_OROGOO);
							Company save = this.companyRepository.save(company);

							if (save != null) {
								// save user
								User user = new User();
								user.setApplicantName(save.getName());
								user.setUsername(save.getUsername());
								user.setEmail(save.getEmail());
								user.setMobileNumber(save.getMobileNumber());
								Roles role = this.rolesRepository.findById(1L).orElseThrow(
										() -> new ResourceNotFoundException("Role Id " + 1 + " is not exist"));
								Set<Roles> roles = new HashSet<Roles>();
								roles.add(role);
								user.setRoles(roles);
								String encodedPassword = passwordEncoder.encode(companyRequest.getPassword());
								user.setPassword(encodedPassword);
								user.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								user.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								user.setUserType(ConstantConfiguration.COMPANY);
								user.setTypeId(save.getId());
								user.setStatus(false);
								this.userRepository.save(user);
								RegistrationOtp registrationOtp = new RegistrationOtp();
								registrationOtp.setOtp(otp + "");
								registrationOtp.setOtpRefrenceId(sendOtpSms);
								registrationOtp.setUserId(save.getId());
								registrationOtp.setUserType(ConstantConfiguration.COMPANY);
								registrationOtp.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								registrationOtp.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
								RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp);
								map.put("message", "You have recieved your otp on Email : " + save.getEmail());
								map.put("otpId", otpResp.getId() + "");
							}
						}

					}
				} else {
					throw new OtpNotSendedException("Kindly Check your email we are not able to send otp : "
							+ companyRequest.getMobileNumber());
				}

			} else {
				// save without otp and email.
				Company company = new Company();
				company.setName(companyRequest.getName());
				company.setUsername(companyRequest.getUserName());
				company.setEmail(companyRequest.getEmail());
				company.setMobileNumber(companyRequest.getMobileNumber());
				company.setAddress(companyRequest.getAddress());
				if (companyRequest.getStateId() > 0 && companyRequest.getStateId() + "" != ""
						&& companyRequest.getStateId() != null) {
					State state = this.stateRepository.findById(companyRequest.getStateId())
							.orElseThrow(() -> new ResourceNotFoundException(
									"State Id " + companyRequest.getStateId() + " is not exist"));
					company.setState(state.getStateId());
				} else {
					company.setState(0);
				}

				if (companyRequest.getDistrictId() > 0 && companyRequest.getDistrictId() + "" != ""
						&& companyRequest.getDistrictId() != null) {
					District district = this.districtRepository.findById(companyRequest.getDistrictId())
							.orElseThrow(() -> new ResourceNotFoundException(
									"District Id " + companyRequest.getDistrictId() + " is not exist"));
					company.setDistrict(district.getDistrictId());
				} else {
					company.setDistrict(0);
				}

				if (companyRequest.getCityId() > 0 && companyRequest.getCityId() + "" != ""
						&& companyRequest.getCityId() != null) {
					City city = this.cityRepository.findById(companyRequest.getCityId())
							.orElseThrow(() -> new ResourceNotFoundException(
									"City Id " + companyRequest.getCityId() + " is not exist"));
					company.setCity(city.getId());
				} else {
					company.setCity(0);
				}

				company.setPinCode(companyRequest.getPinCode());
				company.setBussinessLocation(
						companyRequest.getBusinessLocation() != null ? companyRequest.getBusinessLocation() : " ");

				company.setPanCard(companyRequest.getPanCardNumber());
				company.setGstNo(companyRequest.getGstNumber());

				java.util.Date utilDate = new java.util.Date();
				java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
				company.setCreatedOn(sqlDate);
				company.setModifiedOn(sqlDate);
				company.setStatus(false);
				System.out.println("line no 144 " + companyRequest);
				System.out.println("line no 145 " + companyRequest.getLogo());
				if (companyRequest.getLogo() != null && companyRequest.getLogo() != ""
						&& companyRequest.getLogo().contains("data:image")) {
					if(isS3Active)
					{
						String fileLogoUrl = fileUploadS3.uploadFileToS3(companyRequest.getLogo(), bucketName);
						company.setLogo(fileLogoUrl);
						company.setStorage(StorageType.S3.name());
					} else if (isLocalActive) {
						String uploadFile = FileUpload.uploadFile(companyRequest.getLogo(), fileUploadUrl);
						company.setLogo(uploadFile);
						company.setStorage(StorageType.LOCAL.name());
					}else {
						throw new InvalidFileFormatException("Invalid Storage Configuration");
					}
				}

				company.setStatus(true);
				Company save = this.companyRepository.save(company);

				if (save != null) {
					// save user
					User user = new User();
					user.setApplicantName(save.getName());
					user.setUsername(save.getUsername());
					user.setEmail(save.getEmail());
					user.setMobileNumber(save.getMobileNumber());
					Roles role = this.rolesRepository.findById(1L)
							.orElseThrow(() -> new ResourceNotFoundException("Role Id " + 1 + " is not exist"));
					Set<Roles> roles = new HashSet<Roles>();
					roles.add(role);
					user.setRoles(roles);
					String encodedPassword = passwordEncoder.encode(companyRequest.getPassword());
					user.setPassword(encodedPassword);
					user.setCreatedOn(sqlDate);
					user.setModifiedOn(sqlDate);
					user.setUserType(ConstantConfiguration.COMPANY);
					user.setTypeId(save.getId());
					user.setStatus(true);
					this.userRepository.save(user);

					map.put("message", "Company Register SuccessFully !!");

				}
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	private void publishOtpMailContentToKafka(CompanyRequest companyRequest, int otp) {
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("otp", otp +"");
			emailContent.put("email", companyRequest.getEmail());
			emailContent.put("userName", companyRequest.getUserName());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.OTP_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	private void existsByMobileNumber(CompanyRequest companyRequest) {
		if (companyRepository.existsByMobileNumber(companyRequest.getMobileNumber())) {
			Optional<Company> findByMobileNumber = companyRepository
					.findByMobileNumber(companyRequest.getMobileNumber());
			if (findByMobileNumber.isPresent()) {
				if (findByMobileNumber.get().isStatus()) {
					logger.error("line no 103 FieldAlreadyExistException, message : Mobile Number Already exis "
							+ companyRequest.getMobileNumber());
					throw new FieldAlreadyExistException(
							"Mobile Number Already exist : " + companyRequest.getMobileNumber());
				} else {

					Optional<User> findByUserTypeAndTypeId = userRepository
							.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, findByMobileNumber.get().getId());
					userRepository.delete(findByUserTypeAndTypeId.get());
					Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
							.findByUserIdAndUserType(findByMobileNumber.get().getId(), ConstantConfiguration.COMPANY);
					registrationOtpRepository.delete(findByUserIdAndUserType.get());
					companyRepository.delete(findByMobileNumber.get());
				}
			}
		}
	}

	private void CheckEmailExsits(CompanyRequest companyRequest) {
		if (companyRepository.existsByEmail(companyRequest.getEmail())) {
			Optional<Company> findByEmail = companyRepository.findByEmail(companyRequest.getEmail());
			if (findByEmail.isPresent()) {
				if (findByEmail.get().isStatus()) {
					logger.error("line no 92 FieldAlreadyExistException, message : Email is already exis "
							+ companyRequest.getEmail());
					throw new FieldAlreadyExistException("Email is already exist : " + companyRequest.getEmail());
				} else {
					Optional<User> findByUserTypeAndTypeId = userRepository
							.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, findByEmail.get().getId());
					userRepository.delete(findByUserTypeAndTypeId.get());
					Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
							.findByUserIdAndUserType(findByEmail.get().getId(), ConstantConfiguration.COMPANY);
					registrationOtpRepository.delete(findByUserIdAndUserType.get());
					companyRepository.delete(findByEmail.get());
				}
			}
		}
	}

	@Override
	public CompanyProfileResponse getCompanyProfileDetails(long companyId) {
		CompanyProfileResponse companyProfileResponse = new CompanyProfileResponse();
		try {
			Company company = this.companyRepository.findById(companyId).orElseThrow(
					() -> new ResourceNotFoundException("Profile Detail not exist with id : " + companyId));
			companyProfileResponse.setId(company.getId());
			companyProfileResponse.setAddress(company.getAddress());
			companyProfileResponse.setBussinessLocation(
					company.getBussinessLocation() != null ? company.getBussinessLocation() : " ");
			companyProfileResponse.setEmail(company.getEmail());
			companyProfileResponse.setGstNo(company.getGstNo());
			if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				companyProfileResponse.setLogo(fileLogoUrl);
			}else {
				companyProfileResponse.setLogo(fileGetUrl + company.getLogo());
			}
			companyProfileResponse.setMobileNumber(company.getMobileNumber());
			companyProfileResponse.setName(company.getName());
			companyProfileResponse.setPanCard(company.getPanCard());
			companyProfileResponse.setPinCode(company.getPinCode());
			companyProfileResponse.setCity(company.getCity());
			companyProfileResponse.setDistrict(company.getDistrict());
			companyProfileResponse.setState(company.getState());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyProfileResponse;
	}

	@Override
	public Map<String, String> updateCompanyProfile(CompanyProfileRequest companyProfileResponse) {
		try {
			// Check if the Storage Preference is active (either LOCAL or S3)
			boolean isS3Active = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.S3, true)
					.isPresent();
			boolean isLocalActive = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.LOCAL, true)
					.isPresent();

			Company companyData = this.companyRepository.findById(companyProfileResponse.getId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Profile Detail not exist with id : " + companyProfileResponse.getId()));
			companyData.setName(companyProfileResponse.getName());
			companyData.setEmail(companyProfileResponse.getEmail());
			companyData.setMobileNumber(companyProfileResponse.getMobileNumber());
			companyData.setWhatsAppNumber(companyProfileResponse.getWhatsAppNumber());
			companyData.setAddress(companyProfileResponse.getAddress());

			if (companyProfileResponse.getState() > 0 && companyProfileResponse.getState() + "" != ""
					&& companyProfileResponse.getState() != null) {
				State state = this.stateRepository.findById(companyProfileResponse.getState())
						.orElseThrow(() -> new ResourceNotFoundException(
								"State Id " + companyProfileResponse.getState() + " is not exist"));
				companyData.setState(state.getStateId());
			} else {
				companyData.setState(0);
			}

			if (companyProfileResponse.getDistrict() > 0 && companyProfileResponse.getDistrict() + "" != ""
					&& companyProfileResponse.getDistrict() != null) {
				District district = this.districtRepository.findById(companyProfileResponse.getDistrict())
						.orElseThrow(() -> new ResourceNotFoundException(
								"District Id " + companyProfileResponse.getDistrict() + " is not exist"));
				companyData.setDistrict(district.getDistrictId());
			} else {
				companyData.setDistrict(0);
			}

			if (companyProfileResponse.getCity() > 0 && companyProfileResponse.getCity() + "" != ""
					&& companyProfileResponse.getCity() != null) {
				City city = this.cityRepository.findById(companyProfileResponse.getCity())
						.orElseThrow(() -> new ResourceNotFoundException(
								"City Id " + companyProfileResponse.getCity() + " is not exist"));
				companyData.setCity(city.getId());
			} else {
				companyData.setCity(0);
			}

			companyData.setPinCode(companyProfileResponse.getPinCode());
			companyData.setBussinessLocation(companyProfileResponse.getBussinessLocation() != null
					? companyProfileResponse.getBussinessLocation()
					: " ");

			companyData.setPanCard(companyProfileResponse.getPanCard());
			companyData.setGstNo(companyProfileResponse.getGstNo());

			java.util.Date utilDate = new java.util.Date();
			java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
			companyData.setModifiedOn(sqlDate);

			if (companyProfileResponse.getLogo() != null && companyProfileResponse.getLogo() != ""
					&& companyProfileResponse.getLogo().contains("data:image")) {
				if(isS3Active)
				{
					String fileImageUrl = fileUploadS3.uploadFileToS3(companyProfileResponse.getLogo(), bucketName);
					companyData.setLogo(fileImageUrl);
					companyData.setStorage(StorageType.S3.name());
				} else if (isLocalActive) {
					String uploadFile = FileUpload.uploadFile(companyProfileResponse.getLogo(), fileUploadUrl);
					companyData.setLogo(uploadFile);
					companyData.setStorage(StorageType.LOCAL.name());
				}else {
					throw new InvalidFileFormatException("Invalid Storage Configuration");
				}
			}

			companyData.setStatus(false);
			Company save = this.companyRepository.save(companyData);
			Map<String, String> response = new HashMap<String, String>();
			if (save != null) {
				response.put("status", "Profile Updated !!");
				return response;
			} else {
				response.put("status", "Internal Server Error");
				return response;
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;

	}

	@Override
	public CompanyListWithPagination getCompanyList(String keyword, Integer page, Integer size) {
		CompanyListWithPagination companyListWithPagination = new CompanyListWithPagination();
        try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
            Page<Company> findAll = null;
            if ("N/A".equalsIgnoreCase(keyword)) {
                findAll = this.companyRepository.findAll(pageable);
            } else {
                // Check if the string contains only digits
                if (keyword.matches("\\d+")) {
                    System.out.println(keyword + " string to long");
                    // Convert the string to a long
                    long pincode = Long.parseLong(keyword);
                    Specification<Company> companySpecificationForPinCode = Specification.where(CompanySpecification
                            .containsPinCode(pincode).or(CompanySpecification.containsMobileNumber(keyword)));
                    findAll = this.companyRepository.findAll(companySpecificationForPinCode, pageable);
                } else {
                    System.out.println(keyword + " string only");
                    Specification<Company> companySpecification = Specification.where(CompanySpecification
                            .containsAddress(keyword).or(CompanySpecification.containsBussinessLocation(keyword))
                            .or(CompanySpecification.containsEmail(keyword))
                            .or(CompanySpecification.containsGstNo(keyword))
                            .or(CompanySpecification.containsName(keyword))
                            .or(CompanySpecification.containsPanCard(keyword))
                            .or(CompanySpecification.containsUsername(keyword)));
                    findAll = this.companyRepository.findAll(companySpecification, pageable);
                }
            }
            List<Company> content = findAll.getContent();
            List<CompanyList> companyList = new LinkedList<CompanyList>();
            content.forEach(company -> {
                CompanyList companyProfileResponse = new CompanyList();
                companyProfileResponse.setCreatedOn(company.getCreatedOn());
                companyProfileResponse.setModifiedOn(company.getModifiedOn());
                companyProfileResponse.setId(company.getId());
                companyProfileResponse.setAddress(company.getAddress());
                companyProfileResponse.setBussinessLocation(
                        company.getBussinessLocation() != null ? company.getBussinessLocation() : " ");
                companyProfileResponse.setEmail(company.getEmail());
                companyProfileResponse.setGstNo(company.getGstNo());
				if (company.getLogo() != null) {
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name())) {
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						companyProfileResponse.setLogo(fileLogoUrl);
					} else {
						companyProfileResponse.setLogo(fileGetUrl + company.getLogo());
					}
				}
                companyProfileResponse.setImageName(company.getLogo());
                companyProfileResponse.setMobileNumber(company.getMobileNumber());
                companyProfileResponse.setName(company.getName());
                companyProfileResponse.setPanCard(company.getPanCard());
                companyProfileResponse.setPinCode(company.getPinCode());
                companyProfileResponse.setStatus(company.isStatus());
                if (company.getState() > 0 && company.getState() + "" != "" && company.getState() != null) {
                    State state = this.stateRepository.findById(company.getState()).orElseThrow(
                            () -> new ResourceNotFoundException("State Id " + company.getState() + " is not exist"));
                    companyProfileResponse.setState(state.getStateTitle());
                } else {
                    companyProfileResponse.setState("");
                }
                if (company.getDistrict() > 0 && company.getDistrict() + "" != "" && company.getDistrict() != null) {
                    District district = this.districtRepository.findById(company.getDistrict())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "District Id " + company.getDistrict() + " is not exist"));
                    companyProfileResponse.setDistrict(district.getDistrictTitle());
                } else {
                    companyProfileResponse.setDistrict("");
                }
                if (company.getCity() > 0 && company.getCity() + "" != "" && company.getCity() != null) {
                    City city = this.cityRepository.findById(company.getCity()).orElseThrow(
                            () -> new ResourceNotFoundException("City Id " + company.getCity() + " is not exist"));
                    companyProfileResponse.setCity(city.getName());
                } else {
                    companyProfileResponse.setCity("");
                }
                //find the reelated job and check the status
               List<Job> jobsList=this.jobRepository.findByCompany(company);
                boolean jobListStatus=false;
                for(Job job : jobsList)
                {
                    if(job.isStatus())
                    {
                        jobListStatus=true;
                        break;
                    }
                }
                companyProfileResponse.setJobListStatus(jobListStatus);
                companyList.add(companyProfileResponse);
            });
            companyListWithPagination.setCompanyList(companyList);
            companyListWithPagination.setLastPage(findAll.isLast());
            companyListWithPagination.setPageNumber(findAll.getNumber());
            companyListWithPagination.setPageSize(findAll.getSize());
            companyListWithPagination.setTotalElement(findAll.getTotalElements());
            companyListWithPagination.setTotalPages(findAll.getTotalPages());
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return companyListWithPagination;
	}

	@Override
	public CompanyListWithPagination getBotCompanyList(String keyword, Integer page, Integer size) {
		CompanyListWithPagination companyListWithPagination = new CompanyListWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
			Page<Company> findAll = null;
			Specification<Company> notOrogooSpecification = CompanySpecification.notFlag(IS_OROGOO);
			if ("N/A".equalsIgnoreCase(keyword)) {
				findAll = this.companyRepository.findAll(notOrogooSpecification, pageable);
			} else {

				// Check if the string contains only digits
				if (keyword.matches("\\d+")) {

					System.out.println(keyword + " string to long");

					// Convert the string to a long
					long pincode = Long.parseLong(keyword);

					Specification<Company> companySpecificationForPinCode = notOrogooSpecification
							.and(CompanySpecification.containsPinCode(pincode)
									.or(CompanySpecification.containsMobileNumber(keyword)));
					findAll = this.companyRepository.findAll(companySpecificationForPinCode, pageable);

				} else {
					System.out.println(keyword + " string only");
					Specification<Company> companySpecification = notOrogooSpecification.and(CompanySpecification
							.containsAddress(keyword).or(CompanySpecification.containsBussinessLocation(keyword))
							.or(CompanySpecification.containsEmail(keyword))
							.or(CompanySpecification.containsGstNo(keyword))
							.or(CompanySpecification.containsName(keyword))
							.or(CompanySpecification.containsPanCard(keyword))
							.or(CompanySpecification.containsUsername(keyword)));
					findAll = this.companyRepository.findAll(companySpecification, pageable);
				}
			}
			List<Company> content = findAll.getContent();
			List<CompanyList> companyList = new LinkedList<CompanyList>();
			content.forEach(company -> {
				CompanyList companyProfileResponse = new CompanyList();
				companyProfileResponse.setCreatedOn(company.getCreatedOn());
				companyProfileResponse.setModifiedOn(company.getModifiedOn());
				companyProfileResponse.setId(company.getId());
				companyProfileResponse.setAddress(company.getAddress());
				companyProfileResponse.setBussinessLocation(
						company.getBussinessLocation() != null ? company.getBussinessLocation() : " ");
				companyProfileResponse.setEmail(company.getEmail());
				companyProfileResponse.setGstNo(company.getGstNo());
				if (company.getLogo() != null) {
					if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						companyProfileResponse.setLogo(fileLogoUrl);
					}else {
						companyProfileResponse.setLogo(fileGetUrl + company.getLogo());
					}
				}
				companyProfileResponse.setImageName(company.getLogo());
				companyProfileResponse.setMobileNumber(company.getMobileNumber());
				companyProfileResponse.setName(company.getName());
				companyProfileResponse.setPanCard(company.getPanCard());
				companyProfileResponse.setPinCode(company.getPinCode());
				companyProfileResponse.setFlag(company.getFlag());

				if (company.getState() > 0 && company.getState() + "" != "" && company.getState() != null) {
					State state = this.stateRepository.findById(company.getState()).orElseThrow(
							() -> new ResourceNotFoundException("State Id " + company.getState() + " is not exist"));
					companyProfileResponse.setState(state.getStateTitle());
				} else {
					companyProfileResponse.setState("");
				}

				if (company.getDistrict() > 0 && company.getDistrict() + "" != "" && company.getDistrict() != null) {
					District district = this.districtRepository.findById(company.getDistrict())
							.orElseThrow(() -> new ResourceNotFoundException(
									"District Id " + company.getDistrict() + " is not exist"));
					companyProfileResponse.setDistrict(district.getDistrictTitle());
				} else {
					companyProfileResponse.setDistrict("");
				}

				if (company.getCity() > 0 && company.getCity() + "" != "" && company.getCity() != null) {
					City city = this.cityRepository.findById(company.getCity()).orElseThrow(
							() -> new ResourceNotFoundException("City Id " + company.getCity() + " is not exist"));
					companyProfileResponse.setCity(city.getName());
				} else {
					companyProfileResponse.setCity("");
				}

				companyList.add(companyProfileResponse);
			});
			companyListWithPagination.setCompanyList(companyList);
			companyListWithPagination.setLastPage(findAll.isLast());
			companyListWithPagination.setPageNumber(findAll.getNumber());
			companyListWithPagination.setPageSize(findAll.getSize());
			companyListWithPagination.setTotalElement(findAll.getTotalElements());
			companyListWithPagination.setTotalPages(findAll.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyListWithPagination;
	}

	@Override
	public CompanyListWithPagination getorogoCompanyList(String keyword, Integer page, Integer size) {
		CompanyListWithPagination companyListWithPagination = new CompanyListWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
			Page<Company> findAll = null;
			Specification<Company> isOrogooSpecification = CompanySpecification.hasFlag(IS_OROGOO);
			if ("N/A".equalsIgnoreCase(keyword)) {
				findAll = this.companyRepository.findAll(isOrogooSpecification, pageable);
			} else {
				// Check if the string contains only digits
				if (keyword.matches("\\d+")) {
					System.out.println(keyword + " string to long");
					// Convert the string to a long
					long pincode = Long.parseLong(keyword);

					Specification<Company> companySpecificationForPinCode = isOrogooSpecification
							.and(CompanySpecification.containsPinCode(pincode)
									.or(CompanySpecification.containsMobileNumber(keyword)));
					findAll = this.companyRepository.findAll(companySpecificationForPinCode, pageable);
				} else {
					System.out.println(keyword + " string only");
					Specification<Company> companySpecification = isOrogooSpecification.and(CompanySpecification
							.containsAddress(keyword).or(CompanySpecification.containsBussinessLocation(keyword))
							.or(CompanySpecification.containsEmail(keyword))
							.or(CompanySpecification.containsGstNo(keyword))
							.or(CompanySpecification.containsName(keyword))
							.or(CompanySpecification.containsPanCard(keyword))
							.or(CompanySpecification.containsUsername(keyword)));
					findAll = this.companyRepository.findAll(companySpecification, pageable);
				}
			}
			List<Company> content = findAll.getContent();
			List<CompanyList> companyList = new LinkedList<CompanyList>();
			content.forEach(company -> {
				CompanyList companyProfileResponse = new CompanyList();
				companyProfileResponse.setCreatedOn(company.getCreatedOn());
				companyProfileResponse.setModifiedOn(company.getModifiedOn());
				companyProfileResponse.setId(company.getId());
				companyProfileResponse.setAddress(company.getAddress());
				companyProfileResponse.setBussinessLocation(
						company.getBussinessLocation() != null ? company.getBussinessLocation() : " ");
				companyProfileResponse.setEmail(company.getEmail());
				companyProfileResponse.setGstNo(company.getGstNo());
				if (company.getLogo() != null) {
					if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileImageUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						companyProfileResponse.setLogo(fileImageUrl);
					}else {
						companyProfileResponse.setLogo(fileGetUrl + company.getLogo());
					}
				}
				companyProfileResponse.setImageName(company.getLogo());
				companyProfileResponse.setMobileNumber(company.getMobileNumber());
				companyProfileResponse.setName(company.getName());
				companyProfileResponse.setPanCard(company.getPanCard());
				companyProfileResponse.setPinCode(company.getPinCode());
				companyProfileResponse.setFlag(IS_OROGOO);

				if (company.getState() > 0 && company.getState() + "" != "" && company.getState() != null) {
					State state = this.stateRepository.findById(company.getState()).orElseThrow(
							() -> new ResourceNotFoundException("State Id " + company.getState() + " is not exist"));
					companyProfileResponse.setState(state.getStateTitle());
				} else {
					companyProfileResponse.setState("");
				}
				if (company.getDistrict() > 0 && company.getDistrict() + "" != "" && company.getDistrict() != null) {
					District district = this.districtRepository.findById(company.getDistrict())
							.orElseThrow(() -> new ResourceNotFoundException(
									"District Id " + company.getDistrict() + " is not exist"));
					companyProfileResponse.setDistrict(district.getDistrictTitle());
				} else {
					companyProfileResponse.setDistrict("");
				}
				if (company.getCity() > 0 && company.getCity() + "" != "" && company.getCity() != null) {
					City city = this.cityRepository.findById(company.getCity()).orElseThrow(
							() -> new ResourceNotFoundException("City Id " + company.getCity() + " is not exist"));
					companyProfileResponse.setCity(city.getName());
				} else {
					companyProfileResponse.setCity("");
				}
				companyList.add(companyProfileResponse);
			});
			companyListWithPagination.setCompanyList(companyList);
			companyListWithPagination.setLastPage(findAll.isLast());
			companyListWithPagination.setPageNumber(findAll.getNumber());
			companyListWithPagination.setPageSize(findAll.getSize());
			companyListWithPagination.setTotalElement(findAll.getTotalElements());
			companyListWithPagination.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyListWithPagination;
	}

	@Override
	public CompanyDetailResponse getCompanyDetailById(long companyId) {
		CompanyDetailResponse companyDetailResponse = new CompanyDetailResponse();
		try {
			Company company = this.companyRepository.findById(companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Company not exist"));

			User userDetail = this.userRepository
					.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, company.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Company not exist"));
			companyDetailResponse.setAddress(company.getAddress());
			companyDetailResponse.setBussinessLocation(
					company.getBussinessLocation() != null ? company.getBussinessLocation() : " ");
			companyDetailResponse.setEmail(company.getEmail());
			companyDetailResponse.setGstNo(company.getGstNo());
			companyDetailResponse.setId(company.getId());
			companyDetailResponse.setUserTypeId(userDetail.getId());
			companyDetailResponse.setInterviewLink(company.getInterviewLink());
			if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				companyDetailResponse.setLogo(fileLogoUrl);
			}else {
				companyDetailResponse.setLogo(fileGetUrl + company.getLogo());
			}
			companyDetailResponse.setMobileNumber(company.getMobileNumber());
			companyDetailResponse.setName(company.getName());
			companyDetailResponse.setPanCard(company.getPanCard());
			companyDetailResponse.setPinCode(company.getPinCode());

			if (company.getState() > 0 && company.getState() + "" != "" && company.getState() != null) {
				State state = this.stateRepository.findById(company.getState()).orElseThrow(
						() -> new ResourceNotFoundException("State Id " + company.getState() + " is not exist"));
				companyDetailResponse.setState(state.getStateTitle());
			} else {
				companyDetailResponse.setState("---");
			}

			if (company.getDistrict() > 0 && company.getDistrict() + "" != "" && company.getDistrict() != null) {
				District district = this.districtRepository.findById(company.getDistrict()).orElseThrow(
						() -> new ResourceNotFoundException("District Id " + company.getDistrict() + " is not exist"));
				companyDetailResponse.setDistrict(district.getDistrictTitle());
			} else {
				companyDetailResponse.setDistrict("---");
			}

			if (company.getCity() > 0 && company.getCity() + "" != "" && company.getCity() != null) {
				City city = this.cityRepository.findById(company.getCity()).orElseThrow(
						() -> new ResourceNotFoundException("City Id " + company.getCity() + " is not exist"));
				companyDetailResponse.setCity(city.getName());
			} else {
				companyDetailResponse.setCity("----");
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyDetailResponse;
	}

	@Override
	public Map<String, String> updateInterViewLink(UpdateCompanyInterViewLink companyInterViewLink) {
		Map<String, String> response = new HashMap<String, String>();
		try {
			Company company = this.companyRepository.findById(companyInterViewLink.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company not exist"));
			company.setInterviewLink(companyInterViewLink.getInterViewLink());
			this.companyRepository.save(company);
			response.put("Status", "Interview Link Updated Successfully");

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public Map<String, String> registerCompanyWithoutOtp(CompanyRequest companyRequest) {
		Map<String, String> map = new HashedMap();
		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);
		String format = timeStamp.format(utilDate.getTime());
		try {
			// Check if the Storage Preference is active (either LOCAL or S3)
			boolean isS3Active = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.S3, true)
					.isPresent();
			boolean isLocalActive = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.LOCAL, true)
					.isPresent();

			CheckEmailExsits(companyRequest);

			if (companyRepository.existsByName(companyRequest.getName())) {
				Optional<Company> findByName = companyRepository.findByName(companyRequest.getName());
				if (findByName.isPresent()) {
					if (findByName.get().isStatus()) {
						throw new FieldAlreadyExistException(
								"Company Name Already exist : " + companyRequest.getName());
					} else {
						Optional<User> findByUserTypeAndTypeId = userRepository
								.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY, findByName.get().getId());
						userRepository.delete(findByUserTypeAndTypeId.get());
						Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
								.findByUserIdAndUserType(findByName.get().getId(), ConstantConfiguration.COMPANY);
						registrationOtpRepository.delete(findByUserIdAndUserType.get());
						companyRepository.delete(findByName.get());

					}
				}
			}

			if (candidateRepository.existsByUsername(companyRequest.getUserName())) {
				throw new FieldAlreadyExistException("Username Already exist : " + companyRequest.getUserName());
			}
			Company company = new Company();
			company.setName(companyRequest.getName());
			company.setUsername(companyRequest.getUserName());
			company.setEmail(companyRequest.getEmail());
			company.setMobileNumber(companyRequest.getMobileNumber());
			company.setAddress(companyRequest.getAddress());
			if (companyRequest.getStateId() > 0 && companyRequest.getStateId() + "" != ""
					&& companyRequest.getStateId() != null) {
				State state = this.stateRepository.findById(companyRequest.getStateId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"State Id " + companyRequest.getStateId() + " is not exist"));
				company.setState(state.getStateId());
			} else {
				company.setState(0);
			}

			if (companyRequest.getDistrictId() > 0 && companyRequest.getDistrictId() + "" != ""
					&& companyRequest.getDistrictId() != null) {
				District district = this.districtRepository.findById(companyRequest.getDistrictId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"District Id " + companyRequest.getDistrictId() + " is not exist"));
				company.setDistrict(district.getDistrictId());
			} else {
				company.setDistrict(0);
			}

			if (companyRequest.getCityId() > 0 && companyRequest.getCityId() + "" != ""
					&& companyRequest.getCityId() != null) {
				City city = this.cityRepository.findById(companyRequest.getCityId()).orElseThrow(
						() -> new ResourceNotFoundException("City Id " + companyRequest.getCityId() + " is not exist"));
				company.setCity(city.getId());
			} else {
				company.setCity(0);
			}

			company.setPinCode(companyRequest.getPinCode());
			company.setBussinessLocation(
					companyRequest.getBusinessLocation() != null ? companyRequest.getBusinessLocation() : " ");

			company.setPanCard(companyRequest.getPanCardNumber());
			company.setGstNo(companyRequest.getGstNumber());

			java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
			company.setCreatedOn(sqlDate);
			company.setModifiedOn(sqlDate);
			company.setStatus(false);
			System.out.println("line no 144 " + companyRequest);
			System.out.println("line no 145 " + companyRequest.getLogo());
			if (companyRequest.getLogo() != null && companyRequest.getLogo() != "") {
				if (isS3Active) {
					String fileLogoUrl = fileUploadS3.uploadFileToS3(companyRequest.getLogo(), bucketName);
					company.setLogo(fileLogoUrl);
					company.setStorage(StorageType.S3.name());
				} else if (isLocalActive) {
					String uploadFile = FileUpload.uploadFileWithoutOtpCompany(companyRequest.getLogo(), fileUploadUrl);
					company.setLogo(uploadFile);
					company.setStorage(StorageType.LOCAL.name());
				} else {
					throw new InvalidFileFormatException("Invalid Storage Configuration");
				}

				company.setStatus(true);
				// company.setFlag(companyRequest.getFlag);
				company.setFlag(companyRequest.getBotName());
				Company save = this.companyRepository.save(company);
				User userDetail = new User();
				if (save != null) {
					// save user
					User user = new User();
					user.setApplicantName(save.getName());
					user.setUsername(save.getUsername());
					user.setEmail(save.getEmail());
					user.setMobileNumber(save.getMobileNumber());
					Roles role = this.rolesRepository.findById(1L)
							.orElseThrow(() -> new ResourceNotFoundException("Role Id " + 1 + " is not exist"));
					Set<Roles> roles = new HashSet<Roles>();
					roles.add(role);
					user.setRoles(roles);
					String encodedPassword = passwordEncoder.encode(companyRequest.getPassword());
					user.setPassword(encodedPassword);
					user.setCreatedOn(sqlDate);
					user.setModifiedOn(sqlDate);
					user.setUserType(ConstantConfiguration.COMPANY);
					user.setTypeId(save.getId());
					user.setStatus(true);
					userDetail = this.userRepository.save(user);
					Optional<Packages> andDefaultPackage = this.packagesRepository.findByCompanyAndDefaultPackage(true,
							true);
					if (!andDefaultPackage.isPresent()) {

					} else {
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
						assignedPackages.setUserId(userDetail.getId());
						assignedPackages.setUserType(ConstantConfiguration.COMPANY);
						this.assignedPackagesRepository.save(assignedPackages);
					}
					map.put("message", "Company Register SuccessFully !!");

				}

			}
		}catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	@Override
	public CompanyIdModel getCompanyByCompanyName(String companyName) {
		// TODO Auto-generated method stub
		CompanyIdModel companyIdModel = new CompanyIdModel();
		Company findByName = this.companyRepository.findByName(companyName)
				.orElseThrow(() -> new ResourceNotFoundException("Company  Not Exist with the " + companyName));
		if (findByName != null) {
			companyIdModel.setCompanyId(findByName.getId());
			companyIdModel.setCompanyName(findByName.getName());
		}
		return companyIdModel;
	}

	@Override
	public List<CompanyProfileResponse> getCompanyList() {
		List<CompanyProfileResponse> companyDetail = new ArrayList<CompanyProfileResponse>();
		List<Company> companyList = this.companyRepository.findAll();
		companyList.forEach((item) -> {
			CompanyProfileResponse companyProfileRespone = new CompanyProfileResponse();
			companyProfileRespone.setId(item.getId());
			companyProfileRespone.setAddress(item.getAddress());
			companyProfileRespone
					.setBussinessLocation(item.getBussinessLocation() != null ? item.getBussinessLocation() : " ");
			companyProfileRespone.setEmail(item.getEmail());
			companyProfileRespone.setGstNo(item.getGstNo());
			if (item.getLogo() != null) {
				if(item.getStorage() != null && item.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(item.getLogo());
					companyProfileRespone.setLogo(fileLogoUrl);
				}else
				{
					companyProfileRespone.setLogo(fileGetUrl + item.getLogo());
				}
			}
			companyProfileRespone.setImageName(item.getLogo());
			companyProfileRespone.setMobileNumber(item.getMobileNumber());
			companyProfileRespone.setName(item.getName());
			companyProfileRespone.setPanCard(item.getPanCard());
			companyProfileRespone.setPinCode(item.getPinCode());
			companyProfileRespone.setCity(item.getCity());
			companyProfileRespone.setDistrict(item.getDistrict());
			companyProfileRespone.setState(item.getState());
			companyProfileRespone.setCreatedOn(item.getCreatedOn());
			companyProfileRespone.setModifiedOn(item.getModifiedOn());
			companyDetail.add(companyProfileRespone);
		});
		return companyDetail;
	}

	@Override
	public Map<String, String> deleteCompany(Long companyId) {
		Map<String, String> response = new HashMap<String, String>();
		try {
			Company company = this.companyRepository.findById(companyId).orElseThrow(
					() -> new ResourceNotFoundException("Company Not Found for deletion with id : " + companyId));
			Optional<User> userCredentials = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY,
					company.getId());
			List<AssignedPackages> assignedPackage = this.assignedPackagesRepository
					.findByUserIdAndUserType(userCredentials.get().getId(), userCredentials.get().getUserType());
			List<Job> jobList = this.jobRepository.findByCompany(company);
			if (!jobList.isEmpty()) {
				List<JobApplied> appliedJobs = this.jobAppliedRepository.findByCompanyId(companyId);
				if (!appliedJobs.isEmpty()) {
					appliedJobs.forEach(appliedJob -> {
						List<InboxTimeLineStatusLogs> inboxLogs = this.inboxTimeLineStatusLogsRepository
								.findByCompanyIdAndCandidateIdAndJobId(appliedJob.getCompanyId(),
										appliedJob.getCandidates().getId(), appliedJob.getJob().getId());
						Optional<CandidateInboxNotification> candidateInbox = this.candidateInboxNotificationRepository
								.findByCandidateIdAndCompanyIdAndJobId(appliedJob.getCandidates().getId(),
										appliedJob.getCompanyId(), appliedJob.getJob().getId());
						Optional<CompanyInboxNotification> companyInbox = this.companyInboxNotificationRepository
								.findByCandidateIdAndJobIdAndCompanyId(appliedJob.getCandidates().getId(),
										appliedJob.getJob().getId(), appliedJob.getCompanyId());

						if (!companyInbox.isEmpty()) {
							this.companyInboxNotificationRepository.delete(companyInbox.get());
						}
						if (!candidateInbox.isEmpty()) {
							this.candidateInboxNotificationRepository.delete(candidateInbox.get());
						}
						if (!inboxLogs.isEmpty()) {
							this.inboxTimeLineStatusLogsRepository.deleteAll(inboxLogs);
						}
						this.jobAppliedRepository.delete(appliedJob);

						jobList.forEach(job -> {
							List<JobFilter> jobFilterList = this.jobFilterRepository.findByJob(job);
							this.jobFilterRepository.deleteAll(jobFilterList);
						});
						this.jobRepository.deleteAll(jobList);
						this.assignedPackagesRepository.deleteAll(assignedPackage);
						this.userRepository.delete(userCredentials.get());
						this.companyRepository.delete(company);
						response.put("message", "Company deleted");
					});
				} else {
					jobList.forEach(job -> {
						List<JobFilter> jobFilterList = this.jobFilterRepository.findByJob(job);
						this.jobFilterRepository.deleteAll(jobFilterList);
					});
					this.jobRepository.deleteAll(jobList);
					this.assignedPackagesRepository.deleteAll(assignedPackage);
					this.userRepository.delete(userCredentials.get());
					this.companyRepository.delete(company);
					response.put("message", "Company deleted");
				}

			} else {
				this.assignedPackagesRepository.deleteAll(assignedPackage);
				this.userRepository.delete(userCredentials.get());
				this.companyRepository.delete(company);
				response.put("message", "Company deleted");
			}
			return response;
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			response.put("message", e.getMessage());
			return response;
		}
	}

	@Override
	public Map<String, String> updateComanyStatus(CompanyStatusRequest companyStatusResponse) {
		Map<String, String> response = new HashMap<>();
		try {
			String respCompanh = companyEnableDisable(companyStatusResponse);
			response.put("companyStatus", respCompanh);

			String respJob = companyJobsEnabledDisabled(companyStatusResponse);
			response.put("jobStatus", respJob);
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	private String companyEnableDisable(CompanyStatusRequest companyStatusResponse) {
		String resp = "";
		Optional<Company> company = this.companyRepository.findById(companyStatusResponse.getCompanyId());
		if (company.isPresent()) {
			Company companyData = company.get();
			companyData.setStatus(companyStatusResponse.isDisableCompany());
			Company save = this.companyRepository.save(companyData);
			Optional<User> userRecord = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.COMPANY,
					companyStatusResponse.getCompanyId());
			if (userRecord.isPresent()) {
				User user = userRecord.get();
				user.setStatus(companyStatusResponse.isDisableCompany());
				this.userRepository.save(user);
				resp = "Company has been disabled";
			}
		}

		return resp;
	}

	private String companyJobsEnabledDisabled(CompanyStatusRequest companyStatusResponse) {
		String resp = "";
		Optional<Company> company = this.companyRepository.findById(companyStatusResponse.getCompanyId());
		if (company.isPresent()) {
			List<Job> disbaledJobList = new ArrayList<Job>();
			for (Job job : this.jobRepository.findByCompany(company.get())) {
				job.setStatus(companyStatusResponse.isDisableJobs());
				disbaledJobList.add(job);
			}
			this.jobRepository.saveAll(disbaledJobList);
			resp = "Job has been disabled";
		}
		return resp;
	}

	@Override
	public Map<String, String> updateCompanyActuallEamilConfigRequest(
			CompanyActuallEamilConfigRequest companyActuallEamilConfigRequest) {
		Map<String, String> resp = new HashMap<String, String>();
		try {
			
			Optional<Company> companyDetail = this.companyRepository.findById(companyActuallEamilConfigRequest.getCompanyId());
			if(companyDetail.isPresent()) {
				
				companyDetail.get().setActualEmail(companyActuallEamilConfigRequest.getActualEmail());
				companyDetail.get().setActualCCEamil(companyActuallEamilConfigRequest.getActualCCEamil());
				companyDetail.get().setActualBCCEmail(companyActuallEamilConfigRequest.getActualBCCEmail());
				this.companyRepository.save(companyDetail.get());	
				
			}else {
				resp.put("message", "Company Not Found With Id : "+companyActuallEamilConfigRequest.getCompanyId());
			}
			
		} catch (Exception e) {
			logger.info("updateCompanyActuallEamilConfig ===> "+e.getMessage());
			resp.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return resp;
	}
}

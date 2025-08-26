package com.tuespotsolutions.service.impl;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.entity.*;
import com.tuespotsolutions.entity.CandidateEducation;
import com.tuespotsolutions.entity.CandidateExperience;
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
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.CandidateLanguages;
import com.tuespotsolutions.entity.CandidateProjects;
import com.tuespotsolutions.entity.CandidateSalary;
import com.tuespotsolutions.entity.CandidateSkills;
import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.District;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.OnlinePeopleStatus;
import com.tuespotsolutions.entity.RegistrationOtp;
import com.tuespotsolutions.entity.Roles;
import com.tuespotsolutions.entity.State;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.models.CandiateListWithPagination;
import com.tuespotsolutions.models.CandidateLanguage;
import com.tuespotsolutions.models.CandidateProjectDetail;
import com.tuespotsolutions.models.CandidateRegistrationResponse;
import com.tuespotsolutions.models.CandidateRequest;
import com.tuespotsolutions.models.CandidateSalaryDetail;
import com.tuespotsolutions.models.SearchPeopleDetail;
import com.tuespotsolutions.models.SearchedPeopleResponse;
import com.tuespotsolutions.models.SearchedPeopleResponseWithPagination;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.CandidateEducationRepository;
import com.tuespotsolutions.repository.CandidateExperienceRepository;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateLanguagesRepository;
import com.tuespotsolutions.repository.CandidateProjectsRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CandidateSalaryRepository;
import com.tuespotsolutions.repository.CityRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.DistrictRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.OnlinePeopleStatusRepository;
import com.tuespotsolutions.repository.RegistrationOtpRepository;
import com.tuespotsolutions.repository.RolesRepository;
import com.tuespotsolutions.repository.StateRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.CandidateRegistrationService;
import com.tuespotsolutions.service.OtpConfirmationService;
import com.tuespotsolutions.specifications.CandidateSpecification;
import com.tuespotsolutions.specifications.SearchPeopleSpecification;

@Service
public class CandidateRegistrationServiceImpl implements CandidateRegistrationService {

    Logger logger = LoggerFactory.getLogger(CandidateRegistrationServiceImpl.class);

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PostCommentsRepository postCommentsRepository;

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
    private CandidateEducationRepository candidateEducationRepository;

    @Autowired
    private CandidateExperienceRepository candidateExperienceRepository;

    @Autowired
    private CandidateLanguagesRepository candidateLanguagesRepository;

    @Autowired
    private CandidateProjectsRepository candidateProjectsRepository;

    @Autowired
    private CandidateSalaryRepository candidateSalaryRepository;

    @Autowired
    private CandidateSkillsRepository candidateSkillRepository;


    @Autowired
    RegistrationOtpRepository registrationOtpRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    OnlinePeopleStatusRepository onlinePeopleStatusRepository;

    @Autowired
    CandidateInboxNotificationRepository candidateInboxNotificationRepository;

    @Autowired
    CompanyInboxNotificationRepository companyInboxNotificationRepository;

    @Autowired
    InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

    @Autowired
    AssignedPackagesRepository assignedPackagesRepository;

    @Autowired
    JobAppliedRepository jobAppliedRepository;

    @Autowired
    KafkaProducerService kafkaProducerService;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

    @Autowired
    FileUploadS3 fileUploadS3;

    @Value("${application.bucket.name}")
    private String bucketName;

    @Value("${file.upload.path}")
    private String fileUploadUrl;

    @Value("${file.get.url}")
    private String downloadResume;
    @Autowired
    OtpConfirmationService otpConfirmationService;

    @Override
    public Map<String, String> registerCandidate(CandidateRequest candidateRequest) {

        @SuppressWarnings("unchecked")
        // if candidate is register update it
        Map<String, String> map = new HashedMap();
        try {
            // Check if the Storage Preference is active (either LOCAL or S3)
            boolean isS3Active = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.S3, true)
                    .isPresent();
            boolean isLocalActive = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.LOCAL, true)
                    .isPresent();
            if (candidateRepository.existsByEmail(candidateRequest.getEmail())) {
                Optional<Candidate> existCandidate = candidateRepository.findByEmail(candidateRequest.getEmail());
                if (existCandidate.isPresent()) {
                    if (existCandidate.get().isStatus()) {
                        logger.error("line no 117 FieldAlreadyExistException, message : Email is already exis "
                                + candidateRequest.getEmail());
                        throw new FieldAlreadyExistException("Email is already exist : " + candidateRequest.getEmail());
                    } else {
                        Optional<User> findByUserTypeAndTypeId = userRepository
                                .findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, existCandidate.get().getId());
                        if (findByUserTypeAndTypeId.isPresent()) {
                            userRepository.delete(findByUserTypeAndTypeId.get());
                            Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
                                    .findByUserIdAndUserType(existCandidate.get().getId(),
                                            ConstantConfiguration.CANDIDATE);
                            registrationOtpRepository.delete(findByUserIdAndUserType.get());
                            candidateRepository.delete(existCandidate.get());
                        }
                    }

                }
            }

//		if (candidateRepository.existsByMobileNumber(candidateRequest.getMobileNumber())) {
//			Optional<Candidate> existCandidate = candidateRepository
//					.findByMobileNumber(candidateRequest.getMobileNumber());
//			if (existCandidate.isPresent()) {
//				if (existCandidate.get().isStatus()) {
//					logger.error("line no 127 FieldAlreadyExistException, message : Mobile Number Already exist "
//							+ candidateRequest.getMobileNumber());
//					throw new FieldAlreadyExistException(
//							"Mobile Number Already exist : " + candidateRequest.getMobileNumber());
//				} else {
//					Optional<User> findByUserTypeAndTypeId = userRepository
//							.findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, existCandidate.get().getId());
//					if (findByUserTypeAndTypeId.isPresent()) {
//						userRepository.delete(findByUserTypeAndTypeId.get());
//						Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
//								.findByUserIdAndUserType(existCandidate.get().getId(), ConstantConfiguration.CANDIDATE);
//						registrationOtpRepository.delete(findByUserIdAndUserType.get());
//						candidateRepository.delete(existCandidate.get());
//					}
//				}
//			}
//		}

            if (candidateRepository.existsByUsername(candidateRequest.getUserName())) {
                Optional<Candidate> existCandidate = candidateRepository.findByUsername(candidateRequest.getEmail());
                if (existCandidate.isPresent()) {
                    if (existCandidate.get().isStatus()) {
                        logger.error("line no 137 FieldAlreadyExistException, message : Username Already exist "
                                + candidateRequest.getUserName());
                        throw new FieldAlreadyExistException(
                                "Username Already exist : " + candidateRequest.getUserName());
                    } else {
                        Optional<User> findByUserTypeAndTypeId = userRepository
                                .findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, existCandidate.get().getId());
                        if (findByUserTypeAndTypeId.isPresent()) {
                            userRepository.delete(findByUserTypeAndTypeId.get());
                            Optional<RegistrationOtp> findByUserIdAndUserType = registrationOtpRepository
                                    .findByUserIdAndUserType(existCandidate.get().getId(),
                                            ConstantConfiguration.CANDIDATE);
                            registrationOtpRepository.delete(findByUserIdAndUserType.get());
                            candidateRepository.delete(existCandidate.get());
                        }
                    }
                }
            }

            if (companyRepository.existsByUsername(candidateRequest.getUserName())) {
                logger.error("line no 145 FieldAlreadyExistException, message : Username Already exist "
                        + candidateRequest.getUserName());
                throw new FieldAlreadyExistException("Username Already exist : " + candidateRequest.getUserName());
            }

            java.util.Date utilDate = new java.util.Date();
            TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
            SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            timeStamp.setTimeZone(istTimeZone);

            String formatedCurrentDate = timeStamp.format(utilDate);
            Date currentDate = timeStamp.parse(formatedCurrentDate);

            java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());

            int otp = new Random().nextInt(900000) + 100000;
            String sendOtpSms = otp + "";
            logger.info("new otp : " + otp);
            // String sendOtpSms = OtpSender.sendOtpSms(candidateRequest.getMobileNumber(),
            // "Job Solutions", otp + "");

            if (sendOtpSms != null) {
                if (sendOtpSms != null) {
                    Candidate candidate = new Candidate();
                    candidate.setName(candidateRequest.getName());
                    candidate.setAddress(candidateRequest.getAddress());

                    if (candidateRequest.getStateId() > 0 && candidateRequest.getStateId() + "" != ""
                            && candidateRequest.getStateId() != null) {
                        State state = this.stateRepository.findById(candidateRequest.getStateId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "State Id " + candidateRequest.getStateId() + " is not exist"));
                        candidate.setState(state.getStateId());
                    } else {
                        candidate.setState(0);
                    }

                    if (candidateRequest.getDistrictId() > 0 && candidateRequest.getDistrictId() + "" != ""
                            && candidateRequest.getDistrictId() != null) {
                        District district = this.districtRepository.findById(candidateRequest.getDistrictId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "District Id " + candidateRequest.getDistrictId() + " is not exist"));
                        candidate.setDistrict(district.getDistrictId());
                    } else {
                        candidate.setDistrict(0);
                    }

                    if (candidateRequest.getCityId() > 0 && candidateRequest.getCityId() + "" != ""
                            && candidateRequest.getCityId() != null) {
                        City city = this.cityRepository.findById(candidateRequest.getCityId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "City Id " + candidateRequest.getCityId() + " is not exist"));
                        candidate.setCity(city.getId());
                    } else {
                        candidate.setCity(0);
                    }

                    candidate.setDateOfBirth(candidateRequest.getDateOfBirth());

                    candidate.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
                    candidate.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
                    candidate.setAddress(candidateRequest.getAddress());
                    candidate.setMobileNumber(candidateRequest.getMobileNumber());
                    candidate.setUsername(candidateRequest.getUserName());
                    candidate.setEmail(candidateRequest.getEmail());
                    candidate.setPanCard(candidateRequest.getPanCard());
                    candidate.setPinCode(candidateRequest.getPinCode());
                    candidate.setProfileHeadline(candidateRequest.getProfileHeadline());
                    ;
                    if (candidateRequest.getResume() != null && !candidateRequest.getResume().isEmpty() && candidateRequest.getResume().contains("data:application")) {
                        String uploadFile;
                        String storageType;
                        if (isS3Active) {
                            uploadFile = fileUploadS3.uploadResumeToS3(candidateRequest.getResume(), bucketName);
                             storageType = StorageType.S3.name();
                        } else if (isLocalActive) {
                            uploadFile = FileUpload.uploadResume(candidateRequest.getResume(), fileUploadUrl);
                            storageType = StorageType.LOCAL.name();
                        } else {
                            throw new InvalidFileFormatException("Invalid storage configuration");
                        }
                        candidate.setResume(uploadFile);
                        candidate.setStorage(storageType);

//                        storageUtil.checkActiveServer(candidate, candidate::setStorage);
//                        if(candidate.getStorage().equalsIgnoreCase(StorageType.S3.name())){
//                            uploadFile = fileUploadS3.uploadResumeToS3(candidateRequest.getResume(), bucketName);
//                        }else{
//                            uploadFile = FileUpload.uploadResume(candidateRequest.getResume(), fileUploadUrl);
//                        }

                    }
//					else {
//						throw new InvalidFileFormatException("Only pdf and docx extensions are valid");
//					}

                    // Upload Profile Image
                    if (candidateRequest.getImage() != null && !candidateRequest.getImage().isEmpty() && candidateRequest.getImage().contains("data:image")) {
                        String uploadFile;
                        String storageType;
                        if (isS3Active) {
                            uploadFile = fileUploadS3.uploadFileToS3(candidateRequest.getImage(), bucketName);
                            storageType = StorageType.S3.name();
                        } else if (isLocalActive) {
                            uploadFile = FileUpload.uploadFile(candidateRequest.getImage(), fileUploadUrl);
                            storageType = StorageType.LOCAL.name();
                        } else {
                            throw new InvalidFileFormatException("Invalid storage configuration");
                        }
                        candidate.setImage(uploadFile);
                        candidate.setStorage(storageType);
                    }
//					else {
//						throw new InvalidFileFormatException("Only jpg and docx extensions are valid");
//					}

					candidate.setStatus(false);
					candidate.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
					Candidate save = this.candidateRepository.save(candidate);

					if (save != null) {

						// ===== save candidate education ====//
//						CandidateEducation candidateEducation = new CandidateEducation();
//						candidateEducation.setName(candidateRequest.getEducation());
//						candidateEducation.setCourse(candidateRequest.getCourse());
//						candidateEducation.setCourseDuration(candidateRequest.getCourseDuration());
//						candidateEducation.setCourseType(candidateRequest.getCourseType());
//						candidateEducation.setGradingSystem(candidateRequest.getGradingSystem());
//						candidateEducation.setMarks(candidateRequest.getMarks());
//						candidateEducation.setSpecialization(candidateRequest.getSpecialization());
//						candidateEducation.setUniversity(candidateRequest.getUniversity());
//						candidateEducation.setCandidate(save);
//						this.candidateEducationRepository.save(candidateEducation);
						// ===== ./ save candidate education ./ ====//

						// ===== save candidate experience ====//
//						CandidateExperience candidateExperience = new CandidateExperience();
//						candidateExperience.setCompanyName(candidateRequest.getCompanyName());
//						candidateExperience.setCtc(candidateRequest.getCtc());
//						candidateExperience.setCurrent(candidateRequest.isCurrent());
//						candidateExperience.setDesignation(candidateRequest.getDescription());
//						candidateExperience.setEmploymentType(candidateRequest.getEmploymentType());
//						candidateExperience.setEndDate(candidateRequest.getEndDate());
//						candidateExperience.setJoingDate(candidateRequest.getJoingDate());
//						candidateExperience.setJobProfile(candidateRequest.getJobProfile());
//						candidateExperience.setCandidate(save);
//						this.candidateExperienceRepository.save(candidateExperience);
						// ===== ./ save candidate experience ./ ====//

						// ===== save candidate Languages ====//
//						CandidateLanguages candidateLanguages = new CandidateLanguages();
//						candidateLanguages.setLevel(candidateRequest.getLevel());
//						candidateLanguages.setName(candidateRequest.getLanguage());
//						candidateLanguages.setRead(candidateRequest.isRead());
//						candidateLanguages.setWrite(candidateRequest.isWrite());
//						candidateLanguages.setSpeak(candidateRequest.isSpeak());
//						candidateLanguages.setCandidate(save);
//						this.candidateLanguagesRepository.save(candidateLanguages);
						// ===== ./ save candidate Languages ./ ====//

						// ===== save candidate Projects ====//
//						CandidateProjects candidateProjects = new CandidateProjects();
//						candidateProjects.setClient(candidateRequest.getClient());
//						candidateProjects.setDescription(candidateRequest.getDescription());
//						candidateProjects.setEndDate(candidateRequest.getProjectEndDate());
//						if (candidateRequest.getLocation() != null) {
//							candidateProjects.setLocation(candidateRequest.getLocation());
//						} else {
//							candidateProjects.setLocation("");
//						}
//
//						candidateProjects.setNatureOfEmployement(candidateRequest.getNatureOfEmployement());
//						candidateProjects.setProjectStatus(candidateRequest.isProjectStatus());
//						candidateProjects.setRole(candidateRequest.getRole());
//						candidateProjects.setRoleDescription(candidateRequest.getRoleDescription());
//						candidateProjects.setSkillSet(candidateRequest.getSkillSet());
//						candidateProjects.setStartDate(candidateRequest.getProjectStartDate());
//						candidateProjects.setTeamSize(candidateRequest.getTeamSize());
//						candidateProjects.setTitle(candidateRequest.getTitle());
//						candidateProjects.setCandidate(save);
//						this.candidateProjectsRepository.save(candidateProjects);
						// ===== ./ save candidate Projects ./ ====//

						// ===== save candidate Salary ====//
//						CandidateSalary candidateSalary = new CandidateSalary();
//						candidateSalary.setCurrentCtc(candidateRequest.getCurrentCtc());
//						candidateSalary.setExpectedCtc(candidateRequest.getExpectedCtc());
//						candidateSalary.setNoticePeriod(candidateRequest.getNoticePeriod());
//						candidateSalary.setCandidate(save);
//						this.candidateSalaryRepository.save(candidateSalary);
						// ===== ./ save candidate Salary ./ ====//

						// ===== save User ====//

						// save user
						User user = new User();
						user.setApplicantName(save.getName());
						user.setUsername(save.getUsername());
						user.setEmail(save.getEmail());
						user.setMobileNumber(save.getMobileNumber());
						Roles role = this.rolesRepository.findById(2L)
								.orElseThrow(() -> new ResourceNotFoundException("Role Id " + 2 + " is not exist"));
						Set<Roles> roles = new HashSet<Roles>();
						roles.add(role);
						user.setRoles(roles);
						String encodedPassword = passwordEncoder.encode(candidateRequest.getPassword());
						user.setPassword(encodedPassword);
						user.setCreatedOn(sqlDate);
						user.setModifiedOn(sqlDate);
						user.setUserType(ConstantConfiguration.CANDIDATE);
						user.setTypeId(save.getId());
						user.setStatus(false);
						this.userRepository.save(user);
//						Optional<Candidate> existCandidate = candidateRepository.findByEmail(user.getEmail());
//						if (existCandidate.isPresent()) {
//							if (!existCandidate.get().isStatus()) {
//								if (sendOtpSms != null) {
//									Optional<RegistrationOtp> registrationOtp = this.registrationOtpRepository
//											.findByUserIdAndUserType(existCandidate.get().getId(), ConstantConfiguration.CANDIDATE);
//									if (!registrationOtp.isPresent()) {
//										RegistrationOtp registrationOtp2 = registrationOtp.get();
//										registrationOtp2.setOtp(sendOtpSms+"");
//										registrationOtp2.setOtpRefrenceId(sendOtpSms);
//										registrationOtp2.setCreatedOn(sqlDate);
//										registrationOtp2.setModifiedOn(sqlDate);
//										RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp.get());
//										map.put("message", "You have recieved your otp on this number : "
//												+ existCandidate.get().getMobileNumber());
//										map.put("otpId", otpResp.getId() + "");
//									}
//								}
//
//							}
//						} 
						// ===== ./ save User ./ ====//

						RegistrationOtp registrationOtp = new RegistrationOtp();
						registrationOtp.setOtp(otp + "");
						registrationOtp.setOtpRefrenceId(sendOtpSms);
						registrationOtp.setUserId(save.getId());
						registrationOtp.setUserType(ConstantConfiguration.CANDIDATE);
						registrationOtp.setCreatedOn(sqlDate);
						registrationOtp.setModifiedOn(sqlDate);
						RegistrationOtp otpResp = registrationOtpRepository.save(registrationOtp);

						publishOtpMailContentToKafka(candidateRequest, otp);

//						map.put("message", "You have recieved your otp on Email : "+save.getEmail()+" and mobile  number : " + save.getMobileNumber());
						map.put("message", "You have recieved your otp on Email : " + save.getEmail());
						map.put("otpId", otpResp.getId() + "");
					}
				}
			} else {
				logger.error("line no 344 OtpNotSendedException");
				throw new OtpNotSendedException(
						"Kindly Check your mobile number we are not able to send otp on this numner : "
								+ candidateRequest.getMobileNumber());
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	private void publishOtpMailContentToKafka(CandidateRequest candidateRequest, int otp) {
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("otp", otp +"");
			emailContent.put("email", candidateRequest.getEmail());
			emailContent.put("userName", candidateRequest.getUserName());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.OTP_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

    @Override
    public CandidateRegistrationResponse getCandidate(long candidateId) {
        CandidateRegistrationResponse candidateRegistrationResponse = new CandidateRegistrationResponse();
        try {
            Candidate candidate = this.candidateRepository.findById(candidateId)
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
            User user = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, candidate.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

            candidateRegistrationResponse.setId(candidate.getId());
            candidateRegistrationResponse.setUserTypeId(user.getId());
            candidateRegistrationResponse.setEmail(candidate.getEmail());
            City city = new City();
            if (candidate.getCity() > 0) {
                city = this.cityRepository.findById(candidate.getCity())
                        .orElseThrow(() -> new ResourceNotFoundException("City Not Found"));
            }

            District district = new District();
            if (candidate.getState() > 0) {
                district = this.districtRepository.findById(candidate.getDistrict())
                        .orElseThrow(() -> new ResourceNotFoundException("District Not Found"));
            }

            State state = new State();
            if (candidate.getState() > 0) {
                state = this.stateRepository.findById(candidate.getState())
                        .orElseThrow(() -> new ResourceNotFoundException("State Not Found"));
            }

            String location = "";
            if (candidate.getAddress() != null) {
                location = candidate.getAddress() + " ";
            }
            if (city.getName() != null) {
                location += city.getName();
            }

            if (district.getDistrictTitle() != null) {
                location += ", dist. " + district.getDistrictTitle();
            }

            if (state.getStateTitle() != null) {
                location += ", state : " + state.getStateTitle();
            }

            candidateRegistrationResponse.setAddress(candidate.getAddress());
            candidateRegistrationResponse.setLocation(location);
            candidateRegistrationResponse.setMobileNumber(candidate.getMobileNumber());
            candidateRegistrationResponse.setName(candidate.getName());
            candidateRegistrationResponse.setPinCode(candidate.getPinCode());
            if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
            {
                String fileImageUrl = fileUploadS3.downloadFileFromS3(candidate.getImage());
                String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
                candidateRegistrationResponse.setResume(fileResumeUrl);
                candidateRegistrationResponse.setImage(fileImageUrl);
            }else{
                candidateRegistrationResponse.setResume(downloadResume + candidate.getResume());
                if (candidate.getImage() != null) {
                    candidateRegistrationResponse.setImage(downloadResume + candidate.getImage());
                }
            }
            String inputString = candidate.getName() + "_" + candidate.getProfileHeadline();
            String replacedString = inputString.replaceAll(" ", "_");
            candidateRegistrationResponse.setFileName(candidate.getResume());
            candidateRegistrationResponse.setCity(city.getName());
            candidateRegistrationResponse.setCityId(city.getId());
            candidateRegistrationResponse.setDateOfBirth(candidate.getDateOfBirth());
            candidateRegistrationResponse.setDistrict(district.getDistrictTitle());
            candidateRegistrationResponse.setDistrictId(district.getDistrictId());
            candidateRegistrationResponse.setId(candidate.getId());
            candidateRegistrationResponse.setPanCard(candidate.getPanCard());
            candidateRegistrationResponse.setState(state.getStateTitle());
            candidateRegistrationResponse.setStateId(state.getStateId());
            candidateRegistrationResponse.setExperience(candidate.getExperience());
            candidateRegistrationResponse.setAboutYourSelf(candidate.getDescription());
            List<CandidateEducation> candidateEducation = candidate.getCandidateEducation();
            candidateEducation.forEach(education -> {
                com.tuespotsolutions.models.CandidateEducation candidateEdu = new com.tuespotsolutions.models.CandidateEducation();
                candidateEdu.setId(education.getId());
                candidateEdu.setName(education.getName());
                candidateEdu.setCourse(education.getCourse());
                candidateEdu.setCourseDuration(education.getCourseDuration());
                candidateEdu.setCourseType(education.getCourseType());
                candidateEdu.setGradingSystem(education.getGradingSystem());
                candidateEdu.setMarks(education.getMarks());
                candidateEdu.setSpecialization(education.getSpecialization());
                candidateEdu.setUniversity(education.getUniversity());
                candidateRegistrationResponse.setCandidateEducation(candidateEdu);
            });

            List<CandidateExperience> candidateExperiences = candidate.getCandidateExperiences();
            candidateExperiences.forEach(experience -> {
                com.tuespotsolutions.models.CandidateExperience candidateExperience = new com.tuespotsolutions.models.CandidateExperience();
                candidateExperience.setCompanyName(experience.getCompanyName());
                candidateExperience.setCtc(experience.getCtc());
                candidateExperience.setCurrent(true);
                candidateExperience.setDesignation(experience.getDesignation());
                candidateExperience.setEmploymentType(experience.getEmploymentType());
                candidateExperience.setEndDate(experience.getEndDate());
                candidateExperience.setId(experience.getId());
                candidateExperience.setJobProfile(experience.getJobProfile());
                candidateExperience.setJoingDate(experience.getJoingDate());
                candidateRegistrationResponse.setCandidateExperience(candidateExperience);
            });

			List<CandidateLanguages> candidateLanguages = candidate.getCandidateLanguages();
			candidateLanguages.forEach(language -> {
				CandidateLanguage candidateLanguage = new CandidateLanguage();
				candidateLanguage.setId(language.getId());
				candidateLanguage.setName(language.getName());
				candidateLanguage.setLevel(language.getLevel());
				candidateLanguage.setRead(language.isRead());
				candidateLanguage.setSpeak(language.isSpeak());
				candidateLanguage.setWrite(language.isWrite());
				candidateRegistrationResponse.setCandidateLanguage(candidateLanguage);
			});

			List<CandidateProjects> candidateProjects = candidate.getCandidateProjects();
			candidateProjects.forEach(projects -> {
				CandidateProjectDetail candidateProjectDetail = new CandidateProjectDetail();
				candidateProjectDetail.setId(projects.getId());
				candidateProjectDetail.setTitle(projects.getTitle());
				candidateProjectDetail.setClient(projects.getClient());
				candidateProjectDetail.setDescription(projects.getDescription());
				candidateProjectDetail.setLocation(projects.getLocation() != null ? projects.getLocation() : "");
				candidateProjectDetail.setNatureOfEmployement(projects.getNatureOfEmployement());
				candidateProjectDetail.setProjectEndDate(projects.getEndDate());
				candidateProjectDetail.setProjectStartDate(projects.getStartDate());
				candidateProjectDetail.setProjectStatus(true);
				candidateProjectDetail.setRole(projects.getRole());
				candidateProjectDetail.setRoleDescription(projects.getRoleDescription());
				candidateProjectDetail.setSkillSet(projects.getSkillSet());
				candidateProjectDetail.setTeamSize(projects.getTeamSize());
				candidateRegistrationResponse.setCandidateProjectDetail(candidateProjectDetail);
			});

			List<CandidateSalary> candidateSalaries = candidate.getCandidateSalaries();
			candidateSalaries.forEach(salary -> {
				CandidateSalaryDetail candidateSalaryDetail = new CandidateSalaryDetail();
				candidateSalaryDetail.setId(salary.getId());
				candidateSalaryDetail.setCurrentCtc(salary.getCurrentCtc());
				candidateSalaryDetail.setExpectedCtc(salary.getExpectedCtc());
				candidateSalaryDetail.setNoticePeriod(salary.getNoticePeriod());
				candidateRegistrationResponse.setCandidateSalary(candidateSalaryDetail);
			});

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateRegistrationResponse;
	}

    @Override
    public CandiateListWithPagination getCandidateList(String keyword, Integer pageNumber, Integer pageSize) {
        CandiateListWithPagination candiateListWithPagination = new CandiateListWithPagination();
        try {
            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "id"));

            Page<Candidate> findAll = null;
            if ("N/A".equalsIgnoreCase(keyword)) {
                findAll = this.candidateRepository.findAll(pageable);
            } else {
                Specification<Candidate> candidateSpecification = Specification.where(CandidateSpecification
                        .containsEmail(keyword).or(CandidateSpecification.containsMobileNumber(keyword))
                        .or(CandidateSpecification.containsName(keyword))
                        .or(CandidateSpecification.containsUsername(keyword)));

                findAll = this.candidateRepository.findAll(candidateSpecification, pageable);
            }

            List<Candidate> content = findAll.getContent();
            List<CandidateRegistrationResponse> contentList = new LinkedList<CandidateRegistrationResponse>();
            content.forEach(candidate -> {
                CandidateRegistrationResponse candidateRegistrationResponse = new CandidateRegistrationResponse();
                candidateRegistrationResponse.setId(candidate.getId());
                candidateRegistrationResponse.setEmail(candidate.getEmail());
                candidateRegistrationResponse.setStatus(candidate.isStatus());
                candidateRegistrationResponse.setCreatedOn(candidate.getCreatedOn());
                candidateRegistrationResponse.setModifiedOn(candidate.getModifiedOn());
                candidateRegistrationResponse.setCommentDisable(candidate.isCommentDisable());

                City city = new City();
                if (candidate.getCity() > 0) {
                    city = this.cityRepository.findById(candidate.getCity())
                            .orElseThrow(() -> new ResourceNotFoundException("City Not Found"));
                }

                District district = new District();
                if (candidate.getState() > 0) {
                    district = this.districtRepository.findById(candidate.getDistrict())
                            .orElseThrow(() -> new ResourceNotFoundException("District Not Found"));
                }

                State state = new State();
                if (candidate.getState() > 0) {
                    state = this.stateRepository.findById(candidate.getState())
                            .orElseThrow(() -> new ResourceNotFoundException("State Not Found"));
                }

                String location = "";
                if (city.getName() != null) {
                    location += city.getName();
                }

                if (district.getDistrictTitle() != null) {
                    location += ", dist. " + district.getDistrictTitle();
                }

                if (state.getStateTitle() != null) {
                    location += ", state : " + state.getStateTitle();
                }
                candidateRegistrationResponse.setLocation(location);
                candidateRegistrationResponse.setMobileNumber(candidate.getMobileNumber());
                candidateRegistrationResponse.setName(candidate.getName());
                candidateRegistrationResponse.setPinCode(candidate.getPinCode());
                if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
                {
                    String fileImageUrl = fileUploadS3.downloadFileFromS3(candidate.getImage());
                    String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
                    candidateRegistrationResponse.setImage(fileImageUrl);
                    candidateRegistrationResponse.setResume(fileResumeUrl);
                }else {
                    candidateRegistrationResponse.setImage(downloadResume + candidate.getImage());
                    candidateRegistrationResponse.setResume(downloadResume + candidate.getResume());
                }

                String inputString = candidate.getName() + "_" + candidate.getProfileHeadline();
                String replacedString = inputString.replaceAll(" ", "_");
                candidateRegistrationResponse.setFileName(replacedString);
                contentList.add(candidateRegistrationResponse);
            });


            candiateListWithPagination.setCandidates(contentList);
            candiateListWithPagination.setLastPage(findAll.isLast());
            candiateListWithPagination.setPageNumber(findAll.getNumber());
            candiateListWithPagination.setPageSize(findAll.getSize());
            candiateListWithPagination.setTotalElement(findAll.getTotalElements());
            candiateListWithPagination.setTotalPages(findAll.getTotalPages());
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return candiateListWithPagination;
    }

    @Override
    public Map<String, String> updateCandidate(CandidateRegistrationResponse candidateRequest) {

        try {
            // Check if the Storage Preference is active (either LOCAL or S3)
            boolean isS3Active = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.S3, true)
                    .isPresent();
            boolean isLocalActive = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.LOCAL, true)
                    .isPresent();

            Candidate candidate = this.candidateRepository.findById(candidateRequest.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate Not Exist"));

            candidate.setName(candidateRequest.getName());

            if (candidateRequest.getStateId() != null) {
                if (candidateRequest.getStateId() > 0 && candidateRequest.getStateId() + "" != ""
                        && candidateRequest.getStateId() != null) {
                    State state = this.stateRepository.findById(candidateRequest.getStateId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "State Id " + candidateRequest.getStateId() + " is not exist"));
                    candidate.setState(state.getStateId());
                } else {
                    candidate.setState(0);
                }
            } else {
                candidate.setState(0);
            }

            if (candidateRequest.getDistrictId() != null) {
                if (candidateRequest.getDistrictId() > 0 && candidateRequest.getDistrictId() + "" != ""
                        && candidateRequest.getDistrictId() != null) {
                    District district = this.districtRepository.findById(candidateRequest.getDistrictId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "District Id " + candidateRequest.getDistrictId() + " is not exist"));
                    candidate.setDistrict(district.getDistrictId());
                } else {
                    candidate.setDistrict(0);
                }
            } else {
                candidate.setDistrict(0);
            }

            if (candidateRequest.getCityId() != null) {
                if (candidateRequest.getCityId() > 0 && candidateRequest.getCityId() + "" != ""
                        && candidateRequest.getCityId() != null) {
                    City city = this.cityRepository.findById(candidateRequest.getCityId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "City Id " + candidateRequest.getCityId() + " is not exist"));
                    candidate.setCity(city.getId());
                } else {
                    candidate.setCity(0);
                }
            } else {
                candidate.setCity(0);
            }

            candidate.setDateOfBirth(candidateRequest.getDateOfBirth());

            java.util.Date utilDate = new java.util.Date();
            TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
            SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            timeStamp.setTimeZone(istTimeZone);

            String formatedCurrentDate = timeStamp.format(utilDate);
            Date currentDate = timeStamp.parse(formatedCurrentDate);

            java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());

            candidate.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
            candidate.setAddress(candidateRequest.getAddress());
            candidate.setMobileNumber(candidateRequest.getMobileNumber());
            candidate.setEmail(candidateRequest.getEmail());
            candidate.setPanCard(candidateRequest.getPanCard());
            candidate.setPinCode(candidateRequest.getPinCode());
            candidate.setExperience(candidateRequest.getExperience());
            if (candidateRequest.getResume() != null && candidateRequest.getResume() != ""
                    && candidateRequest.getResume().contains("data:application")) {
                if (isS3Active) {
                    String fileResumeUrl = fileUploadS3.uploadResumeToS3(candidateRequest.getResume(), bucketName);
                    candidate.setResume(fileResumeUrl);
                    candidate.setStorage(StorageType.S3.name());
                } else if (isLocalActive) {
                    String uploadFile = FileUpload.uploadResume(candidateRequest.getResume(), fileUploadUrl);
                    candidate.setResume(uploadFile);
                    candidate.setStorage(StorageType.LOCAL.name());
                } else {
                    throw new InvalidFileFormatException("Invalid storage configuration");
                }
            }
            if (candidateRequest.getImage() != null && candidateRequest.getImage() != ""
                    && candidateRequest.getImage().contains("data:image")) {
                if (isS3Active) {
                    String fileImageUrl = fileUploadS3.uploadFileToS3(candidateRequest.getImage(), bucketName);
                    candidate.setImage(fileImageUrl);
                    candidate.setStorage(StorageType.S3.name());
                } else if (isLocalActive) {
                    String uploadFile = FileUpload.uploadFile(candidateRequest.getImage(), fileUploadUrl);
                    candidate.setImage(uploadFile);
                    candidate.setStorage(StorageType.LOCAL.name());
                } else {
                    throw new InvalidFileFormatException("Invalid storage configuration");
                }
            }
            candidate.setDescription(candidateRequest.getAboutYourSelf());
            Candidate save = this.candidateRepository.save(candidate);
            CandidateEducation candidateEducation = new CandidateEducation();
            candidateEducation.setId(candidateRequest.getCandidateEducation().getId());
            candidateEducation.setName(candidateRequest.getCandidateEducation().getName());
            candidateEducation.setCourse(candidateRequest.getCandidateEducation().getCourse());
            candidateEducation.setCourseDuration(candidateRequest.getCandidateEducation().getCourseDuration());
            candidateEducation.setCourseType(candidateRequest.getCandidateEducation().getCourseType());
            candidateEducation.setGradingSystem(candidateRequest.getCandidateEducation().getGradingSystem());
            candidateEducation.setMarks(candidateRequest.getCandidateEducation().getMarks());
            candidateEducation.setSpecialization(candidateRequest.getCandidateEducation().getSpecialization());
            candidateEducation.setUniversity(candidateRequest.getCandidateEducation().getUniversity());
            candidateEducation.setCandidate(save);
            this.candidateEducationRepository.save(candidateEducation);

            CandidateExperience candidateExperience = new CandidateExperience();
            candidateExperience.setId(candidateRequest.getCandidateExperience().getId());
            candidateExperience.setCompanyName(candidateRequest.getCandidateExperience().getCompanyName());
            candidateExperience.setCtc(candidateRequest.getCandidateExperience().getCtc());
            candidateExperience.setCurrent(true);
            candidateExperience.setDesignation(candidateRequest.getCandidateExperience().getDesignation());
            candidateExperience.setEmploymentType(candidateRequest.getCandidateExperience().getEmploymentType());
            candidateExperience.setEndDate(candidateRequest.getCandidateExperience().getEndDate());
            candidateExperience.setId(candidateRequest.getCandidateExperience().getId());
            candidateExperience.setJobProfile(candidateRequest.getCandidateExperience().getJobProfile());
            candidateExperience.setJoingDate(candidateRequest.getCandidateExperience().getJoingDate());
            candidateExperience.setInHandSalary(candidateRequest.getCandidateExperience().getInHandSalary());
            candidateExperience.setCandidate(save);
            this.candidateExperienceRepository.save(candidateExperience);

            CandidateLanguages candidateLanguages = new CandidateLanguages();
            candidateLanguages.setId(candidateRequest.getCandidateLanguage().getId());
            candidateLanguages.setName(candidateRequest.getCandidateLanguage().getName());
            candidateLanguages.setLevel(candidateRequest.getCandidateLanguage().getLevel());
            candidateLanguages.setRead(candidateRequest.getCandidateLanguage().isRead());
            candidateLanguages.setSpeak(candidateRequest.getCandidateLanguage().isSpeak());
            candidateLanguages.setWrite(candidateRequest.getCandidateLanguage().isWrite());
            candidateLanguages.setCandidate(save);
            this.candidateLanguagesRepository.save(candidateLanguages);

            CandidateProjects candidateProjects = new CandidateProjects();
            candidateProjects.setId(candidateRequest.getCandidateProjectDetail().getId());
            candidateProjects.setTitle(candidateRequest.getCandidateProjectDetail().getTitle());
            candidateProjects.setClient(candidateRequest.getCandidateProjectDetail().getClient());
            candidateProjects.setDescription(candidateRequest.getCandidateProjectDetail().getDescription());
            if (candidateRequest.getCandidateProjectDetail() != null) {
                candidateProjects.setLocation(candidateRequest.getCandidateProjectDetail().getLocation() != null
                        ? candidateRequest.getCandidateProjectDetail().getLocation()
                        : "");
            }
            candidateProjects
                    .setNatureOfEmployement(candidateRequest.getCandidateProjectDetail().getNatureOfEmployement());

            candidateProjects.setEndDate(candidateRequest.getCandidateProjectDetail().getProjectEndDate());
            candidateProjects.setStartDate(candidateRequest.getCandidateProjectDetail().getProjectStartDate());
            candidateProjects.setProjectStatus(true);
            candidateProjects.setRole(candidateRequest.getCandidateProjectDetail().getRole());
            candidateProjects.setRoleDescription(candidateRequest.getCandidateProjectDetail().getRoleDescription());
            candidateProjects.setSkillSet(candidateRequest.getCandidateProjectDetail().getSkillSet());
            candidateProjects.setTeamSize(candidateRequest.getCandidateProjectDetail().getTeamSize());
            candidateProjects.setCandidate(save);
            this.candidateProjectsRepository.save(candidateProjects);

            CandidateSalary candidateSalary = new CandidateSalary();
            candidateSalary.setId(candidateRequest.getCandidateSalary().getId());
            candidateSalary.setCurrentCtc(candidateRequest.getCandidateSalary().getCurrentCtc());
            candidateSalary.setExpectedCtc(candidateRequest.getCandidateSalary().getExpectedCtc());
            candidateSalary.setNoticePeriod(candidateRequest.getCandidateSalary().getNoticePeriod());
            candidateSalary.setCandidate(save);
            this.candidateSalaryRepository.save(candidateSalary);

        } catch (Exception e) {
            e.printStackTrace();
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }

        @SuppressWarnings("unchecked")
        Map<String, String> map = new HashedMap();
        map.put("message", "Profile Updated SuccessFully");

        return map;
    }

    @Override
    public SearchedPeopleResponseWithPagination searchedPeople(String profileHeadline, Integer pageNumber,
                                                               Integer pageSize) {
        List<SearchedPeopleResponse> peopleResponses = new ArrayList<SearchedPeopleResponse>();
        SearchedPeopleResponseWithPagination resp = new SearchedPeopleResponseWithPagination();
        try {
            Specification<Candidate> specification = Specification
                    .where(SearchPeopleSpecification.containsProfileHeadline(profileHeadline));

            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "id"));
            Page<Candidate> findAll = this.candidateRepository.findAll(specification, pageable);
            List<Candidate> content = findAll.getContent();

            if (!findAll.isEmpty()) {
                content.forEach(people -> {

                    User user = this.userRepository.findByUserTypeAndTypeId("CANDIDATE", people.getId())
                            .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

                    System.err.println("line no 743 : " + user.getId());
                    Optional<OnlinePeopleStatus> onlinePeopleStatus = this.onlinePeopleStatusRepository
                            .findByUserId(user.getId());

                    SearchedPeopleResponse peopleResponse = new SearchedPeopleResponse();

                    String location = null;
                    if (people.getState() > 0 && people.getState() + "" != "" && people.getState() != null) {
                        State state = this.stateRepository.findById(people.getState()).orElseThrow(
                                () -> new ResourceNotFoundException("State Id " + people.getState() + " is not exist"));
                        location = state.getStateTitle();
                    }

                    if (people.getDistrict() > 0 && people.getDistrict() + "" != "" && people.getDistrict() != null) {
                        District district = this.districtRepository.findById(people.getDistrict())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "District Id " + people.getDistrict() + " is not exist"));
                        location += ", " + district.getDistrictTitle();
                    }

                    if (people.getCity() > 0 && people.getCity() + "" != "" && people.getCity() != null) {
                        City city = this.cityRepository.findById(people.getCity()).orElseThrow(
                                () -> new ResourceNotFoundException("City Id " + people.getCity() + " is not exist"));
                        location += ", " + city.getName();
                    }
                    peopleResponse.setId(people.getId());
                    if(people.getStorage() != null && people.getStorage().equalsIgnoreCase(StorageType.S3.name()))
                    {
                        String fileUrl = fileUploadS3.downloadFileFromS3(people.getImage());
                        peopleResponse.setProfileImage(fileUrl);
                    }else {
                        peopleResponse.setProfileImage(downloadResume + people.getImage());
                    }
                    if (people.getPinCode() != null) {
                        peopleResponse.setLocation(location != null ? location : "" + ", " + people.getPinCode());
                    }
                    peopleResponse.setName(people.getName());
                    peopleResponse.setExperience(people.getExperience());
                    peopleResponse.setProfileHeadline(people.getProfileHeadline());
                    try {
                        List<CandidateEducation> canEductaion = candidateEducationRepository.findByCandidateId(people.getId());
                        canEductaion.forEach((education) -> {
                            peopleResponse.setEducation(education.getCourse());
                            peopleResponse.setCollege(education.getUniversity());
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                    String skills = people.getCandidateSkills().stream()
                            .map(s -> s.getSkill()).collect(Collectors.joining(", "));


                    if (skills.isEmpty()) {
                        skills = null; // Set to null if no skills are present
                    }


                    peopleResponse.setSkills(skills);
                    TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
                    SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    timeStamp.setTimeZone(istTimeZone);
                    try {
                        if (onlinePeopleStatus.isPresent()) {
                            Date date = new Date();
                            String format = timeStamp.format(date);
                            Date parse = timeStamp.parse(format);
                            long createdTime = onlinePeopleStatus.get().getLastSeen().getTime();
                            long nowTime = parse.getTime();
                            long activeHours = nowTime - createdTime;

                            long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
                            long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
                            long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
                            long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
                            if (diffInSeconds >= 1 && diffInSeconds <= 59) {
                                peopleResponse.setLastSeen(diffInSeconds + " sec");
                                peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                            } else if (diffInSeconds > 59 && diffInHours < 1) {
                                peopleResponse.setLastSeen(diffInMinutes + " mins");
                                peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                            } else if (diffInHours >= 1 && diffInHours < 24) {
                                peopleResponse.setLastSeen(diffInHours + " hour");
                                peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                            } else {
                                peopleResponse.setLastSeen(diffInDays + " day");
                                peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                            }
                        }
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                    peopleResponses.add(peopleResponse);

                });
                resp.setContent(peopleResponses);
                resp.setLastPage(findAll.isLast());
                resp.setPageNumber(findAll.getNumber());
                resp.setPageSize(findAll.getSize());
                resp.setTotalElement(findAll.getTotalElements());
                resp.setTotalPages(findAll.getTotalPages());

            }

        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return resp;
    }

    @Override
    public SearchPeopleDetail searchedpeopleDetailById(Long candidateId) {
        SearchPeopleDetail candidateRegistrationResponse = new SearchPeopleDetail();
        try {

            Candidate candidate = this.candidateRepository.findById(candidateId)
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

            City city = new City();
            if (candidate.getCity() > 0) {
                city = this.cityRepository.findById(candidate.getCity())
                        .orElseThrow(() -> new ResourceNotFoundException("City Not Found"));
            }

            District district = new District();
            if (candidate.getState() > 0) {
                district = this.districtRepository.findById(candidate.getDistrict())
                        .orElseThrow(() -> new ResourceNotFoundException("District Not Found"));
            }

            State state = new State();
            if (candidate.getState() > 0) {
                state = this.stateRepository.findById(candidate.getState())
                        .orElseThrow(() -> new ResourceNotFoundException("State Not Found"));
            }

            String cityName = "";
            if (city.getName() != null) {
                cityName = city.getName() + " , ";
            }
            String districtName = "";
            if (district.getDistrictTitle() != null) {
                districtName = district.getDistrictTitle() + " , ";
            }
            String stateName = "";
            if (state.getStateTitle() != null) {
                stateName = state.getStateTitle();
            }
            candidateRegistrationResponse.setLocation(cityName + districtName + stateName);
            candidateRegistrationResponse.setMobileNumber(candidate.getMobileNumber());
            candidateRegistrationResponse.setEmail(candidate.getEmail());
            candidateRegistrationResponse.setName(candidate.getName());
            candidateRegistrationResponse.setPinCode(candidate.getPinCode());
            if (candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
            {
                String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
                String fileImageUrl = fileUploadS3.downloadFileFromS3(candidate.getImage());
                candidateRegistrationResponse.setResume(fileResumeUrl);
                candidateRegistrationResponse.setImage(fileImageUrl);
            }else {
                candidateRegistrationResponse.setResume(downloadResume + candidate.getResume());
                candidateRegistrationResponse.setImage(downloadResume + candidate.getImage());
            }

            String inputString = candidate.getName() + "_" + candidate.getProfileHeadline();
            String replacedString = inputString.replaceAll(" ", "_");
            candidateRegistrationResponse.setFileName(replacedString);
            candidateRegistrationResponse.setCity(city.getName());
            candidateRegistrationResponse.setCityId(city.getId());
            candidateRegistrationResponse.setDateOfBirth(candidate.getDateOfBirth());
            candidateRegistrationResponse.setDistrict(district.getDistrictTitle());
            candidateRegistrationResponse.setDistrictId(district.getDistrictId());
            candidateRegistrationResponse.setId(candidate.getId());
            candidateRegistrationResponse.setPanCard(candidate.getPanCard());
            candidateRegistrationResponse.setState(state.getStateTitle());
            candidateRegistrationResponse.setStateId(state.getStateId());
            candidateRegistrationResponse.setAboutYourSelf(candidate.getDescription());
            List<CandidateEducation> candidateEducation = candidate.getCandidateEducation();

            List<com.tuespotsolutions.models.CandidateEducation> educationList = new ArrayList<com.tuespotsolutions.models.CandidateEducation>();
            candidateEducation.forEach(education -> {
                com.tuespotsolutions.models.CandidateEducation candidateEdu = new com.tuespotsolutions.models.CandidateEducation();
                candidateEdu.setId(education.getId());
                candidateEdu.setName(education.getName());
                candidateEdu.setCourse(education.getCourse());
                candidateEdu.setCourseDuration(education.getCourseDuration());
                candidateEdu.setCourseType(education.getCourseType());
                candidateEdu.setGradingSystem(education.getGradingSystem());
                candidateEdu.setMarks(education.getMarks());
                candidateEdu.setSpecialization(education.getSpecialization());
                candidateEdu.setUniversity(education.getUniversity());
                educationList.add(candidateEdu);
            });
            candidateRegistrationResponse.setCandidateEducation(educationList);

            List<CandidateExperience> candidateExperiences = candidate.getCandidateExperiences();
            List<com.tuespotsolutions.models.CandidateExperience> candidateExperienceList = new ArrayList<com.tuespotsolutions.models.CandidateExperience>();
            candidateExperiences.forEach(experience -> {
                com.tuespotsolutions.models.CandidateExperience candidateExperience = new com.tuespotsolutions.models.CandidateExperience();
                candidateExperience.setCompanyName(experience.getCompanyName());
                candidateExperience.setCtc(experience.getCtc());
                candidateExperience.setCtcBreakup(experience.getCtcBreakup());
                candidateExperience.setCurrent(experience.isCurrent());
                candidateExperience.setDesignation(experience.getDesignation());
                candidateExperience.setEmploymentType(experience.getEmploymentType());
                candidateExperience.setEndDate(experience.getEndDate());
                candidateExperience.setId(experience.getId());
                candidateExperience.setJobProfile(experience.getJobProfile());
                candidateExperience.setJoingDate(experience.getJoingDate());
                candidateExperienceList.add(candidateExperience);
            });
            candidateRegistrationResponse.setCandidateExperience(candidateExperienceList);

            List<CandidateLanguages> candidateLanguages = candidate.getCandidateLanguages();
            List<CandidateLanguage> languageList = new ArrayList<CandidateLanguage>();
            candidateLanguages.forEach(language -> {
                CandidateLanguage candidateLanguage = new CandidateLanguage();
                candidateLanguage.setId(language.getId());
                candidateLanguage.setName(language.getName());
                candidateLanguage.setLevel(language.getLevel());
                candidateLanguage.setRead(language.isRead());
                candidateLanguage.setSpeak(language.isSpeak());
                candidateLanguage.setWrite(language.isWrite());
                languageList.add(candidateLanguage);
            });
            candidateRegistrationResponse.setCandidateLanguage(languageList);

            List<CandidateProjects> candidateProjects = candidate.getCandidateProjects();
            List<CandidateProjectDetail> candidateProjectDetailList = new ArrayList<CandidateProjectDetail>();
            candidateProjects.forEach(projects -> {
                CandidateProjectDetail candidateProjectDetail = new CandidateProjectDetail();
                candidateProjectDetail.setId(projects.getId());
                candidateProjectDetail.setTitle(projects.getTitle());
                candidateProjectDetail.setClient(projects.getClient());
                candidateProjectDetail.setDescription(projects.getDescription());
                candidateProjectDetail.setLocation(projects.getLocation() != null ? projects.getLocation() : " ");

                candidateProjectDetail.setNatureOfEmployement(projects.getNatureOfEmployement());
                candidateProjectDetail.setProjectEndDate(projects.getEndDate());
                candidateProjectDetail.setProjectStartDate(projects.getStartDate());
                candidateProjectDetail.setProjectStatus(true);
                candidateProjectDetail.setRole(projects.getRole());
                candidateProjectDetail.setRoleDescription(projects.getRoleDescription());
                candidateProjectDetail.setSkillSet(projects.getSkillSet());
                candidateProjectDetail.setTeamSize(projects.getTeamSize());
                candidateProjectDetailList.add(candidateProjectDetail);

            });

            candidateRegistrationResponse.setCandidateProjectDetail(candidateProjectDetailList);

            List<CandidateSalary> candidateSalaries = candidate.getCandidateSalaries();
            List<CandidateSalaryDetail> candidateSalaryDetails = new ArrayList<CandidateSalaryDetail>();
            candidateSalaries.forEach(salary -> {
                CandidateSalaryDetail candidateSalaryDetail = new CandidateSalaryDetail();
                candidateSalaryDetail.setId(salary.getId());
                candidateSalaryDetail.setCurrentCtc(salary.getCurrentCtc());
                candidateSalaryDetail.setExpectedCtc(salary.getExpectedCtc());
                candidateSalaryDetail.setNoticePeriod(salary.getNoticePeriod());
                candidateSalaryDetails.add(candidateSalaryDetail);
            });
            candidateRegistrationResponse.setCandidateSalary(candidateSalaryDetails);
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return candidateRegistrationResponse;
    }

    @Override
    public List<CandidateRegistrationResponse> getCandidateDetail() {
        List<Candidate> content = this.candidateRepository.findAll();
        List<CandidateRegistrationResponse> contentList = new LinkedList<CandidateRegistrationResponse>();
        content.forEach(candidate -> {
            CandidateRegistrationResponse candidateRegistrationResponse = new CandidateRegistrationResponse();
            candidateRegistrationResponse.setId(candidate.getId());
            candidateRegistrationResponse.setEmail(candidate.getEmail());
            candidateRegistrationResponse.setCreatedOn(candidate.getCreatedOn());
            candidateRegistrationResponse.setModifiedOn(candidate.getModifiedOn());
            City city = new City();
            if (candidate.getCity() > 0) {
                city = this.cityRepository.findById(candidate.getCity())
                        .orElseThrow(() -> new ResourceNotFoundException("City Not Found"));
            }

            District district = new District();
            if (candidate.getState() > 0) {
                district = this.districtRepository.findById(candidate.getDistrict())
                        .orElseThrow(() -> new ResourceNotFoundException("District Not Found"));
            }

            State state = new State();
            if (candidate.getState() > 0) {
                state = this.stateRepository.findById(candidate.getState())
                        .orElseThrow(() -> new ResourceNotFoundException("State Not Found"));
            }

            String location = "";
            if (city.getName() != null) {
                location += city.getName();
            }

            if (district.getDistrictTitle() != null) {
                location += ", dist. " + district.getDistrictTitle();
            }

            if (state.getStateTitle() != null) {
                location += ", state : " + state.getStateTitle();
            }

            candidateRegistrationResponse.setLocation(location);
            candidateRegistrationResponse.setMobileNumber(candidate.getMobileNumber());
            candidateRegistrationResponse.setName(candidate.getName());
            candidateRegistrationResponse.setPinCode(candidate.getPinCode());
            if (candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
            {
                String fileUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
                if (fileUrl != null) {
                    candidateRegistrationResponse.setResume(fileUrl);
                } else {
                    candidateRegistrationResponse.setResume(null);
                }
            }else{
                candidateRegistrationResponse.setResume(downloadResume + candidate.getResume());
            }

            String inputString = candidate.getName() + "_" + candidate.getProfileHeadline();
            String replacedString = inputString.replaceAll(" ", "_");
            candidateRegistrationResponse.setFileName(replacedString);
            contentList.add(candidateRegistrationResponse);
        });
        return contentList;
    }

    @Override
    public Map<String, String> deleteCandidate(Long id) {
        Map<String, String> response = new HashMap<String, String>();
        try {
            Candidate candidate = this.candidateRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with user_type_id : " + id));

            List<JobApplied> appliedJobList = this.jobAppliedRepository.findByCandidates(candidate);

            if (!appliedJobList.isEmpty()) {
                appliedJobList.forEach(appliedJob -> {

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

                    Optional<User> userCredentials = this.userRepository
                            .findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, candidate.getId());
                    if (!userCredentials.isEmpty()) {
                        List<AssignedPackages> userAssignedPackages = this.assignedPackagesRepository
                                .findByUserIdAndUserType(userCredentials.get().getId(),
                                        userCredentials.get().getUserType());
                        this.assignedPackagesRepository.deleteAll(userAssignedPackages);

                    }
                    this.jobAppliedRepository.delete(appliedJob);
                    this.userRepository.delete(userCredentials.get());
                    this.candidateRepository.delete(candidate);
                    response.put("message", "Candidate Deleted Successfully");
                });
            } else {
                Optional<User> userCredentials = this.userRepository
                        .findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, candidate.getId());
                if (!userCredentials.isEmpty()) {
                    List<AssignedPackages> userAssignedPackages = this.assignedPackagesRepository
                            .findByUserIdAndUserType(userCredentials.get().getId(),
                                    userCredentials.get().getUserType());
                    this.assignedPackagesRepository.deleteAll(userAssignedPackages);
                }

                this.userRepository.delete(userCredentials.get());
                this.candidateRepository.delete(candidate);
                response.put("message", "Candidate Deleted Successfully");
            }

            return response;
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
            response.put("message", e.getMessage());
            return response;
        }

    }


    @Override
    public Map<String, String> updateCandidateStatus(CandidateStatusRequest candidateStatusRequest) {
        Map<String, String> response = new HashMap<>();
        Boolean disableCandidate = candidateStatusRequest.getDisableCandidate();
        Boolean commentDisable = candidateStatusRequest.getCommentDisable();
        Long candidateId = candidateStatusRequest.getId();
        if (disableCandidate != null && commentDisable != null && candidateId != null) {
            try {

                String respCompanh = candidateEnableDisable(candidateStatusRequest);
                response.put("companyStatus", respCompanh);

                String respComments = updatePostCommentsStatus(candidateStatusRequest);
                response.put("CommentsStatus", respComments);


            } catch (Exception e) {
                MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

            }
        } else {
            throw new RuntimeException("Pls Set the correct Data");
        }


        return response;
    }


    private String candidateEnableDisable(CandidateStatusRequest candidateStatusRequest) {
        String resp = "";
        try {
            Optional<Candidate> candidate = this.candidateRepository.findById(candidateStatusRequest.getId());
            if (candidate.isPresent()) {
                Candidate candidateEntity = candidate.get();

                // Update candidate status
                resp = updateCandidateStatus(candidateEntity, candidateStatusRequest.getDisableCandidate(), candidateStatusRequest.getCommentDisable());

                // Update user status
                resp = updateUserStatus(candidateStatusRequest.getId(), candidateStatusRequest.getDisableCandidate(), resp);

                // Update job status
                resp = updateJobStatus(candidateEntity, candidateStatusRequest.getDisableCandidate());


            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

        }
        return resp;
    }

    private String updateCandidateStatus(Candidate candidate, boolean disable, boolean commetsDisable) {
        String resp = "";
        try {
            candidate.setStatus(disable);
            candidate.setCommentDisable(commetsDisable);
            this.candidateRepository.save(candidate);
            resp = "candidate Update";
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

        }
        return resp;

    }

    private String updateUserStatus(Long candidateId, boolean disable, String currentResponse) {
        String resp = "";
        try {
            Optional<User> userRecord = this.userRepository.findByUserTypeAndTypeId(ConstantConfiguration.CANDIDATE, candidateId);
            if (userRecord.isPresent()) {
                User user = userRecord.get();
                user.setStatus(disable);
                this.userRepository.save(user);
                resp = "user Status Updated";
            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);

        }
        return resp;
    }

    private String updateJobStatus(Candidate candidate, boolean disable) {
        String resp = "";
        List<JobApplied> appliedJobs = this.jobAppliedRepository.findByCandidates(candidate);
        try {

            if (!appliedJobs.isEmpty()) {
                for (JobApplied appliedJob : appliedJobs) {
                    appliedJob.setStatus(disable);
                    appliedJob.setModifiedOn(candidate.getModifiedOn());
                }
                this.jobAppliedRepository.saveAll(appliedJobs);
                return "Job Status Has been Updated";
            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
            return "Failed to update job status: " + e.getMessage();
        }
        return resp;
    }


    private String updatePostCommentsStatus(CandidateStatusRequest candidateStatusRequest) {
        String resp = "";
        Optional<User> user = this.userRepository.findByUserTypeAndTypeId(
                ConstantConfiguration.CANDIDATE, candidateStatusRequest.getId());
        Optional<Candidate> candidate = this.candidateRepository.findById(candidateStatusRequest.getId());

        if (user.isPresent()) {
            Long candidateId = user.get().getId();
            List<PostComments> comments = this.postCommentsRepository.findByCandidateId(candidateId);

            if (!comments.isEmpty()) {
                for (PostComments postComment : comments) {
                    postComment.setStatus(candidate.get().isCommentDisable());
                    postComment.setModifiedOn(new Date());
                }
                this.postCommentsRepository.saveAll(comments);
                resp = "comment has been updated";
            }
        }


        return resp;
    }

    @Override
    public searchPeopleFilter getSearchFilterPeople(String profileHeadline) {
        searchPeopleFilter resp = new searchPeopleFilter();
        logger.info("line no 1271 method : getSearchFilterPeople payload getProfileHeadline {}", profileHeadline);
        try {
            logger.info("line no 1271 method : getSearchFilterPeople searching filters started");
            List<String> university = candidateRepository.findCandidatesByUniversity(profileHeadline);
            List<String> experience = candidateRepository.findCandidatesByExperience(profileHeadline);
            List<String> course = candidateRepository.findCandidatesByCourse(profileHeadline);
            List<String> location = candidateRepository.findCandidatesByLocation(profileHeadline);

            resp.setUniversity(university);
            resp.setExperience(experience);
            resp.setCourse(course);
            resp.setLocation(location);

        } catch (Exception e) {
            logger.error("Line no 1285, method: getSearchFilterPeople, Exception Message: {}", e.getMessage());
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        logger.error("Line no 1288, method: getSearchFilterPeople, Response : {}", resp.toString());
        return resp;
    }


    @Override
    public SearchedPeopleResponseWithPagination searchCandidateByFilters(FilterRequestPeople filterRequestPeople, Integer page, Integer size) {
        List<SearchedPeopleResponse> peopleResponses = new ArrayList<SearchedPeopleResponse>();
        SearchedPeopleResponseWithPagination response = new SearchedPeopleResponseWithPagination();
        Specification<Candidate> specification = null;
        try {
            Specification<City> containsCity = CandidateSpecification.containscity(filterRequestPeople.getLocations());

            List<City> citylist = cityRepository.findAll(containsCity);

            List<Integer> cityNames = new ArrayList<>();

            // Step 4: Use a for loop to extract city names
            for (City city : citylist) {
                cityNames.add(city.getId()); // Assuming City has a getName() method
            }

            specification = CandidateSpecification.filterCandidates(
                    true,
                    filterRequestPeople.getCourse(),
                    filterRequestPeople.getExperiences(),
                    cityNames,
                    filterRequestPeople.getUniversity()
            );

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));
            Page<com.tuespotsolutions.entity.Candidate> findAll = this.candidateRepository.findAll(specification, pageable);
            List<com.tuespotsolutions.entity.Candidate> content = findAll.getContent();
            List<searchPeopleFilter> searchPeopleFilters = new ArrayList<searchPeopleFilter>();

            for (Candidate data : content) {
                if (data.isStatus() && data.getCandidateEducation() != null && !data.getCandidateEducation().isEmpty()) {

                    if (!findAll.isEmpty()) {


                        User user = this.userRepository.findByUserTypeAndTypeId("CANDIDATE", data.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

                        System.err.println("line no 743 : " + user.getId());
                        Optional<OnlinePeopleStatus> onlinePeopleStatus = this.onlinePeopleStatusRepository
                                .findByUserId(user.getId());
                        SearchedPeopleResponse peopleResponse = new SearchedPeopleResponse();

                        String location = null;
                        if (data.getState() > 0 && data.getState() + "" != "" && data.getState() != null) {
                            State state = this.stateRepository.findById(data.getState()).orElseThrow(
                                    () -> new ResourceNotFoundException("State Id " + data.getState() + " is not exist"));
                            location = state.getStateTitle();
                        }

                        if (data.getDistrict() > 0 && data.getDistrict() + "" != "" && data.getDistrict() != null) {
                            District district = this.districtRepository.findById(data.getDistrict())
                                    .orElseThrow(() -> new ResourceNotFoundException(
                                            "District Id " + data.getDistrict() + " is not exist"));
                            location += ", " + district.getDistrictTitle();
                        }

                        if (data.getCity() > 0 && data.getCity() + "" != "" && data.getCity() != null) {
                            City city = this.cityRepository.findById(data.getCity()).orElseThrow(
                                    () -> new ResourceNotFoundException("City Id " + data.getCity() + " is not exist"));
                            location += ", " + city.getName();
                        }
                        peopleResponse.setId(data.getId());
                        if (data.getStorage() != null && data.getStorage().equalsIgnoreCase(StorageType.S3.name()))
                        {
                            String fileUrl = fileUploadS3.downloadFileFromS3(data.getImage());
                            if (fileUrl != null) {
                                peopleResponse.setProfileImage(fileUrl);
                            } else {
                                peopleResponse.setProfileImage(null);
                            }
                        }else {
                            String filePath = downloadResume + data.getImage();
                            peopleResponse.setProfileImage(filePath);
                        }
                        if (data.getPinCode() != null) {
                            peopleResponse.setLocation(location != null ? location : "" + ", " + data.getPinCode());
                        }
                        peopleResponse.setName(data.getName());
                        peopleResponse.setExperience(data.getExperience());
                        peopleResponse.setProfileHeadline(data.getProfileHeadline());
                        try {
                            List<CandidateEducation> canEductaion = candidateEducationRepository.findByCandidateId(data.getId());
                            canEductaion.forEach((education) -> {
                                peopleResponse.setEducation(education.getCourse());
                                peopleResponse.setCollege(education.getUniversity());
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        String skills = data.getCandidateSkills().stream()
                                .map(s -> s.getSkill()).collect(Collectors.joining(", "));


                        if (skills.isEmpty()) {
                            skills = null; // Set to null if no skills are present
                        }


                        peopleResponse.setSkills(skills);
                        TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
                        SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        timeStamp.setTimeZone(istTimeZone);
                        try {
                            if (onlinePeopleStatus.isPresent()) {
                                Date date = new Date();
                                String format = timeStamp.format(date);
                                Date parse = timeStamp.parse(format);
                                long createdTime = onlinePeopleStatus.get().getLastSeen().getTime();
                                long nowTime = parse.getTime();
                                long activeHours = nowTime - createdTime;

                                long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
                                long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
                                long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
                                long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
                                if (diffInSeconds >= 1 && diffInSeconds <= 59) {
                                    peopleResponse.setLastSeen(diffInSeconds + " sec");
                                    peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                                } else if (diffInSeconds > 59 && diffInHours < 1) {
                                    peopleResponse.setLastSeen(diffInMinutes + " mins");
                                    peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                                } else if (diffInHours >= 1 && diffInHours < 24) {
                                    peopleResponse.setLastSeen(diffInHours + " hour");
                                    peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                                } else {
                                    peopleResponse.setLastSeen(diffInDays + " day");
                                    peopleResponse.setLastSeenDate(onlinePeopleStatus.get().getLastSeen());
                                }

                            }
                        } catch (Exception e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }

                        peopleResponses.add(peopleResponse);


                        response.setContent(peopleResponses);
                        response.setLastPage(findAll.isLast());
                        response.setPageNumber(findAll.getNumber());
                        response.setPageSize(findAll.getSize());
                        response.setTotalElement(findAll.getTotalElements());
                        response.setTotalPages(findAll.getTotalPages());

                    }
                }

            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


        return response;
    }

    public double calculateCompletionPercentage(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new FieldAlreadyExistException("Candidate not found"));

        int totalFields = 43;
        int filledFields = 0;

        filledFields += countMainFields(candidate);
        filledFields += countEducationFields(candidate);
        filledFields += countExperienceFields(candidate);
        filledFields += countProjectFields(candidate);
        filledFields += countSalaryFields(candidate);
        filledFields += countSkillFields(candidate);

        return (double) filledFields / totalFields * 100;
    }

    private int countMainFields(Candidate candidate) {
        int filledFields = 0;

        filledFields += isNotEmpty(candidate.getName()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getEmail()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getMobileNumber()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getAddress()) ? 1 : 0;
        filledFields += (candidate.getCity() != null && candidate.getCity() != 0) ? 1 : 0;
        filledFields += (candidate.getState() != null && candidate.getState() != 0) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getExperience()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getResume()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getPanCard()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getProfileHeadline()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getDescription()) ? 1 : 0;
        filledFields += isNotEmpty(candidate.getImage()) ? 1 : 0;
        filledFields += (candidate.getCandidateExperiences() != null && !candidate.getCandidateExperiences().isEmpty()) ? 1 : 0;
        filledFields += (candidate.getCandidateSkills() != null && !candidate.getCandidateSkills().isEmpty()) ? 1 : 0;
        filledFields += (candidate.getCandidateLanguages() != null && !candidate.getCandidateLanguages().isEmpty()) ? 1 : 0;
        filledFields += (candidate.getCandidateProjects() != null && !candidate.getCandidateProjects().isEmpty()) ? 1 : 0;
        filledFields += (candidate.getCandidateSalaries() != null && !candidate.getCandidateSalaries().isEmpty()) ? 1 : 0;

        return filledFields;
    }

    private int countEducationFields(Candidate candidate) {
        int filledFields = 0;

        for (CandidateEducation education : candidateEducationRepository.findByCandidate(candidate)) {
            filledFields += isNotEmpty(education.getCourseDuration()) ? 1 : 0;
            filledFields += isNotEmpty(education.getCourse()) ? 1 : 0;
            filledFields += isNotEmpty(education.getUniversity()) ? 1 : 0;
            filledFields += (education.getMarks() != null && !Double.isInfinite(education.getMarks())) ? 1 : 0;
            filledFields += isNotEmpty(education.getGradingSystem()) ? 1 : 0;
        }

        return filledFields;
    }

    private int countExperienceFields(Candidate candidate) {
        int filledFields = 0;

        for (CandidateExperience experience : candidateExperienceRepository.findByCandidate(candidate)) {
            filledFields += isNotEmpty(experience.getCompanyName()) ? 1 : 0;
            filledFields += isNotEmpty(experience.getDesignation()) ? 1 : 0;
            filledFields += isNotEmpty(experience.getJobProfile()) ? 1 : 0;
            filledFields += isNotEmpty(experience.getCtcBreakup()) ? 1 : 0;
            filledFields += isNotEmpty(experience.getCtc()) ? 1 : 0;
            filledFields += isNotEmpty(experience.getSalaryInHandBreakup()) ? 1 : 0;
            filledFields += (experience.getJoingDate() != null) ? 1 : 0;
            filledFields += (experience.getEndDate() != null) ? 1 : 0;
        }

        return filledFields;
    }

    private int countProjectFields(Candidate candidate) {
        int filledFields = 0;

        for (CandidateProjects projects : candidateProjectsRepository.findByCandidate(candidate)) {
            filledFields += isNotEmpty(projects.getTitle()) ? 1 : 0;
            filledFields += isNotEmpty(projects.getClient()) ? 1 : 0;
            filledFields += isNotEmpty(projects.getRole()) ? 1 : 0;
            filledFields += (projects.getStartDate() != null) ? 1 : 0;
            filledFields += (projects.getEndDate() != null) ? 1 : 0;
            filledFields += (projects.getTeamSize() != null) ? 1 : 0;
            filledFields += isNotEmpty(projects.getDescription()) ? 1 : 0;
        }

        return filledFields;
    }

    private int countSalaryFields(Candidate candidate) {
        int filledFields = 0;

        for (CandidateSalary salary : candidateSalaryRepository.findByCandidate(candidate)) {
            filledFields += isNotEmpty(salary.getCurrentCtc()) ? 1 : 0;
            filledFields += isNotEmpty(salary.getCtcBreakup()) ? 1 : 0;
            filledFields += isNotEmpty(salary.getExpectedCtc()) ? 1 : 0;
            filledFields += isNotEmpty(salary.getNoticePeriod()) ? 1 : 0;
        }

        return filledFields;
    }

    private int countSkillFields(Candidate candidate) {
        int filledFields = 0;

        for (CandidateSkills skills : candidateSkillRepository.findByCandidate(candidate)) {
            filledFields += isNotEmpty(skills.getSkill()) ? 1 : 0;
        }

        return filledFields;
    }

    // Helper method to check if a string is not null or empty
    private boolean isNotEmpty(String value) {
        return value != null && !value.isEmpty();
    }


    public profilePercentage getCandidateCompletionStatus(Long candidateId) {
        profilePercentage status = new profilePercentage();
        status.setId(candidateId);
        status.setCompletionPercentage(calculateCompletionPercentage(candidateId));
        return status;
    }

    public Map<String, String> updateImage(CandiadateImage candiadateImage) {
        try {
            // Check if the Storage Preference is active (either LOCAL or S3)
            boolean isS3Active = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.S3, true)
                    .isPresent();
            boolean isLocalActive = uploadStoragePreferenceRepository
                    .findByStorageTypeAndIsActive(StorageType.LOCAL, true)
                    .isPresent();

            Candidate candidate = this.candidateRepository.findById(candiadateImage.getCandidateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate Not Exist"));

            // Upload Profile Image
            if (candiadateImage.getImage() != null && candiadateImage.getImage() != ""
                    && candiadateImage.getImage().contains("data:image")) {
                String uploadFile;
                String storageType;
                if (isS3Active) {
                    uploadFile = fileUploadS3.uploadFileToS3(candiadateImage.getImage(), bucketName);
                    storageType = StorageType.S3.name();
                } else if (isLocalActive) {
                    uploadFile = FileUpload.uploadFile(candiadateImage.getImage(), fileUploadUrl);
                    storageType = StorageType.LOCAL.name();
                } else {
                    throw new InvalidFileFormatException("Invalid storage configuration");
                }
                candidate.setImage(uploadFile);
                candidate.setStorage(storageType);
            }


            Candidate save = this.candidateRepository.save(candidate);


        } catch (Exception e) {
            e.printStackTrace();
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        Map<String, String> map = new HashedMap();
        map.put("message", "Image Updated SuccessFully");

        return map;
    }

}


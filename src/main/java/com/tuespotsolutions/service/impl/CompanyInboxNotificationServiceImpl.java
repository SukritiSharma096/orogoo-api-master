package com.tuespotsolutions.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.repository.*;
import com.tuespotsolutions.util.FileUploadS3;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateEducation;
import com.tuespotsolutions.entity.CandidateExperience;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.CandidateLanguages;
import com.tuespotsolutions.entity.CandidateProjects;
import com.tuespotsolutions.entity.CandidateSalary;
import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.District;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.InboxTimelineStatus;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.JobWorkMode;
import com.tuespotsolutions.entity.ShortListCompanyInbox;
import com.tuespotsolutions.entity.State;
import com.tuespotsolutions.models.CandidateAcceptedNotitications;
import com.tuespotsolutions.models.CandidateInboxResponse;
import com.tuespotsolutions.models.CandidateInboxResponseWithPagination;
import com.tuespotsolutions.models.CandidateLanguage;
import com.tuespotsolutions.models.CandidateProjectDetail;
import com.tuespotsolutions.models.CandidateRegistrationResponse;
import com.tuespotsolutions.models.CandidateRejectedNotifitations;
import com.tuespotsolutions.models.CandidateSalaryDetail;
import com.tuespotsolutions.models.CompanyInboxNotificationAcceptedByCandidate;
import com.tuespotsolutions.models.CompanyInboxNotificationDetails;
import com.tuespotsolutions.models.CompanyInboxNotificationAll;
import com.tuespotsolutions.models.CompanyInboxNotificationAllWithPagination;
import com.tuespotsolutions.models.CompanyInboxNotificationTrashList;
import com.tuespotsolutions.models.CompanyInboxNotificationResponseShortlisted;
import com.tuespotsolutions.models.CompanyInboxPagination;
import com.tuespotsolutions.models.CompanyInboxShortListWithPagination;
import com.tuespotsolutions.models.CompanyInboxTrashListWithPagination;
import com.tuespotsolutions.models.CompanyNotificationRejectedByCandidate;
import com.tuespotsolutions.models.CompanyResponse;
import com.tuespotsolutions.models.CompletedInterviewList;
import com.tuespotsolutions.models.InboxTimelineStatusResponse;
import com.tuespotsolutions.models.JobResponse;
import com.tuespotsolutions.models.NotificationCompletedByCompany;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CityRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.DistrictRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.InboxTimelineStatusRespository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.JobWorkModeRepository;
import com.tuespotsolutions.repository.StateRepository;
import com.tuespotsolutions.service.CompanyInboxNotificationService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CompanyInboxNotificationServiceImpl implements CompanyInboxNotificationService {

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private JobAppliedRepository jobAppliedRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	private CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	private StateRepository stateRepository;

	@Autowired
	private DistrictRepository districtRepository;

	@Autowired
	private JobWorkModeRepository jobWorkModeRepository;

	@Autowired
	private InboxTimelineStatusRespository inboxTimelineStatusRespository;

	@Autowired
	private InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${application.bucket.name}")
	private String bucketName;

	@Autowired
	private CityRepository cityRepository;

	@Value("${file.upload.path}")
	private String fileUploadUrl;

	@Value("${file.get.url}")
	private String downloadResume;

	@Override
	public CompanyInboxNotificationAllWithPagination getNotificationList(long companyId, Integer page, Integer size) {
		CompanyInboxNotificationAllWithPagination allWithPagination = new CompanyInboxNotificationAllWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);

			List<CompanyInboxNotification> companyInboxNotification = this.companyInboxNotificationRepository
					.findByCompanyId(companyId);

			List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();

			companyInboxNotification.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Optional<Candidate> findById = this.candidateRepository.findById(data.getCandidateId());
							

					CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();
					if(findById.isPresent()) {
						Candidate candidate = findById.get();

						TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
						SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						timeStamp.setTimeZone(istTimeZone);
						try {
							Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
							Date date = new Date();
							String format = timeStamp.format(date);
							Date parse = timeStamp.parse(format);
							long createdTime = createdOn.getTime();
							long nowTime = parse.getTime();
							long activeHours = nowTime - createdTime;

							long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
							long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
							long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
							long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
							if (diffInHours < 1) {
								companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
							} else if (diffInHours >= 1 && diffInHours < 24) {
								companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
							} else {
								companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
							}
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						companyInboxNotificationResponse.setCandidateName(candidate.getName());
						companyInboxNotificationResponse.setJobName(job.getTitle());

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
						companyInboxNotificationResponse.setDescription(candidate.getDescription());

						companyInboxNotificationResponse.setLocation("");

						if (!"".equalsIgnoreCase(city.getName()) && null != city.getName()) {
							companyInboxNotificationResponse.setCityName(city.getName());
						} else {
							companyInboxNotificationResponse.setCityName("");
						}
						if (!"".equalsIgnoreCase(candidate.getAddress()) && null != candidate.getAddress()) {
							companyInboxNotificationResponse.setAddress(candidate.getAddress());
						} else {
							companyInboxNotificationResponse.setAddress("");
						}
						if (!"".equalsIgnoreCase(district.getDistrictTitle()) && null != district.getDistrictTitle()) {
							companyInboxNotificationResponse.setDistrictTitle(district.getDistrictTitle());
						} else {
							companyInboxNotificationResponse.setDistrictTitle("");
						}
						if (!"".equalsIgnoreCase(state.getStateTitle()) && null != state.getStateTitle()) {
							companyInboxNotificationResponse.setStateTitle(state.getStateTitle());
						} else {
							companyInboxNotificationResponse.setStateTitle("");
						}
						if (!"".equalsIgnoreCase(candidate.getPinCode() + "") && null != candidate.getPinCode()) {
							companyInboxNotificationResponse.setPincode(candidate.getPinCode() + "");
						} else {
							companyInboxNotificationResponse.setPincode("");
						}
						if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
							String fileImageurl = fileUploadS3.downloadFileFromS3( candidate.getImage());
							companyInboxNotificationResponse.setResume(fileResumeUrl);
							companyInboxNotificationResponse.setCandidateImage(fileImageurl);
						}else
						{
							companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
							companyInboxNotificationResponse
									.setCandidateImage(this.downloadResume + candidate.getImage());
						}
						companyInboxNotificationResponse.setId(data.getId());
						companyInboxNotificationResponse.setStatus(data.getStatus());
						companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
						companyInboxNotificationResponse.setSelfCheck(data.isSelfCheck());

						if (data.getCurrentStatus() != null) {
							InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
									.findById(data.getCurrentStatus()).get();
							companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
						}

						companyInboxNotificationResponses.add(companyInboxNotificationResponse);
					}
				}
			});

			Collections.sort(companyInboxNotificationResponses, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});
			PageImpl<CompanyInboxNotificationAll> pageImplAllNotification = new PageImpl<CompanyInboxNotificationAll>(
					companyInboxNotificationResponses, pageable, companyInboxNotificationResponses.size());
			allWithPagination.setAllNotifications(pageImplAllNotification.getContent());
			allWithPagination.setLastPage(pageImplAllNotification.isLast());
			allWithPagination.setPageNumber(pageImplAllNotification.getNumber());
			allWithPagination.setPageSize(pageImplAllNotification.getSize());
			allWithPagination.setTotalElement(pageImplAllNotification.getTotalElements());
			allWithPagination.setTotalPages(pageImplAllNotification.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public CompanyInboxNotificationAllWithPagination getLatestNotification(long companyId,  Integer page, Integer size) {
		CompanyInboxNotificationAllWithPagination response = new CompanyInboxNotificationAllWithPagination();
		List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<CompanyInboxNotification> companyInboxNotification = this.companyInboxNotificationRepository
					.getLatestNotification(companyId, pageable);
			List<CompanyInboxNotification> content = companyInboxNotification.getContent();
			content.forEach(data -> {
				Job job = this.jobRepository.findById(data.getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
						.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

				CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
					Date date = new Date();
					String format = timeStamp.format(date);
					Date parse = timeStamp.parse(format);
					long createdTime = createdOn.getTime();
					long nowTime = parse.getTime();
					long activeHours = nowTime - createdTime;

					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
					if (diffInHours < 1) {
						companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
					} else {
						companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
					}
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				companyInboxNotificationResponse.setCandidateName(candidate.getName());
				if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
					companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
				}else
				{
					companyInboxNotificationResponse.setCandidateImage(downloadResume + candidate.getImage());
				}
				companyInboxNotificationResponse.setJobName(job.getTitle());
				companyInboxNotificationResponse.setLocation(null);
				companyInboxNotificationResponse.setId(data.getId());
				companyInboxNotificationResponse.setSelfCheck(false);
				companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
				if (data.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(data.getCurrentStatus()).get();
					companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}
				companyInboxNotificationResponses.add(companyInboxNotificationResponse);
			});

			response.setAllNotifications(companyInboxNotificationResponses);
			response.setLastPage(companyInboxNotification.isLast());
			response.setPageNumber(companyInboxNotification.getNumber());
			response.setPageSize(companyInboxNotification.getSize());
			response.setTotalElement(companyInboxNotification.getTotalElements());
			response.setTotalPages(companyInboxNotification.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public CompanyInboxNotificationDetails getNotificationDetails(long notificationId) {
		CompanyInboxNotificationDetails companyInboxNotificationDetails = new CompanyInboxNotificationDetails();
		try {
			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository
					.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("CompanyInboxNotification Not Found"));

			Candidate candidate = this.candidateRepository.findById(companyInboxNotification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(companyInboxNotification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(companyInboxNotification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			companyInboxNotificationDetails.setNotificationId(companyInboxNotification.getId());
			companyInboxNotificationDetails.setNotifcationDate(companyInboxNotification.getCreatedOn() + "");

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(companyInboxNotification.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInHours + " hour");
				} else {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInDays + " day");
				}

				companyInboxNotificationDetails.setId(candidate.getId());
				companyInboxNotificationDetails.setEmail(candidate.getEmail());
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

				companyInboxNotificationDetails.setCompanyId(company.getId());
				companyInboxNotificationDetails.setCandidateId(candidate.getId());
				String address = "";
				if (candidate.getAddress() != null) {
					address = candidate.getAddress();
				}
				String cityName = "";
				if (city.getName() != null) {
					cityName = city.getName();
				}
				String distName = "";
				if (district.getDistrictTitle() != null) {
					distName = district.getDistrictTitle();
				}
				String stateName = "";
				if (state.getStateTitle() != null) {
					stateName = state.getStateTitle();
				}
				if (!cityName.equalsIgnoreCase("") && !distName.equalsIgnoreCase("")
						&& !stateName.equalsIgnoreCase("")) {
					companyInboxNotificationDetails
							.setLocation(address + " " + cityName + " dist. " + distName + " state : " + stateName);
				} else {
					companyInboxNotificationDetails.setLocation("--");
				}

				companyInboxNotificationDetails.setMobileNumber(candidate.getMobileNumber());
				companyInboxNotificationDetails.setName(candidate.getName());
				companyInboxNotificationDetails.setPinCode(candidate.getPinCode());
				if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
					String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
					companyInboxNotificationDetails.setResume(fileResumeUrl);
					companyInboxNotificationDetails.setImage(fileImageUrl);
				}else {
					companyInboxNotificationDetails.setResume(downloadResume + candidate.getResume());
					companyInboxNotificationDetails.setImage(downloadResume + candidate.getImage());
				}
				companyInboxNotificationDetails.setCity(city.getName());
				companyInboxNotificationDetails.setCityId(city.getId());
				companyInboxNotificationDetails.setDateOfBirth(candidate.getDateOfBirth());
				companyInboxNotificationDetails.setDistrict(district.getDistrictTitle());
				companyInboxNotificationDetails.setDistrictId(district.getDistrictId());
				companyInboxNotificationDetails.setId(candidate.getId());
				companyInboxNotificationDetails.setPanCard(candidate.getPanCard());
				companyInboxNotificationDetails.setState(state.getStateTitle());
				companyInboxNotificationDetails.setStateId(state.getStateId());
				companyInboxNotificationDetails.setAboutYourSelf(candidate.getDescription());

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
					companyInboxNotificationDetails.setCandidateEducation(educationList);
				});

				List<CandidateExperience> candidateExperiences = candidate.getCandidateExperiences();
				List<com.tuespotsolutions.models.CandidateExperience> candidateExerienceList = new ArrayList<com.tuespotsolutions.models.CandidateExperience>();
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
					candidateExerienceList.add(candidateExperience);
					companyInboxNotificationDetails.setCandidateExperience(candidateExerienceList);
				});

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
					companyInboxNotificationDetails.setCandidateLanguage(languageList);
				});

				List<CandidateProjects> candidateProjects = candidate.getCandidateProjects();
				List<CandidateProjectDetail> projectsList = new ArrayList<CandidateProjectDetail>();
				candidateProjects.forEach(projects -> {
					CandidateProjectDetail candidateProjectDetail = new CandidateProjectDetail();
					candidateProjectDetail.setId(projects.getId());
					candidateProjectDetail.setTitle(projects.getTitle());
					candidateProjectDetail.setClient(projects.getClient());
					candidateProjectDetail.setDescription(projects.getDescription());
					candidateProjectDetail.setLocation(projects.getLocation());

					candidateProjectDetail.setNatureOfEmployement(projects.getNatureOfEmployement());
					candidateProjectDetail.setProjectEndDate(projects.getEndDate());
					candidateProjectDetail.setProjectStartDate(projects.getStartDate());
					candidateProjectDetail.setProjectStatus(true);
					candidateProjectDetail.setRole(projects.getRole());
					candidateProjectDetail.setRoleDescription(projects.getRoleDescription());
					candidateProjectDetail.setSkillSet(projects.getSkillSet());
					candidateProjectDetail.setTeamSize(projects.getTeamSize());
					projectsList.add(candidateProjectDetail);
					companyInboxNotificationDetails.setCandidateProjectDetail(projectsList);
				});

				List<CandidateSalary> candidateSalaries = candidate.getCandidateSalaries();
				List<CandidateSalaryDetail> salaryList = new ArrayList<CandidateSalaryDetail>();
				candidateSalaries.forEach(salary -> {
					CandidateSalaryDetail candidateSalaryDetail = new CandidateSalaryDetail();
					candidateSalaryDetail.setId(salary.getId());
					candidateSalaryDetail.setCurrentCtc(salary.getCurrentCtc());
					candidateSalaryDetail.setExpectedCtc(salary.getExpectedCtc());
					candidateSalaryDetail.setNoticePeriod(salary.getNoticePeriod());
					salaryList.add(candidateSalaryDetail);
					companyInboxNotificationDetails.setCandidateSalary(salaryList);
				});

				JobResponse jobResponse = new JobResponse();
				jobResponse.setDepartment(job.getDepartment());
				jobResponse.setDescription(job.getDescription());
				jobResponse.setExperience(job.getExperience());
				jobResponse.setId(job.getId());
				jobResponse.setJobType(job.getJobType());
				jobResponse.setLocation(job.getLocation());
				jobResponse.setSkills(job.getSkills());
				jobResponse.setStatus(job.isStatus());
				jobResponse.setTitle(job.getTitle());

				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setEmail(company.getEmail());
				companyResponse.setName(company.getName());
				companyResponse.setId(company.getId());
				jobResponse.setCompany(companyResponse);
				if(candidate.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
					jobResponse.setLogo(fileLogoUrl);
				}else {
					jobResponse.setLogo(this.downloadResume + company.getLogo());
				}
				companyInboxNotificationDetails.setJobResponse(jobResponse);
				List<InboxTimeLineStatusLogs> inboxStatusLogs = this.inboxTimeLineStatusLogsRepository
						.findByNotificationIdAndCompanyIdAndCandidateIdAndJobId(companyInboxNotification.getId(),
								company.getId(), candidate.getId(), job.getId());
				List<InboxTimelineStatusResponse> timeLine = new LinkedList<InboxTimelineStatusResponse>();
				inboxStatusLogs.forEach(logs -> {
					InboxTimelineStatusResponse logsData = new InboxTimelineStatusResponse();
					logsData.setCreatedOn(logs.getCreatedOn());
					logsData.setId(logs.getId());
					logsData.setModifiedOn(logs.getModifiedOn());
					if (logsData.getRole().equalsIgnoreCase(ConstantConfiguration.CANDIDATE)) {
						logsData.setName(candidate.getName());
					}

					if (logsData.getRole().equalsIgnoreCase(ConstantConfiguration.COMPANY)) {
						logsData.setName(company.getName());
					}

					//logsData.setRole(logs.getRole());
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(logs.getStatusId()).get();
					logsData.setStatus(inboxTimelineStatus.getRole());
					timeLine.add(logsData);

				});
				if (companyInboxNotification.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(companyInboxNotification.getCurrentStatus()).get();
					companyInboxNotificationDetails.setCurrentStatus(inboxTimelineStatus.getStatus());
				}
				companyInboxNotificationDetails.setTimeLine(timeLine);

			} catch (ParseException e) {
				e.printStackTrace();
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyInboxNotificationDetails;
	}

	@Override
	public void setSeenStatusOnNotifiation(long notificationId) {
		try {
			CompanyInboxNotification notification = this.companyInboxNotificationRepository.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("CompanyInboxNotification Not Found"));
			notification.setStatusSeen(ConstantConfiguration.NOTIFICATION_SEEN);
			this.companyInboxNotificationRepository.save(notification);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public List<CompanyInboxNotificationAll> shortListCompanyInbox(List<Long> notificationId) {
		List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();
		try {
			List<CompanyInboxNotification> inboxList = this.companyInboxNotificationRepository
					.findAllById(notificationId);
			inboxList.forEach(inbox -> {

				if (inbox.getStatus().equalsIgnoreCase(ConstantConfiguration.NOTIFICATION_SHORTLISTED)) {

				} else {

					java.util.Date utilDate = new java.util.Date();
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					String sqlDate = timeStamp.format(utilDate.getTime());
					inbox.setModifiedOn(sqlDate);
					inbox.setCurrentStatus(12L);
					inbox.setStatus(ConstantConfiguration.NOTIFICATION_SHORTLISTED);

					InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
					//inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
					inboxTimeLineStatusLogsForCandidate.setCandidateId(inbox.getCandidateId());
					inboxTimeLineStatusLogsForCandidate.setCompanyId(inbox.getCompanyId());
					inboxTimeLineStatusLogsForCandidate.setJobId(inbox.getJobId());
					inboxTimeLineStatusLogsForCandidate.setNotificationId(inbox.getId());
					inboxTimeLineStatusLogsForCandidate.setStatusId(12L);
					inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
					inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
					inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
				}

			});

			List<CompanyInboxNotification> saveAll = this.companyInboxNotificationRepository.saveAll(inboxList);
			saveAll.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
						} else {
							companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					companyInboxNotificationResponse.setCandidateName(candidate.getName());
					companyInboxNotificationResponse.setJobName(job.getTitle());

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

					companyInboxNotificationResponse.setDescription(candidate.getDescription());
					companyInboxNotificationResponse.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						companyInboxNotificationResponse.setResume(fileResumeUrl);
						companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
					}else {
						companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
						companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					companyInboxNotificationResponse.setId(data.getId());
					companyInboxNotificationResponse.setStatus(data.getStatus());
					companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
					companyInboxNotificationResponses.add(companyInboxNotificationResponse);
				}
			});

			Collections.sort(companyInboxNotificationResponses, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyInboxNotificationResponses;
	}

	@Override
	public List<CompanyInboxNotificationAll> trashListCompanyInbox(List<Long> notificationId) {
		List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();
		try {
			notificationId.forEach(id -> {
				System.err.println("notification : " + this.companyInboxNotificationRepository.findById(id).get());
			});

			List<CompanyInboxNotification> inboxList = this.companyInboxNotificationRepository
					.findAllById(notificationId);
			List<CompanyInboxNotification> updateInbox = new ArrayList<CompanyInboxNotification>();
			inboxList.forEach(inbox -> {

				if (inbox.getStatus().equalsIgnoreCase(ConstantConfiguration.NOTIFICATION_TRASH)) {

				} else {
					java.util.Date utilDate = new java.util.Date();
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					String sqlDate = timeStamp.format(utilDate.getTime());

					inbox.setModifiedOn(sqlDate);
					inbox.setStatus(ConstantConfiguration.NOTIFICATION_TRASH);
					// updateInbox.add(inbox);
					inbox.setCurrentStatus(14L);
					this.companyInboxNotificationRepository.save(inbox);

					InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
					//inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
					inboxTimeLineStatusLogsForCandidate.setCandidateId(inbox.getCandidateId());
					inboxTimeLineStatusLogsForCandidate.setCompanyId(inbox.getCompanyId());
					inboxTimeLineStatusLogsForCandidate.setJobId(inbox.getJobId());
					inboxTimeLineStatusLogsForCandidate.setNotificationId(inbox.getId());
					inboxTimeLineStatusLogsForCandidate.setStatusId(14L);
					inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
					inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
					inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
				}

			});

			List<CompanyInboxNotification> saveAll = this.companyInboxNotificationRepository.saveAll(updateInbox);

			saveAll.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
						} else {
							companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					companyInboxNotificationResponse.setCandidateName(candidate.getName());
					companyInboxNotificationResponse.setJobName(job.getTitle());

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

					companyInboxNotificationResponse.setDescription(candidate.getDescription());
					companyInboxNotificationResponse.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						companyInboxNotificationResponse.setResume(fileResumeUrl);
						companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
					}else {
						companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
						companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					companyInboxNotificationResponse.setId(data.getId());
					companyInboxNotificationResponse.setStatus(data.getStatus());
					companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
					companyInboxNotificationResponses.add(companyInboxNotificationResponse);
				}
			});

			Collections.sort(companyInboxNotificationResponses, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyInboxNotificationResponses;
	}

	@Override
	public CompanyInboxNotificationAllWithPagination getShortListCompanyInbox(long companyId, Integer page,
			Integer size) {
		CompanyInboxNotificationAllWithPagination allWithPagination = new CompanyInboxNotificationAllWithPagination();
		try {
			List<CompanyInboxNotification> companyInboxNotification = this.companyInboxNotificationRepository
					.findByCompanyId(companyId);
			List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();
			companyInboxNotification.forEach(data -> {

				if (data.getStatus().equalsIgnoreCase(ConstantConfiguration.NOTIFICATION_SHORTLISTED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
						} else {
							companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					companyInboxNotificationResponse.setCandidateName(candidate.getName());
					companyInboxNotificationResponse.setJobName(job.getTitle());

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

					companyInboxNotificationResponse.setDescription(candidate.getDescription());
					companyInboxNotificationResponse.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						companyInboxNotificationResponse.setResume(fileResumeUrl);
						companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
					}else {
						companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
						companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					companyInboxNotificationResponse.setId(data.getId());
					companyInboxNotificationResponse.setStatus(data.getStatus());
					companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					companyInboxNotificationResponses.add(companyInboxNotificationResponse);
				}
			});

			Collections.sort(companyInboxNotificationResponses, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			Pageable pageable = PageRequest.of(page, size);

			PageImpl<CompanyInboxNotificationAll> pageImplAllNotification = new PageImpl<CompanyInboxNotificationAll>(
					companyInboxNotificationResponses, pageable, companyInboxNotificationResponses.size());
			allWithPagination.setAllNotifications(pageImplAllNotification.getContent());
			allWithPagination.setLastPage(pageImplAllNotification.isLast());
			allWithPagination.setPageNumber(pageImplAllNotification.getNumber());
			allWithPagination.setPageSize(pageImplAllNotification.getSize());
			allWithPagination.setTotalElement(pageImplAllNotification.getTotalElements());
			allWithPagination.setTotalPages(pageImplAllNotification.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public CompanyInboxNotificationAllWithPagination getTrashListCompanyInbox(long companyId, Integer page,
			Integer size) {
		CompanyInboxNotificationAllWithPagination allWithPagination = new CompanyInboxNotificationAllWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);

			List<CompanyInboxNotification> companyInboxNotification = this.companyInboxNotificationRepository
					.findByCompanyId(companyId);
			List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new ArrayList<CompanyInboxNotificationAll>();
			companyInboxNotification.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_TRASH)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
						} else {
							companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					companyInboxNotificationResponse.setCandidateName(candidate.getName());
					companyInboxNotificationResponse.setJobName(job.getTitle());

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

					companyInboxNotificationResponse.setDescription(candidate.getDescription());
					companyInboxNotificationResponse.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						companyInboxNotificationResponse.setResume(fileResumeUrl);
						companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
					}else {
						companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
						companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					companyInboxNotificationResponse.setId(data.getId());
					companyInboxNotificationResponse.setStatus(data.getStatus());
					companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					companyInboxNotificationResponses.add(companyInboxNotificationResponse);
				}
			});

			Collections.sort(companyInboxNotificationResponses, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			PageImpl<CompanyInboxNotificationAll> pageImplAllNotification = new PageImpl<CompanyInboxNotificationAll>(
					companyInboxNotificationResponses, pageable, companyInboxNotificationResponses.size());
			allWithPagination.setAllNotifications(pageImplAllNotification.getContent());
			allWithPagination.setLastPage(pageImplAllNotification.isLast());
			allWithPagination.setPageNumber(pageImplAllNotification.getNumber());
			allWithPagination.setPageSize(pageImplAllNotification.getSize());
			allWithPagination.setTotalElement(pageImplAllNotification.getTotalElements());
			allWithPagination.setTotalPages(pageImplAllNotification.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public CompanyInboxPagination getAllComapanyNotifications(long companyId, Integer page, Integer size) {
		CompanyInboxPagination companyInboxPagination = new CompanyInboxPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);

			List<CompanyInboxNotification> findByCompanyId = this.companyInboxNotificationRepository
					.findByCompanyId(companyId);

			List<CompanyInboxNotificationAll> allNotifications = new ArrayList<CompanyInboxNotificationAll>();
			List<CompanyInboxNotificationResponseShortlisted> shortListedNotifications = new ArrayList<CompanyInboxNotificationResponseShortlisted>();
			List<CompanyInboxNotificationTrashList> trashNotication = new ArrayList<CompanyInboxNotificationTrashList>();
			findByCompanyId.forEach(data -> {
				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_TRASH)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationTrashList trashNoticationData = new CompanyInboxNotificationTrashList();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							trashNoticationData.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							trashNoticationData.setActiveHour(diffInHours + " hour");
						} else {
							trashNoticationData.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					trashNoticationData.setCandidateName(candidate.getName());
					trashNoticationData.setJobName(job.getTitle());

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

					trashNoticationData.setDescription(candidate.getDescription());
					trashNoticationData.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if (candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						trashNoticationData.setResume(fileResumeUrl);
						trashNoticationData.setCandidateImage(fileImageUrl);
					}else {
						trashNoticationData.setResume(this.downloadResume + candidate.getResume());
						trashNoticationData.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					trashNoticationData.setId(data.getId());
					trashNoticationData.setStatus(data.getStatus());
					trashNoticationData.setStatusSeen(data.getStatusSeen());
					trashNotication.add(trashNoticationData);
				}

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationAll companyInboxNotificationAll = new CompanyInboxNotificationAll();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							companyInboxNotificationAll.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							companyInboxNotificationAll.setActiveHour(diffInHours + " hour");
						} else {
							companyInboxNotificationAll.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					companyInboxNotificationAll.setCandidateName(candidate.getName());
					companyInboxNotificationAll.setJobName(job.getTitle());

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

					companyInboxNotificationAll.setDescription(candidate.getDescription());
					companyInboxNotificationAll.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						companyInboxNotificationAll.setResume(fileResumeUrl);
					}else {
						companyInboxNotificationAll.setResume(this.downloadResume + candidate.getResume());
						companyInboxNotificationAll.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					companyInboxNotificationAll.setId(data.getId());
					companyInboxNotificationAll.setStatus(data.getStatus());
					companyInboxNotificationAll.setStatusSeen(data.getStatusSeen());
					allNotifications.add(companyInboxNotificationAll);
				}

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_SHORTLISTED)) {

					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
							.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

					CompanyInboxNotificationResponseShortlisted shortlistNotifications = new CompanyInboxNotificationResponseShortlisted();

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
						Date date = new Date();
						String format = timeStamp.format(date);
						Date parse = timeStamp.parse(format);
						long createdTime = createdOn.getTime();
						long nowTime = parse.getTime();
						long activeHours = nowTime - createdTime;

						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
						if (diffInHours < 1) {
							shortlistNotifications.setActiveHour(diffInMinutes + " mins");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							shortlistNotifications.setActiveHour(diffInHours + " hour");
						} else {
							shortlistNotifications.setActiveHour(diffInDays + " day");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					shortlistNotifications.setCandidateName(candidate.getName());
					shortlistNotifications.setJobName(job.getTitle());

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

					shortlistNotifications.setDescription(candidate.getDescription());
					shortlistNotifications.setLocation(
							candidate.getAddress() + ", " + city.getName() + " " + district.getDistrictTitle() + ", "
									+ state.getStateTitle() + ", " + candidate.getPinCode());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						shortlistNotifications.setResume(fileResumeUrl);
						shortlistNotifications.setCandidateImage(fileImageUrl);
					}else {
						shortlistNotifications.setResume(this.downloadResume + candidate.getResume());
						shortlistNotifications.setCandidateImage(this.downloadResume + candidate.getImage());
					}
					shortlistNotifications.setId(data.getId());
					shortlistNotifications.setStatus(data.getStatus());
					shortlistNotifications.setStatusSeen(data.getStatusSeen());
					shortListedNotifications.add(shortlistNotifications);
				}

			});

			Collections.sort(allNotifications, new Comparator<CompanyInboxNotificationAll>() {

				@Override
				public int compare(CompanyInboxNotificationAll o1, CompanyInboxNotificationAll o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			Collections.sort(shortListedNotifications, new Comparator<CompanyInboxNotificationResponseShortlisted>() {

				@Override
				public int compare(CompanyInboxNotificationResponseShortlisted o1,
						CompanyInboxNotificationResponseShortlisted o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			Collections.sort(trashNotication, new Comparator<CompanyInboxNotificationTrashList>() {

				@Override
				public int compare(CompanyInboxNotificationTrashList o1, CompanyInboxNotificationTrashList o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			PageImpl<CompanyInboxNotificationAll> pageImplAllNotification = new PageImpl<CompanyInboxNotificationAll>(
					allNotifications, pageable, allNotifications.size());
			CompanyInboxNotificationAllWithPagination allWithPagination = new CompanyInboxNotificationAllWithPagination();
			allWithPagination.setAllNotifications(pageImplAllNotification.getContent());
			allWithPagination.setLastPage(pageImplAllNotification.isLast());
			allWithPagination.setPageNumber(pageImplAllNotification.getNumber());
			allWithPagination.setPageSize(pageImplAllNotification.getSize());
			allWithPagination.setTotalElement(pageImplAllNotification.getTotalElements());
			allWithPagination.setTotalPages(pageImplAllNotification.getTotalPages());

			PageImpl<CompanyInboxNotificationResponseShortlisted> pageImplShortList = new PageImpl<CompanyInboxNotificationResponseShortlisted>(
					shortListedNotifications, pageable, shortListedNotifications.size());
			CompanyInboxShortListWithPagination shortListedNotification = new CompanyInboxShortListWithPagination();
			shortListedNotification.setShortListNotifications(pageImplShortList.getContent());
			shortListedNotification.setLastPage(pageImplShortList.isLast());
			shortListedNotification.setPageNumber(pageImplShortList.getNumber());
			shortListedNotification.setPageSize(pageImplShortList.getSize());
			shortListedNotification.setTotalElement(pageImplShortList.getTotalElements());
			shortListedNotification.setTotalPages(pageImplShortList.getTotalPages());

			PageImpl<CompanyInboxNotificationTrashList> pageImplTrashList = new PageImpl<CompanyInboxNotificationTrashList>(
					trashNotication, pageable, trashNotication.size());
			CompanyInboxTrashListWithPagination trashListNotification = new CompanyInboxTrashListWithPagination();
			trashListNotification.setTrashNotifications(pageImplTrashList.getContent());
			trashListNotification.setLastPage(pageImplTrashList.isLast());
			trashListNotification.setPageNumber(pageImplTrashList.getNumber());
			trashListNotification.setPageSize(pageImplTrashList.getSize());
			trashListNotification.setTotalElement(pageImplTrashList.getTotalElements());
			trashListNotification.setTotalPages(pageImplTrashList.getTotalPages());

			// response
			companyInboxPagination.setAllNotifications(allWithPagination);
			companyInboxPagination.setShortList(shortListedNotification);
			companyInboxPagination.setTrashList(trashListNotification);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyInboxPagination;
	}

	@Override
	public CandidateAcceptedNotitications getNotificationsAcceptedByCandidate(long companyId, Integer page,
			Integer size) {
		// CandidateAcceptedNotitications
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		List<CandidateInboxResponse> accpetedNotiticationList = new ArrayList<CandidateInboxResponse>();
		Page<CandidateInboxNotification> notiticationWithPagination = this.candidateInboxNotificationRepository
				.getByCompanyIdAndStatusSeen(pageable, companyId, ConstantConfiguration.NOTIFICATION_SHORTLISTED);
		List<CandidateInboxNotification> content = notiticationWithPagination.getContent();

		System.out.println(content.toString());
		content.forEach(data -> {

			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(data.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					candidateInboxResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					candidateInboxResponse.setActiveHour(diffInHours + " hour");
				} else {
					candidateInboxResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			candidateInboxResponse.setCompanyName(company.getName());
			candidateInboxResponse.setJobName(job.getTitle());
			candidateInboxResponse.setLocation(job.getLocation());
			candidateInboxResponse.setId(data.getId());
			if(job.getCompany().getStorage() != null && job.getCompany().getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				candidateInboxResponse.setCompanyLogo(fileLogoUrl);
			}else {
				candidateInboxResponse.setCompanyLogo(this.downloadResume + company.getLogo());
			}
			candidateInboxResponse.setExperience(job.getExperience());
			System.err.println(job.getDescription());
			candidateInboxResponse.setDescription(job.getDescription());
			candidateInboxResponse.setStatus(data.getStatus());
			candidateInboxResponse.setStatusSeen(data.getStatusSeen());
			accpetedNotiticationList.add(candidateInboxResponse);
		});
		CandidateAcceptedNotitications pageImplAllNotification = new CandidateAcceptedNotitications();
		pageImplAllNotification.setAcceptedNotitications(accpetedNotiticationList);
		pageImplAllNotification.setLastPage(notiticationWithPagination.isLast());
		pageImplAllNotification.setPageNumber(notiticationWithPagination.getNumber());
		pageImplAllNotification.setPageSize(notiticationWithPagination.getSize());
		pageImplAllNotification.setTotalElement(notiticationWithPagination.getTotalElements());
		pageImplAllNotification.setTotalPages(notiticationWithPagination.getTotalPages());
		return pageImplAllNotification;
	}

	@Override
	public CandidateRejectedNotifitations getNotifiationRejectedByCandiate(long companyId, Integer page, Integer size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<CandidateInboxNotification> notiticationWithPagination = this.candidateInboxNotificationRepository
				.getByCompanyIdAndStatusSeen(pageable, companyId, ConstantConfiguration.NOTIFICATION_TRASH);

		List<CandidateInboxNotification> content = notiticationWithPagination.getContent();

		List<CandidateInboxResponse> rejectedNotiticationList = new LinkedList<CandidateInboxResponse>();

		content.forEach(data -> {

			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(data.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					candidateInboxResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					candidateInboxResponse.setActiveHour(diffInHours + " hour");
				} else {
					candidateInboxResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			candidateInboxResponse.setCompanyName(company.getName());
			candidateInboxResponse.setJobName(job.getTitle());
			candidateInboxResponse.setLocation(job.getLocation());
			candidateInboxResponse.setId(data.getId());
			if(job.getCompany().getStorage() != null && job.getCompany().getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				candidateInboxResponse.setCompanyLogo(fileLogoUrl);
			}else {
				candidateInboxResponse.setCompanyLogo(this.downloadResume + company.getLogo());
			}
			candidateInboxResponse.setExperience(job.getExperience());
			System.err.println(job.getDescription());
			candidateInboxResponse.setDescription(job.getDescription());
			candidateInboxResponse.setStatus(data.getStatus());
			candidateInboxResponse.setStatusSeen(data.getStatusSeen());
			rejectedNotiticationList.add(candidateInboxResponse);
		});
		CandidateRejectedNotifitations candidateRejectedNotifitations = new CandidateRejectedNotifitations();
		candidateRejectedNotifitations.setRejectedNotitifations(rejectedNotiticationList);
		candidateRejectedNotifitations.setLastPage(notiticationWithPagination.isLast());
		candidateRejectedNotifitations.setPageNumber(notiticationWithPagination.getNumber());
		candidateRejectedNotifitations.setPageSize(notiticationWithPagination.getSize());
		candidateRejectedNotifitations.setTotalElement(notiticationWithPagination.getTotalElements());
		candidateRejectedNotifitations.setTotalPages(notiticationWithPagination.getTotalPages());
		return candidateRejectedNotifitations;
	}

	@Override
	public CompletedInterviewList getNotifiationCompletedByCandiate(long companyId, Integer page, Integer size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<CandidateInboxNotification> notiticationWithPagination = this.candidateInboxNotificationRepository
				.getByCompanyIdAndStatusSeen(pageable, companyId, ConstantConfiguration.NOTIFICATION_COMPLETED);
		List<CandidateInboxResponse> rejectedNotiticationList = new LinkedList<CandidateInboxResponse>();
		notiticationWithPagination.forEach(data -> {
			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(data.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					candidateInboxResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					candidateInboxResponse.setActiveHour(diffInHours + " hour");
				} else {
					candidateInboxResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			candidateInboxResponse.setCompanyName(company.getName());
			candidateInboxResponse.setJobName(job.getTitle());
			candidateInboxResponse.setLocation(job.getLocation());
			candidateInboxResponse.setId(data.getId());
			if(job.getCompany().getStorage() != null && job.getCompany().getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				candidateInboxResponse.setCompanyLogo(fileLogoUrl);
			}else {
				candidateInboxResponse.setCompanyLogo(this.downloadResume + company.getLogo());
			}
			candidateInboxResponse.setExperience(job.getExperience());
			System.err.println(job.getDescription());
			candidateInboxResponse.setDescription(job.getDescription());
			candidateInboxResponse.setStatus(data.getStatus());
			candidateInboxResponse.setStatusSeen(data.getStatusSeen());
			rejectedNotiticationList.add(candidateInboxResponse);
		});
		CompletedInterviewList candidateRejectedNotifitations = new CompletedInterviewList();
		candidateRejectedNotifitations.setCompletedNotitifations(rejectedNotiticationList);
		candidateRejectedNotifitations.setLastPage(notiticationWithPagination.isLast());
		candidateRejectedNotifitations.setPageNumber(notiticationWithPagination.getNumber());
		candidateRejectedNotifitations.setPageSize(notiticationWithPagination.getSize());
		candidateRejectedNotifitations.setTotalElement(notiticationWithPagination.getTotalElements());
		candidateRejectedNotifitations.setTotalPages(notiticationWithPagination.getTotalPages());
		return candidateRejectedNotifitations;
	}

	@Override
	public Map<String, String> markInterviewNotitfationCompleted(long notifationId) {
		CandidateInboxNotification notification = this.candidateInboxNotificationRepository.findById(notifationId)
				.orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));
		notification.setStatus(ConstantConfiguration.NOTIFICATION_COMPLETED);
		this.candidateInboxNotificationRepository.save(notification);
		Map<String, String> resp = new HashMap<String, String>();
		resp.put("message", "Interview Completed");
		return resp;
	}

	@Override
	public CompanyInboxNotificationAcceptedByCandidate getNotificationByAcceptedByCandidate(long companyId,
			Integer page, Integer size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<CompanyInboxNotification> notication = this.companyInboxNotificationRepository
				.findByCompanyIdAndStatus(pageable, companyId, ConstantConfiguration.NOTIFICATION_APPROVED);
		List<CompanyInboxNotificationAll> responseContent = new LinkedList<CompanyInboxNotificationAll>();
		List<CompanyInboxNotification> content = notication.getContent();
		content.forEach(data -> {
			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
				} else {
					companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			companyInboxNotificationResponse.setCandidateName(candidate.getName());
			companyInboxNotificationResponse.setJobName(job.getTitle());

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

			companyInboxNotificationResponse.setDescription(candidate.getDescription());
			if (!"".equalsIgnoreCase(city.getName()) && null != city.getName()) {
				companyInboxNotificationResponse.setCityName(city.getName());
			} else {
				companyInboxNotificationResponse.setCityName("");
			}
			if (!"".equalsIgnoreCase(candidate.getAddress()) && null != candidate.getAddress()) {
				companyInboxNotificationResponse.setAddress(candidate.getAddress());
			} else {
				companyInboxNotificationResponse.setAddress("");
			}
			if (!"".equalsIgnoreCase(district.getDistrictTitle()) && null != district.getDistrictTitle()) {
				companyInboxNotificationResponse.setDistrictTitle(district.getDistrictTitle());
			} else {
				companyInboxNotificationResponse.setDistrictTitle("");
			}
			if (!"".equalsIgnoreCase(state.getStateTitle()) && null != state.getStateTitle()) {
				companyInboxNotificationResponse.setStateTitle(state.getStateTitle());
			} else {
				companyInboxNotificationResponse.setStateTitle("");
			}
			if (!"".equalsIgnoreCase(candidate.getPinCode() + "") && null != candidate.getPinCode()) {
				companyInboxNotificationResponse.setPincode(candidate.getPinCode() + "");
			} else {
				companyInboxNotificationResponse.setPincode("");
			}
			if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
				String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
				companyInboxNotificationResponse.setResume(fileResumeUrl);
				companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
			}else {
				companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
				companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
			}
			companyInboxNotificationResponse.setId(data.getId());
			companyInboxNotificationResponse.setStatus(data.getStatus());
			companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
			if (data.getCurrentStatus() != null) {
				InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
						.findById(data.getCurrentStatus()).get();
				companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
			}
			responseContent.add(companyInboxNotificationResponse);
		});
		CompanyInboxNotificationAcceptedByCandidate response = new CompanyInboxNotificationAcceptedByCandidate();
		response.setAcceptedNotifation(responseContent);
		response.setLastPage(notication.isLast());
		response.setPageNumber(notication.getNumber());
		response.setPageSize(notication.getSize());
		response.setTotalElement(notication.getTotalElements());
		response.setTotalPages(notication.getTotalPages());
		return response;
	}

	@Override
	public CompanyNotificationRejectedByCandidate getNotificationByRejectedByCandidate(long companyId, Integer page,
			Integer size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<CompanyInboxNotification> notication = this.companyInboxNotificationRepository
				.findByCompanyIdAndStatus(pageable, companyId, ConstantConfiguration.NOTIFICATION_REJECTED);
		List<CompanyInboxNotificationAll> responseContent = new LinkedList<CompanyInboxNotificationAll>();
		List<CompanyInboxNotification> content = notication.getContent();
		content.forEach(data -> {
			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
				} else {
					companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			companyInboxNotificationResponse.setCandidateName(candidate.getName());
			companyInboxNotificationResponse.setJobName(job.getTitle());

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

			companyInboxNotificationResponse.setDescription(candidate.getDescription());
			if (!"".equalsIgnoreCase(city.getName()) && null != city.getName()) {
				companyInboxNotificationResponse.setCityName(city.getName());
			} else {
				companyInboxNotificationResponse.setCityName("");
			}
			if (!"".equalsIgnoreCase(candidate.getAddress()) && null != candidate.getAddress()) {
				companyInboxNotificationResponse.setAddress(candidate.getAddress());
			} else {
				companyInboxNotificationResponse.setAddress("");
			}
			if (!"".equalsIgnoreCase(district.getDistrictTitle()) && null != district.getDistrictTitle()) {
				companyInboxNotificationResponse.setDistrictTitle(district.getDistrictTitle());
			} else {
				companyInboxNotificationResponse.setDistrictTitle("");
			}
			if (!"".equalsIgnoreCase(state.getStateTitle()) && null != state.getStateTitle()) {
				companyInboxNotificationResponse.setStateTitle(state.getStateTitle());
			} else {
				companyInboxNotificationResponse.setStateTitle("");
			}
			if (!"".equalsIgnoreCase(candidate.getPinCode() + "") && null != candidate.getPinCode()) {
				companyInboxNotificationResponse.setPincode(candidate.getPinCode() + "");
			} else {
				companyInboxNotificationResponse.setPincode("");
			}
			if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
				String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
				companyInboxNotificationResponse.setResume(fileResumeUrl);
				companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
			}else {
				companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
				companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
			}
			companyInboxNotificationResponse.setId(data.getId());
			companyInboxNotificationResponse.setStatus(data.getStatus());
			companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
			if (data.getCurrentStatus() != null) {
				InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
						.findById(data.getCurrentStatus()).get();
				companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
			}
			responseContent.add(companyInboxNotificationResponse);
		});
		CompanyNotificationRejectedByCandidate response = new CompanyNotificationRejectedByCandidate();
		response.setRejectedNotifation(responseContent);
		response.setLastPage(notication.isLast());
		response.setPageNumber(notication.getNumber());
		response.setPageSize(notication.getSize());
		response.setTotalElement(notication.getTotalElements());
		response.setTotalPages(notication.getTotalPages());
		return response;
	}

	@Override
	public Map<String, String> markNotifitationCompletedByCompany(long notificationId) {

		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);

		CompanyInboxNotification notifiation = this.companyInboxNotificationRepository.findById(notificationId)
				.orElseThrow(() -> new ResourceNotFoundException("notication not found with id : " + notificationId));
		notifiation.setStatus(ConstantConfiguration.NOTIFICATION_COMPLETED);
		notifiation.setCurrentStatus(20L);
		CompanyInboxNotification save = this.companyInboxNotificationRepository.save(notifiation);
		if (save.getStatus().equalsIgnoreCase(ConstantConfiguration.NOTIFICATION_COMPLETED)) {
			Optional<CandidateInboxNotification> candidateNotication = this.candidateInboxNotificationRepository
					.findByCompanyNotificationId(save.getCandidateNotificationId());
			candidateNotication.get().setStatus(ConstantConfiguration.NOTIFICATION_COMPLETED);
			candidateNotication.get().setCurrentStatus(10L);
			this.candidateInboxNotificationRepository.save(candidateNotication.get());

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			//inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifiation.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifiation.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifiation.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifiation.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(20L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);

		}
		Map<String, String> response = new HashMap<String, String>();
		response.put("message", "Interview Completed");
		return response;
	}

	@Override
	public NotificationCompletedByCompany getCompletedNotificationByCompany(long companyId, Integer page,
			Integer size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<CompanyInboxNotification> notication = this.companyInboxNotificationRepository
				.findByCompanyIdAndStatus(pageable, companyId, ConstantConfiguration.NOTIFICATION_COMPLETED);
		List<CompanyInboxNotificationAll> responseContent = new LinkedList<CompanyInboxNotificationAll>();
		List<CompanyInboxNotification> content = notication.getContent();
		content.forEach(data -> {
			Job job = this.jobRepository.findById(data.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
				} else {
					companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			companyInboxNotificationResponse.setCandidateName(candidate.getName());
			companyInboxNotificationResponse.setJobName(job.getTitle());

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

			companyInboxNotificationResponse.setDescription(candidate.getDescription());
			if (!"".equalsIgnoreCase(city.getName()) && null != city.getName()) {
				companyInboxNotificationResponse.setCityName(city.getName());
			} else {
				companyInboxNotificationResponse.setCityName("");
			}
			if (!"".equalsIgnoreCase(candidate.getAddress()) && null != candidate.getAddress()) {
				companyInboxNotificationResponse.setAddress(candidate.getAddress());
			} else {
				companyInboxNotificationResponse.setAddress("");
			}
			if (!"".equalsIgnoreCase(district.getDistrictTitle()) && null != district.getDistrictTitle()) {
				companyInboxNotificationResponse.setDistrictTitle(district.getDistrictTitle());
			} else {
				companyInboxNotificationResponse.setDistrictTitle("");
			}
			if (!"".equalsIgnoreCase(state.getStateTitle()) && null != state.getStateTitle()) {
				companyInboxNotificationResponse.setStateTitle(state.getStateTitle());
			} else {
				companyInboxNotificationResponse.setStateTitle("");
			}
			if (!"".equalsIgnoreCase(candidate.getPinCode() + "") && null != candidate.getPinCode()) {
				companyInboxNotificationResponse.setPincode(candidate.getPinCode() + "");
			} else {
				companyInboxNotificationResponse.setPincode("");
			}
			if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
				String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
				companyInboxNotificationResponse.setResume(fileResumeUrl);
				companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
			}else {
				companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
				companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
			}
			companyInboxNotificationResponse.setId(data.getId());
			companyInboxNotificationResponse.setStatus(data.getStatus());
			companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
			if (data.getCurrentStatus() != null) {
				InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
						.findById(data.getCurrentStatus()).get();
				companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
			}
			responseContent.add(companyInboxNotificationResponse);
		});
		NotificationCompletedByCompany response = new NotificationCompletedByCompany();
		response.setCompletedNotifation(responseContent);
		response.setLastPage(notication.isLast());
		response.setPageNumber(notication.getNumber());
		response.setPageSize(notication.getSize());
		response.setTotalElement(notication.getTotalElements());
		response.setTotalPages(notication.getTotalPages());
		return response;
	}

	@Override
	public List<InboxTimelineStatusResponse> getInboxStatusList() {
		List<InboxTimelineStatus> findByRole = this.inboxTimelineStatusRespository
				.findByRole(ConstantConfiguration.COMPANY);
		List<InboxTimelineStatusResponse> response = new ArrayList<InboxTimelineStatusResponse>();
		findByRole.forEach(data -> {
			InboxTimelineStatusResponse inboxTimelineStatusResponse = new InboxTimelineStatusResponse();
			inboxTimelineStatusResponse.setId(data.getId());
			inboxTimelineStatusResponse.setRole(data.getRole());
			inboxTimelineStatusResponse.setStatus(data.getStatus());
			response.add(inboxTimelineStatusResponse);
		});
		return response;
	}

	@Override
	public CompanyInboxNotificationAllWithPagination getNotificationListWithCurrentStatus(long companyId, Integer page,
			Integer size) {

		CompanyInboxNotificationAllWithPagination allWithPagination = new CompanyInboxNotificationAllWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

			Page<CompanyInboxNotification> allNotiticationList = this.companyInboxNotificationRepository
					.findByCompanyId(companyId, pageable);
			List<CompanyInboxNotification> content = allNotiticationList.getContent();
			List<CompanyInboxNotificationAll> companyInboxNotificationResponses = new LinkedList<CompanyInboxNotificationAll>();

			content.forEach(data -> {

				Job job = this.jobRepository.findById(data.getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
						.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

				CompanyInboxNotificationAll companyInboxNotificationResponse = new CompanyInboxNotificationAll();

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreatedOn() + "");
					Date date = new Date();
					String format = timeStamp.format(date);
					Date parse = timeStamp.parse(format);
					long createdTime = createdOn.getTime();
					long nowTime = parse.getTime();
					long activeHours = nowTime - createdTime;

					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
					if (diffInHours < 1) {
						companyInboxNotificationResponse.setActiveHour(diffInMinutes + " mins");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						companyInboxNotificationResponse.setActiveHour(diffInHours + " hour");
					} else {
						companyInboxNotificationResponse.setActiveHour(diffInDays + " day");
					}
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				companyInboxNotificationResponse.setCandidateName(candidate.getName());
				companyInboxNotificationResponse.setJobName(job.getTitle());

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
				companyInboxNotificationResponse.setDescription(candidate.getDescription());

				companyInboxNotificationResponse.setLocation("");

				if (!"".equalsIgnoreCase(city.getName()) && null != city.getName()) {
					companyInboxNotificationResponse.setCityName(city.getName());
				} else {
					companyInboxNotificationResponse.setCityName("");
				}
				if (!"".equalsIgnoreCase(candidate.getAddress()) && null != candidate.getAddress()) {
					companyInboxNotificationResponse.setAddress(candidate.getAddress());
				} else {
					companyInboxNotificationResponse.setAddress("");
				}
				if (!"".equalsIgnoreCase(district.getDistrictTitle()) && null != district.getDistrictTitle()) {
					companyInboxNotificationResponse.setDistrictTitle(district.getDistrictTitle());
				} else {
					companyInboxNotificationResponse.setDistrictTitle("");
				}
				if (!"".equalsIgnoreCase(state.getStateTitle()) && null != state.getStateTitle()) {
					companyInboxNotificationResponse.setStateTitle(state.getStateTitle());
				} else {
					companyInboxNotificationResponse.setStateTitle("");
				}
				if (!"".equalsIgnoreCase(candidate.getPinCode() + "") && null != candidate.getPinCode()) {
					companyInboxNotificationResponse.setPincode(candidate.getPinCode() + "");
				} else {
					companyInboxNotificationResponse.setPincode("");
				}
				if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
					String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
					companyInboxNotificationResponse.setResume(fileResumeUrl);
					companyInboxNotificationResponse.setCandidateImage(fileImageUrl);
				}else {
					companyInboxNotificationResponse.setResume(this.downloadResume + candidate.getResume());
					companyInboxNotificationResponse.setCandidateImage(this.downloadResume + candidate.getImage());
				}
				companyInboxNotificationResponse.setId(data.getId());
				companyInboxNotificationResponse.setStatus(data.getStatus());
				companyInboxNotificationResponse.setStatusSeen(data.getStatusSeen());
				companyInboxNotificationResponse.setSelfCheck(data.isSelfCheck());

				if (data.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(data.getCurrentStatus()).get();
					companyInboxNotificationResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}
				companyInboxNotificationResponse.setApproved(data.getApproved());
				companyInboxNotificationResponses.add(companyInboxNotificationResponse);
			});


			allWithPagination.setAllNotifications(companyInboxNotificationResponses);
			allWithPagination.setLastPage(allNotiticationList.isLast());
			allWithPagination.setPageNumber(allNotiticationList.getNumber());
			allWithPagination.setPageSize(allNotiticationList.getSize());
			allWithPagination.setTotalElement(allNotiticationList.getTotalElements());
			allWithPagination.setTotalPages(allNotiticationList.getTotalPages());

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public Map<String, String> approveNotitication(Long notificationId) {
		Map<String, String>  response = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CandidateInboxNotification notifications = this.candidateInboxNotificationRepository.findById(notificationId).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			notifications.setCurrentStatus(12L);
			notifications.setModifiedOn(sqlDate);
			notifications.setApproved("Approved");
			notifications.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository.findById(notifications.getCompanyNotificationId()).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			companyInboxNotification.setCurrentStatus(12L);
			companyInboxNotification.setModifiedOn(sqlDate);
			companyInboxNotification.setApproved("Approved");
			companyInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifications.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifications.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifications.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifications.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(12L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
			CandidateInboxNotification save = this.candidateInboxNotificationRepository.save(notifications);
			 if(save.getCurrentStatus() == 12L) {
				response.put("message", "Notification Approved");
			 }else {
				response.put("message", "Notification Not Approved");
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public Map<String, String> rejectNotitication(Long notificationId) {
		Map<String, String>  response = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CandidateInboxNotification notifications = this.candidateInboxNotificationRepository.findById(notificationId).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			notifications.setCurrentStatus(14L);
			notifications.setModifiedOn(sqlDate);
			notifications.setApproved("Rejected");
			notifications.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			
			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository.findById(notifications.getCompanyNotificationId()).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			companyInboxNotification.setCurrentStatus(14L);
			companyInboxNotification.setModifiedOn(sqlDate);
			companyInboxNotification.setApproved("Rejected");
			companyInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifications.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifications.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifications.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifications.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(14L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(sqlDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(sqlDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
			CandidateInboxNotification save = this.candidateInboxNotificationRepository.save(notifications);
			 Candidate candidate = this.candidateRepository.findById(notifications.getCandidateId()).orElseThrow(()-> new ResourceNotFoundException("Candidate not found with id : "+notifications.getCandidateId()));
			 Job job = this.jobRepository.findById(notifications.getJobId()).orElseThrow(()-> new ResourceNotFoundException("Job not found with id : "+notifications.getJobId()));
			 JobApplied appliedJob = this.jobAppliedRepository.findByJobAndCandidatesAndCompanyIdAndCurrentStatus(job, candidate, notifications.getCompanyId(), "Applied").orElseThrow(()-> new ResourceNotFoundException("Applied Job not found with id"));
			appliedJob.setCurrentStatus("Rejected");
			appliedJob.setModifiedOn(utilDate);
			 if(save.getCurrentStatus() == 14L) {
				response.put("message", "Notification Rejected");
			 }else {
				response.put("message", "Notification Not Rejected");
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public CompanyInboxNotificationDetails getNotificationDetailsWithTimeLineLogs(long notificationId) {
		CompanyInboxNotificationDetails companyInboxNotificationDetails = new CompanyInboxNotificationDetails();
		try {
			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository
					.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("CompanyInboxNotification Not Found"));

			Candidate candidate = this.candidateRepository.findById(companyInboxNotification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(companyInboxNotification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(companyInboxNotification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			companyInboxNotificationDetails.setNotificationId(companyInboxNotification.getId());
			companyInboxNotificationDetails.setSubject(companyInboxNotification.getSubject());
			companyInboxNotificationDetails.setMessage(companyInboxNotification.getMessage());
			companyInboxNotificationDetails.setNotifcationDate(companyInboxNotification.getCreatedOn() + "");
			companyInboxNotificationDetails.setApproved(companyInboxNotification.getApproved());
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(companyInboxNotification.getCreatedOn() + "");
				Date date = new Date();
				String format = timeStamp.format(date);
				Date parse = timeStamp.parse(format);
				long createdTime = createdOn.getTime();
				long nowTime = parse.getTime();
				long activeHours = nowTime - createdTime;

				long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
				long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
				long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
				long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
				if (diffInHours < 1) {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInHours + " hour");
				} else {
					companyInboxNotificationDetails.setNotificationActiveHours(diffInDays + " day");
				}

				companyInboxNotificationDetails.setId(candidate.getId());
				companyInboxNotificationDetails.setEmail(candidate.getEmail());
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

				companyInboxNotificationDetails.setCompanyId(company.getId());
				companyInboxNotificationDetails.setCandidateId(candidate.getId());
				String address = "";
				if (candidate.getAddress() != null) {
					address = candidate.getAddress();
				}
				String cityName = "";
				if (city.getName() != null) {
					cityName = city.getName();
				}
				String distName = "";
				if (district.getDistrictTitle() != null) {
					distName = district.getDistrictTitle();
				}
				String stateName = "";
				if (state.getStateTitle() != null) {
					stateName = state.getStateTitle();
				}
				if (!cityName.equalsIgnoreCase("") && !distName.equalsIgnoreCase("")
						&& !stateName.equalsIgnoreCase("")) {
					companyInboxNotificationDetails
							.setLocation(address + " " + cityName + " dist. " + distName + " state : " + stateName);
				} else {
					companyInboxNotificationDetails.setLocation("--");
				}

				companyInboxNotificationDetails.setMobileNumber(candidate.getMobileNumber());
				companyInboxNotificationDetails.setName(candidate.getName());
				companyInboxNotificationDetails.setPinCode(candidate.getPinCode());
				if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileResumeUrl = fileUploadS3.downloadFileFromS3(candidate.getResume());
					String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
					companyInboxNotificationDetails.setResume(fileResumeUrl);
					companyInboxNotificationDetails.setImage(fileImageUrl);
				}else {
					companyInboxNotificationDetails.setResume(downloadResume + candidate.getResume());
					companyInboxNotificationDetails.setImage(downloadResume + candidate.getImage());
				}
				companyInboxNotificationDetails.setCity(city.getName());
				companyInboxNotificationDetails.setCityId(city.getId());
				companyInboxNotificationDetails.setDateOfBirth(candidate.getDateOfBirth());
				companyInboxNotificationDetails.setDistrict(district.getDistrictTitle());
				companyInboxNotificationDetails.setDistrictId(district.getDistrictId());
				companyInboxNotificationDetails.setId(candidate.getId());
				companyInboxNotificationDetails.setPanCard(candidate.getPanCard());
				companyInboxNotificationDetails.setState(state.getStateTitle());
				companyInboxNotificationDetails.setStateId(state.getStateId());
				companyInboxNotificationDetails.setAboutYourSelf(candidate.getDescription());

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
					companyInboxNotificationDetails.setCandidateEducation(educationList);
				});

				List<CandidateExperience> candidateExperiences = candidate.getCandidateExperiences();
				List<com.tuespotsolutions.models.CandidateExperience> candidateExerienceList = new ArrayList<com.tuespotsolutions.models.CandidateExperience>();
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
					candidateExerienceList.add(candidateExperience);
					companyInboxNotificationDetails.setCandidateExperience(candidateExerienceList);
				});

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
					companyInboxNotificationDetails.setCandidateLanguage(languageList);
				});

				List<CandidateProjects> candidateProjects = candidate.getCandidateProjects();
				List<CandidateProjectDetail> projectsList = new ArrayList<CandidateProjectDetail>();
				candidateProjects.forEach(projects -> {
					CandidateProjectDetail candidateProjectDetail = new CandidateProjectDetail();
					candidateProjectDetail.setId(projects.getId());
					candidateProjectDetail.setTitle(projects.getTitle());
					candidateProjectDetail.setClient(projects.getClient());
					candidateProjectDetail.setDescription(projects.getDescription());
					candidateProjectDetail.setLocation(projects.getLocation());

					candidateProjectDetail.setNatureOfEmployement(projects.getNatureOfEmployement());
					candidateProjectDetail.setProjectEndDate(projects.getEndDate());
					candidateProjectDetail.setProjectStartDate(projects.getStartDate());
					candidateProjectDetail.setProjectStatus(true);
					candidateProjectDetail.setRole(projects.getRole());
					candidateProjectDetail.setRoleDescription(projects.getRoleDescription());
					candidateProjectDetail.setSkillSet(projects.getSkillSet());
					candidateProjectDetail.setTeamSize(projects.getTeamSize());
					projectsList.add(candidateProjectDetail);
					companyInboxNotificationDetails.setCandidateProjectDetail(projectsList);
				});

				List<CandidateSalary> candidateSalaries = candidate.getCandidateSalaries();
				List<CandidateSalaryDetail> salaryList = new ArrayList<CandidateSalaryDetail>();
				candidateSalaries.forEach(salary -> {
					CandidateSalaryDetail candidateSalaryDetail = new CandidateSalaryDetail();
					candidateSalaryDetail.setId(salary.getId());
					candidateSalaryDetail.setCurrentCtc(salary.getCurrentCtc());
					candidateSalaryDetail.setExpectedCtc(salary.getExpectedCtc());
					candidateSalaryDetail.setNoticePeriod(salary.getNoticePeriod());
					salaryList.add(candidateSalaryDetail);
					companyInboxNotificationDetails.setCandidateSalary(salaryList);
				});

				JobResponse jobResponse = new JobResponse();
				jobResponse.setDepartment(job.getDepartment());
				jobResponse.setDescription(job.getDescription());
				jobResponse.setExperience(job.getExperience());
				jobResponse.setId(job.getId());
				jobResponse.setJobType(job.getJobType());
				jobResponse.setLocation(job.getLocation());
				jobResponse.setSkills(job.getSkills());
				jobResponse.setStatus(job.isStatus());
				jobResponse.setTitle(job.getTitle());

				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setEmail(company.getEmail());
				companyResponse.setName(company.getName());
				companyResponse.setId(company.getId());
				jobResponse.setCompany(companyResponse);
				if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
					jobResponse.setLogo(fileLogoUrl);
				}else {
					jobResponse.setLogo(this.downloadResume + company.getLogo());
				}
				companyInboxNotificationDetails.setJobResponse(jobResponse);

				if(companyInboxNotification.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository.findById(companyInboxNotification.getCurrentStatus()).get();
					companyInboxNotificationDetails.setCurrentStatus(inboxTimelineStatus.getRole());
				}

				List<InboxTimeLineStatusLogs> inboxStatusLogs = this.inboxTimeLineStatusLogsRepository
						.findByCompanyIdAndCandidateIdAndJobId(company.getId(), candidate.getId(), job.getId(), Sort.by(Sort.Direction.DESC, "id"));
				List<InboxTimelineStatusResponse> timeLine = new LinkedList<InboxTimelineStatusResponse>();
				System.out.println(inboxStatusLogs.toString());
				for(InboxTimeLineStatusLogs logs : inboxStatusLogs) {
//				inboxStatusLogs.forEach(logs->{
					InboxTimelineStatusResponse logsData = new InboxTimelineStatusResponse();
					logsData.setCreatedOn(logs.getCreatedOn());
					logsData.setId(logs.getId());
					logsData.setModifiedOn(logs.getModifiedOn());

					if(logs.getStatusId() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository.findById(logs.getStatusId()).get();
						logsData.setStatus(inboxTimelineStatus.getRole());
						logsData.setRole(inboxTimelineStatus.getStatus());
					if(ConstantConfiguration.CANDIDATE.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Candidate candidateData = this.candidateRepository.findById(logs.getCandidateId())
									.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
							logsData.setName(candidateData.getName());
						}

					if(ConstantConfiguration.COMPANY.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Company companyData = this.companyRepository.findById(logs.getCompanyId())
									.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));
							logsData.setName(companyData.getName());
						}
					}

					timeLine.add(logsData);

				}

				companyInboxNotificationDetails.setTimeLine(timeLine);

			} catch (ParseException e) {
				e.printStackTrace();
			}

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return companyInboxNotificationDetails;
	}

	@Override
	public Map<String, String> completedNotitication(Long notificationId) {
		Map<String, String>  response = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CandidateInboxNotification notifications = this.candidateInboxNotificationRepository.findById(notificationId).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			notifications.setCurrentStatus(20L);
			notifications.setModifiedOn(sqlDate);
			notifications.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			CompanyInboxNotification companyNotification = this.companyInboxNotificationRepository.findById(notifications.getCompanyNotificationId()).orElseThrow(()-> new ResourceNotFoundException("Notification not found with id : "+notificationId));
			companyNotification.setCurrentStatus(20L);
			companyNotification.setModifiedOn(sqlDate);
			companyNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			this.companyInboxNotificationRepository.save(companyNotification);

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifications.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifications.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifications.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifications.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(20L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
			CandidateInboxNotification save = this.candidateInboxNotificationRepository.save(notifications);
			 Candidate candidate = this.candidateRepository.findById(notifications.getCandidateId()).orElseThrow(()-> new ResourceNotFoundException("Candidate not found with id : "+notifications.getCandidateId()));
			 Job job = this.jobRepository.findById(notifications.getJobId()).orElseThrow(()-> new ResourceNotFoundException("Job not found with id : "+notifications.getJobId()));
			 JobApplied appliedJob = this.jobAppliedRepository.findByJobAndCandidatesAndCompanyIdAndCurrentStatus(job, candidate, notifications.getCompanyId(), "Applied").orElseThrow(()-> new ResourceNotFoundException("Applied Job not found with id"));
			appliedJob.setCurrentStatus("Completed");
			appliedJob.setModifiedOn(utilDate);
			this.jobAppliedRepository.save(appliedJob);
			 if(save.getCurrentStatus() == 20L) {
				response.put("message", "Notification Completed");
			 }else {
				response.put("message", "Notification Not Completed");
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

}

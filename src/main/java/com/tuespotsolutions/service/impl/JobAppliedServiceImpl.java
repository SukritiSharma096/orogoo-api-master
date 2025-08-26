package com.tuespotsolutions.service.impl;

import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.models.*;
import com.tuespotsolutions.service.KafkaProducerService;
import com.tuespotsolutions.service.ScheduledEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.customexception.JobAlreadyExistException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.District;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.State;
import com.tuespotsolutions.enums.StorageType;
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
import com.tuespotsolutions.repository.InboxTimelineStatusRespository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.RolesRepository;
import com.tuespotsolutions.repository.StateRepository;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.JobAppliedService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.DateUtils;
import com.tuespotsolutions.util.FileUploadS3;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class JobAppliedServiceImpl implements JobAppliedService {

	@Autowired
	private JobAppliedRepository jobAppliedRepository;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	private CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	private InboxTimelineStatusRespository inboxTimelineStatusRespository;

	@Autowired
	private InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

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
	private String downloadResume;

	@SuppressWarnings("finally")
	@Override
	public Map<String, Long> jobApply(JobAppliedRequest jobAppliedRequest) {
		Map<String, Long> map = new HashMap<String, Long>();
		try {
//			java.util.Date utilDate = new java.util.Date();
//			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
//			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//			timeStamp.setTimeZone(istTimeZone);
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());
			JobApplied jobApplied = new JobApplied();
			Job job = this.jobRepository.findById(jobAppliedRequest.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job not found"));
			Company company = this.companyRepository.findById(job.getCompany().getId())
					.orElseThrow(() -> new ResourceNotFoundException("Company not found"));
			jobApplied.setJob(job);
			Candidate candidate = this.candidateRepository.findById(jobAppliedRequest.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Job not found"));
			Optional<JobApplied> existJob = this.jobAppliedRepository
					.findByJobAndCandidatesAndCompanyIdAndCurrentStatus(job, candidate, company.getId(), "Applied");
			jobApplied.setCandidates(candidate);
			jobApplied.setCreatedOn(utilDate);
			jobApplied.setModifiedOn(utilDate);
			jobApplied.setCurrentStatus("Applied");
			jobApplied.setStatus(true);
			jobApplied.setCompanyId(company.getId());
			jobApplied.setMeetingBetween(jobAppliedRequest.getMeetingBetween());
			jobApplied.setMeetingLink(jobAppliedRequest.getMeetingLink());
			jobApplied.setStartTime(jobAppliedRequest.getStartTime());
			jobApplied.setEndTime(jobAppliedRequest.getEndTime());

			if (existJob.isPresent()) {
				throw new JobAlreadyExistException("Job Already Applied");
			} else {
				JobApplied save = this.jobAppliedRepository.save(jobApplied);
				CompanyInboxNotification companyInboxNotification = new CompanyInboxNotification();
				companyInboxNotification.setCandidateId(save.getCandidates().getId());
				companyInboxNotification.setCreatedOn(sqlDate);
				companyInboxNotification.setJobId(save.getJob().getId());
				companyInboxNotification.setModifiedOn(sqlDate);
				companyInboxNotification.setCurrentStatus(11L);
				companyInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
				companyInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
				companyInboxNotification.setCompanyId(save.getJob().getCompany().getId());
				CompanyInboxNotification save2 = this.companyInboxNotificationRepository.save(companyInboxNotification);

//		InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCompany = new InboxTimeLineStatusLogs();
////		inboxTimeLineStatusLogsForCompany.setRole(ConstantConfiguration.COMPANY);
//		inboxTimeLineStatusLogsForCompany.setCandidateId(candidate.getId());
//		inboxTimeLineStatusLogsForCompany.setCompanyId(company.getId());
//		inboxTimeLineStatusLogsForCompany.setJobId(job.getId());
//		inboxTimeLineStatusLogsForCompany.setNotificationId(save2.getId());
//		inboxTimeLineStatusLogsForCompany.setStatusId(11L);
//		inboxTimeLineStatusLogsForCompany.setCreatedOn(utilDate+"");
//		inboxTimeLineStatusLogsForCompany.setModifiedOn(utilDate+"");	
//		inboxTimeLineStatusLogsForCompany.setRemarks("Job Applied");
//		inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCompany);

				CandidateInboxNotification candidateInboxNotification = new CandidateInboxNotification();
				candidateInboxNotification.setCandidateId(save.getCandidates().getId());
				candidateInboxNotification.setCreatedOn(sqlDate);
				candidateInboxNotification.setJobId(save.getJob().getId());
				candidateInboxNotification.setModifiedOn(sqlDate);
				candidateInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
				candidateInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
				candidateInboxNotification.setCompanyId(save.getJob().getCompany().getId());
				candidateInboxNotification.setCurrentStatus(1L);
				candidateInboxNotification.setSelfCheck(true);
				candidateInboxNotification.setCompanyNotificationId(save2.getId());
				CandidateInboxNotification save3 = this.candidateInboxNotificationRepository
						.save(candidateInboxNotification);

				save2.setCandidateNotificationId(save3.getId());
				this.companyInboxNotificationRepository.save(save2);
				InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
				inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
				inboxTimeLineStatusLogsForCandidate.setCandidateId(candidate.getId());
				inboxTimeLineStatusLogsForCandidate.setCompanyId(company.getId());
				inboxTimeLineStatusLogsForCandidate.setJobId(job.getId());
				inboxTimeLineStatusLogsForCandidate.setNotificationId(save2.getId());
				inboxTimeLineStatusLogsForCandidate.setStatusId(1L);
				inboxTimeLineStatusLogsForCandidate.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate()+"");
				inboxTimeLineStatusLogsForCandidate.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate()+"");
				inboxTimeLineStatusLogsForCandidate.setRemarks("Job Applied");
				inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);

				Company companyDetail = this.companyRepository.findById(save2.getCompanyId()).get();
				Candidate candidateDetail = this.candidateRepository.findById(save.getCandidates().getId()).get();

				// emailServiceImpl.sendEmailMessageJobApply(companyDetail.getEmail(), candidateDetail.getName(),
				// 		save.getJob().getTitle());

				publishJobApplyMailContentToKafka(companyDetail, candidateDetail, save);


				map.put("jobId", save.getJob().getId());

				String applicationInfo = "<p>Hello Team,</p>"
						+ "<p>A new candidate has applied for below Job. Kindly review their application and take appropriate action.</p>"
						+ "<table>"
						+ "<tr><th>Candidate Name</th><th>Candidate Email</th><th>Candidate Mobile</th><th>Applied On Job</th><th>Company Name</th><th>Company Email</th><th>Company Mobile</th><th>Candidate Resume Link</th></tr>"
						+ "<tr><td>" + candidate.getName() + "</td><td>" + candidate.getEmail() + "</td><td>"
						+ candidate.getMobileNumber() + "</td><td>" + job.getTitle() + "</td><td>" + company.getName()
						+ "</td><td>" + company.getEmail() + "</td><td>" + company.getMobileNumber()
						+ "</td><td><a style='background-color: #007bff; color: #ffffff; padding: 10px 20px; text-decoration: none; border-radius: 5px;' href='"
						+ downloadResume + candidate.getResume() + "'>Download</a></td></tr>" + "</table>"
						+ "<p>Thank you for your attention to this matter.</p>";

				MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageOfCandidateAppledOnJob(applicationInfo);

			}
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	private void publishJobApplyMailContentToKafka(Company companyDetail, Candidate candidateDetail, JobApplied save) {
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("email", companyDetail.getEmail());
			emailContent.put("name", candidateDetail.getName());
			emailContent.put("jobName",save.getJob().getTitle());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.CANDIDATE_JOB_APPLY_MAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public Long jobApplied(Long companyId, Long candidateId, Long jobId) {
		try {

			// TODO Auto-generated method stub
			long count = this.jobAppliedRepository.findbyjobCandidateAndCompanyId(companyId, candidateId, jobId,
					"Applied");
			return count;

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;
	}

	@Override
	public CandiateListWithPagination appliedCandidateByJob(Integer pageNumber, Integer pageSize, Long companyId,
			Long jobId) {
		CandiateListWithPagination candiateListWithPagination = new CandiateListWithPagination();
		List<CandidateRegistrationResponse> contentList = new LinkedList<CandidateRegistrationResponse>();
		Job job = this.jobRepository.findById(jobId).get();
		List<JobApplied> jobDetail = this.jobAppliedRepository.findByJob(job);
		List<Long> candidateIdList = new ArrayList<Long>();
		jobDetail.forEach(data -> {
	    	if(data.getCandidates() != null) {
				candidateIdList.add(data.getCandidates().getId());
			}
		});
		try {
			Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "id"));

			Page<Candidate> findAll = this.candidateRepository.findByIdIn(candidateIdList, pageable);

			List<Candidate> content = findAll.getContent();

			content.forEach(candidate -> {
				CandidateRegistrationResponse candidateRegistrationResponse = new CandidateRegistrationResponse();
				candidateRegistrationResponse.setId(candidate.getId());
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
					String fileResumeUrl = fileUploadS3.downloadFileFromS3( candidate.getResume());
					String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
					candidateRegistrationResponse.setResume(fileResumeUrl);
					candidateRegistrationResponse.setImage(fileImageUrl);
				}else {
					candidateRegistrationResponse.setResume(downloadResume + candidate.getResume());
					candidateRegistrationResponse.setImage(downloadResume + candidate.getImage());
				}
				String inputString = candidate.getName() + "_" + candidate.getProfileHeadline();
				String replacedString = inputString.replaceAll(" ", "_");
				candidateRegistrationResponse.setFileName(replacedString);
				candidateRegistrationResponse.setPinCode(candidate.getPinCode());
				candidateRegistrationResponse.setCity(city.getName());
				candidateRegistrationResponse.setDistrict(district.getDistrictTitle());
				candidateRegistrationResponse.setState(state.getStateTitle());
				candidateRegistrationResponse.setPanCard(candidate.getPanCard());
				candidateRegistrationResponse.setDateOfBirth(candidate.getDateOfBirth());
				candidateRegistrationResponse.setStatus(candidate.isStatus());
				if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileImageUrl = fileUploadS3.downloadFileFromS3(candidate.getImage());
					candidateRegistrationResponse.setImage(fileImageUrl);
				}else {
					candidateRegistrationResponse.setImage(downloadResume + candidate.getImage());
				}
				candidateRegistrationResponse.setAboutYourSelf(candidate.getDescription());
				candidateRegistrationResponse.setExperience(candidate.getExperience());
				candidateRegistrationResponse.setAddress(candidate.getAddress());
					Optional<JobApplied> appliedDetail = this.jobAppliedRepository.findByJobAndCandidatesAndCompanyId(job, candidate, companyId);
				appliedDetail.ifPresent(detail -> {
					candidateRegistrationResponse.setCreatedOn(candidate.getCreatedOn());
					candidateRegistrationResponse.setModifiedOn(detail.getCreatedOn());
				});
				contentList.add(candidateRegistrationResponse);
			});

			candiateListWithPagination.setLastPage(findAll.isLast());
			candiateListWithPagination.setPageNumber(findAll.getNumber());
			candiateListWithPagination.setPageSize(findAll.getSize());
			candiateListWithPagination.setTotalElement(findAll.getTotalElements());
			candiateListWithPagination.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}


		candiateListWithPagination.setCandidates(contentList);
		return candiateListWithPagination;
	}



	public static LocalDate convertTimestampToLocalDate(String timestampStr) {
		// Parse the timestamp string into a long value
		long timestamp = Long.parseLong(timestampStr);

		// Convert the timestamp to an Instant
		Instant instant = Instant.ofEpochMilli(timestamp);

		// Convert the Instant to a LocalDate using the system default time zone
		LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();

		// Print the LocalDate
		System.out.println("LocalDate: " + localDate);

		return localDate;
	}



	public static LocalDateTime convertTimestampToLocalDateTime(String timestampStr) {
		// Parse the timestamp string into a long value
		long timestamp = Long.parseLong(timestampStr);

		// Convert the timestamp to an Instant
		Instant instant = Instant.ofEpochMilli(timestamp);

		// Convert the Instant to a LocalDateTime using the system default time zone
		LocalDateTime localDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();

		// Print the LocalDateTime
		System.out.println("LocalDateTime: " + localDateTime);

		return localDateTime;
	}

	//change
	@Override
	public AppliedJobWithPagination appliedJobList( String keyword ,Long company_id, Integer pageNumber, Integer pageSize,String startDate,String endDate) {
		AppliedJobWithPagination response = new AppliedJobWithPagination();
		List<AppliedJob> jobList = new LinkedList<AppliedJob>();
		try {
			Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdOn"));
		//	Page<Object[]> appliedJobList;

			Page<JobApplied> appliedJobList;

           if(!startDate.isEmpty() && !endDate.isEmpty())
		   {
			   appliedJobList = jobAppliedRepository.searchJobsWithDateRange(convertTimestampToLocalDate(startDate), convertTimestampToLocalDate(endDate), pageable);
		   }
			else if (company_id != null && company_id > 0 ) {
				appliedJobList = jobAppliedRepository.searchJobs(keyword, company_id, pageable);
			} else {
				appliedJobList = jobAppliedRepository.searchJobs(keyword, null, pageable);
			}


//			if(company_id != 0) {
//				appliedJobList = this.jobAppliedRepository.findLatestJobApplicationsByCompany(company_id, pageable);
//			}else {
//				appliedJobList = this.jobAppliedRepository.findLatestJobApplications(pageable);
			//
//			}
			// List<Object[]> content = appliedJobList.getContent();

			//Page<JobApplied> appliedJobList = null;
//			if (company_id != 0) {
//				appliedJobList = this.jobAppliedRepository.findByCompanyId(company_id, pageable);
//			} else {
//				appliedJobList = this.jobAppliedRepository.findAll(pageable);
//			}

			List<JobApplied> jobs = appliedJobList.getContent().stream().collect(
					Collectors.toMap(JobApplied::getJob, Function.identity(), (job1, job2) -> job1, LinkedHashMap::new))
					.values().stream().collect(Collectors.toList());

			jobs.forEach(result -> {
//				BigInteger jobId = BigInteger.valueOf((Long) result[0]);
//				Date createdDate = (Date) result[1];

//				Job job = this.jobRepository.findById(jobId.longValue())
//						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found With Id : " + jobId));
				Job job = this.jobRepository.findById(result.getJob().getId()).orElseThrow(

						() -> new ResourceNotFoundException("Job Not Found With Id : " + result.getJob().getId()));

				AppliedJob jobResponse = new AppliedJob();
				jobResponse.setTitle(job.getTitle());
				jobResponse.setId(job.getId());

				Company company2 = job.getCompany();
				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setName(company2.getName());
				companyResponse.setId(company2.getId());
				companyResponse.setMobileNumber(company2.getMobileNumber());
				companyResponse.setEmail(company2.getMobileNumber());
				if (company2.getLogo() != null) {
					if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String filelogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
						companyResponse.setLogo(filelogoUrl);
					}else {
						companyResponse.setLogo(downloadResume + company2.getLogo());
					}
					companyResponse.setImageName(company2.getLogo());
				}

				jobResponse.setCompany(companyResponse);

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {

					Date date = new Date();
					String format = timeStamp.format(date);
					Date parse = timeStamp.parse(format);
//					long createdTime = createdDate.getTime();
					long createdTime = result.getCreatedOn().getTime();
					long nowTime = parse.getTime();
					long activeHours = nowTime - createdTime;

					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
					if (diffInHours < 1) {
						jobResponse.setActiveHours(diffInMinutes + " minuts");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						jobResponse.setActiveHours(diffInHours + " hour");
					} else {
						jobResponse.setActiveHours(diffInDays + " day");
					}
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				jobResponse.setDescription(job.getDescription());
				jobResponse.setExperience(job.getExperience());
				jobResponse.setJobType(job.getJobType());
				jobResponse.setLocation(job.getLocation());
				jobResponse.setSkills(job.getSkills());
				jobResponse.setAppliedCount(job.getApplied().size());
				jobResponse.setStatus(job.isStatus());
				jobResponse.setDepartment(job.getDepartment());
				jobResponse.setCreatedOn(job.getCreateOn());
				jobResponse.setModifiedOn(job.getModifiedOn());
				jobList.add(jobResponse);
			});
			response.setContent(jobList);
			response.setLastPage(appliedJobList.isLast());
			response.setPageNumber(appliedJobList.getNumber());
			response.setPageSize(appliedJobList.getSize());
			response.setTotalElement(appliedJobList.getTotalElements());
			response.setTotalPages(appliedJobList.getTotalPages());
		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return response;
	}

	@Override
	public AppliedJobWithPagination appliedJobListWithCodeBase(Long company_id, Integer pageNumber, Integer pageSize) {

		AppliedJobWithPagination response = new AppliedJobWithPagination();
		List<AppliedJob> jobList = new ArrayList<AppliedJob>();
		List<JobApplied> allJobs = new ArrayList<JobApplied>();
		try {
			Pageable pageable = PageRequest.of(pageNumber, pageSize);

			if (company_id != 0) {
//				appliedJobList = this.jobAppliedRepository.findLatestJobApplicationsByCompany(company_id, pageable);
			} else {
				allJobs = this.jobAppliedRepository.findAllByOrderByCreatedOnDesc(pageable);

			}

			System.out.println("count 0f jobs : " + allJobs.size());

//			 Map<Long, Long> jobCounts = new HashMap<>();
//		        for (JobApplied jobApplied : allJobs) {
//		            Long jobId = jobApplied.getJob().getId();
//		            Long count = jobCounts.getOrDefault(jobId, 0L) + 1;
//		            jobCounts.put(jobId, count);
//		        }
			//
//		        System.out.println("line no 484 :===== : "+jobCounts);

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return null;
	}

}

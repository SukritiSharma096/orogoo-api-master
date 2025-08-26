package com.tuespotsolutions.service.impl;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.models.*;
import com.tuespotsolutions.service.KafkaProducerService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.FileUploadS3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.customexception.NullFieldException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.CandidateSkills;
import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.FilterValues;
import com.tuespotsolutions.entity.Filters;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.JobFilter;
import com.tuespotsolutions.entity.PostComments;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CandidateSkillsRepository;
import com.tuespotsolutions.repository.CityRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.FilterRepository;
import com.tuespotsolutions.repository.FilterValueRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobFilterRepository;
import com.tuespotsolutions.repository.JobFilterValuesRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.JobWorkModeRepository;
import com.tuespotsolutions.repository.LikeOnPostRepository;
import com.tuespotsolutions.repository.PostCommentsRepository;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.JobService;
import com.tuespotsolutions.specifications.JobListAccordingToSkillSetSpecification;
import com.tuespotsolutions.specifications.JobSpecification;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class JobServiceImpl implements JobService {

	Logger logger = LoggerFactory.getLogger(JobServiceImpl.class);

	@Autowired
	JobRepository jobRepository;

	@Autowired
	FilterValueRepository filterValueRepository;

	@Autowired
	FilterRepository filterRepository;

	@Autowired
	CompanyRepository companyRepository;

	@Autowired
	CandidateRepository candidateRepository;

	@Autowired
	UserRepository userRepository;

	@Autowired
	CandidateSkillsRepository candidateSkillsRepository;

	@Autowired
	CityRepository cityRepository;

	@Autowired
	JobWorkModeRepository jobWorkModeRepository;

	@Autowired
	JobFilterRepository jobFilterRepository;

	@Autowired
	JobFilterValuesRepository jobFilterValuesRepository;

	@Autowired
	InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

	@Autowired
	JobAppliedRepository jobAppliedRepository;

	@Autowired
	EmailServiceImpl emailServiceImpl;

	@Autowired
	CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	PostCommentsRepository postCommentsRepository;

	@Autowired
	LikeOnPostRepository likeOnPostRepository;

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

	@Value("${file.get.url}")
	private String jobLogoUrl;

	@Value("${file.resume.for.mail.to.company}")
	private String resumePath;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public JobResponse saveJob(Job job) {
		JobResponse jobResponse = new JobResponse();
		try {
			Company company = new Company();
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());
			com.tuespotsolutions.entity.Job jobs = new com.tuespotsolutions.entity.Job();
			jobs.setTitle(job.getTitle());
			if (job.getCompanyId() != null && job.getCompanyId() + "" != "") {
				company = this.companyRepository.findById(job.getCompanyId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"Company is not exist with companyId : " + job.getCompanyId()));
				jobs.setCompany(company);
			} else {
				throw new NullFieldException("Company field must be required");
			}

			jobs.setCreateOn(sqlDate);
			jobs.setDescription(job.getDescription());
			jobs.setExperience(job.getExperience());
			jobs.setJobType(job.getJobType());
			jobs.setLocation(job.getLocation());
			jobs.setModifiedOn(sqlDate);
			jobs.setSkills(job.getSkills());
			jobs.setStatus(true);
			jobs.setBotJobId(job.getBotJobId());
			jobs.setBotName(job.getBotName());
			jobs.setDepartment(job.getDepartment());
			com.tuespotsolutions.entity.Job save = this.jobRepository.save(jobs);

			job.getFilterWithValues().forEach(filter -> {
				JobFilter saveFilter = new JobFilter();
				saveFilter.setJob(save);
				Filters filters = this.filterRepository.findById(filter.getFilterId()).orElseThrow(
						() -> new ResourceNotFoundException("Filter not fount with Id : " + filter.getFilterId()));
				saveFilter.setFilter(filters);

				FilterValues filterValues = this.filterValueRepository.findById(filter.getFilterValueId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"Filter Value not fount with Id : " + filter.getFilterValueId()));
				saveFilter.setFilterValue(filterValues);

				this.jobFilterRepository.save(saveFilter);
			});
			// commented this line due to shoot multiple mails when running bot to post job
			// and mail is sended from info@orogoo.com, due to this inbox is taking space
			// with multiple address not found mails
			// emailServiceImpl.jobPostSendMailToCompany(company.getEmail(), job.getTitle(),
			// company.getName());

			jobResponse.setTitle(save.getTitle());
			jobResponse.setId(save.getId());
			Company company2 = save.getCompany();
			CompanyResponse companyResponse = new CompanyResponse();
			companyResponse.setName(company2.getName());
			companyResponse.setId(company2.getId());
			companyResponse.setMobileNumber(company2.getMobileNumber());
			companyResponse.setEmail(company2.getMobileNumber());
			jobResponse.setCompany(companyResponse);
			jobResponse.setDescription(save.getDescription());
			jobResponse.setExperience(save.getExperience());
			jobResponse.setJobType(save.getJobType());
			jobResponse.setLocation(save.getLocation());
			jobResponse.setSkills(save.getSkills());
			jobResponse.setStatus(save.isStatus());
			jobResponse.setWorkMode(sqlDate);
			jobResponse.setDepartment(save.getDepartment());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponse;
	}

	@Override
	public JobResponse updateJob(Job job) {
		JobResponse jobResponse = new JobResponse();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			com.tuespotsolutions.entity.Job jobs = this.jobRepository.findById(job.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Job is not exist with jobId : " + job.getId()));
			jobs.setTitle(job.getTitle());
			Company company = this.companyRepository.findById(job.getCompanyId()).orElseThrow(
					() -> new ResourceNotFoundException("Company is not exist with companyId : " + job.getCompanyId()));
			jobs.setCompany(company);
			jobs.setDescription(job.getDescription());
			jobs.setExperience(job.getExperience());
			jobs.setJobType(job.getJobType());
			jobs.setLocation(job.getLocation());
			jobs.setModifiedOn(sqlDate);
			jobs.setSkills(job.getSkills());
			jobs.setStatus(job.isStatus());
			jobs.setDepartment(job.getDepartment());
			jobs.setBotJobId(job.getBotJobId());
			com.tuespotsolutions.entity.Job save = this.jobRepository.save(jobs);
			String jobStatus = "";
			String statusColor = "";
			if (save.isStatus()) {
				jobStatus = "Active";
				statusColor = "green";
			} else {
				jobStatus = "Inactive";
				statusColor = "red";
			}
			/*
			 * commented this line due to shoot multiple mails when running bot to post job
			 * and mail is sended from info@orogoo.com, due to this inbox is taking space
			 * with multiple address not found mails
			 */
//			emailServiceImpl.jobStatusSendMailToCompany(company.getEmail(), save.getTitle(), company.getName(),
//					jobStatus, statusColor);
			jobResponse.setTitle(save.getTitle());
			jobResponse.setId(save.getId());
			Company company2 = save.getCompany();
			CompanyResponse companyResponse = new CompanyResponse();
			companyResponse.setName(company2.getName());
			companyResponse.setId(company2.getId());
			companyResponse.setMobileNumber(company2.getMobileNumber());
			companyResponse.setEmail(company2.getMobileNumber());
			jobResponse.setCompany(companyResponse);
			jobResponse.setDescription(save.getDescription());
			jobResponse.setExperience(save.getExperience());
			jobResponse.setJobType(save.getJobType());
			jobResponse.setLocation(save.getLocation());
			jobResponse.setSkills(save.getSkills());
			jobResponse.setStatus(save.isStatus());
			jobResponse.setDepartment(save.getDepartment());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponse;
	}

	@Override
	public JobResponseWithPagination getJobsByComany(Integer page, Integer size, Long companyId) {
		JobResponseWithPagination jobResponseWithPagination = new JobResponseWithPagination();
		Pageable pageable = PageRequest.of(page, size);

		Company company = this.companyRepository.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company is not exist with companyId : " + companyId));
		Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findByCompany(pageable, company);

		List<com.tuespotsolutions.entity.Job> content = findAll.getContent();

		List<JobResponse> jobResponses = new ArrayList<JobResponse>();
		try {

			content.forEach(data -> {

				if (data.isStatus() && data.getDescription() != null && !data.getDescription().isEmpty()
						&& !data.getDescription().equalsIgnoreCase("") && data.getDescription().contains("<html>")) {
					JobResponse jobResponse = new JobResponse();
					jobResponse.setTitle(data.getTitle());
					jobResponse.setId(data.getId());
					Company company2 = data.getCompany();
					CompanyResponse companyResponse = new CompanyResponse();
					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
					jobResponse.setCompany(companyResponse);

					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreateOn());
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
					jobResponse.setDescription(data.getDescription());
					jobResponse.setExperience(data.getExperience());
					jobResponse.setJobType(data.getJobType());
					jobResponse.setLocation(data.getLocation());
					jobResponse.setSkills(data.getSkills());
					jobResponse.setStatus(data.isStatus());
					jobResponse.setDepartment(data.getDepartment());
					jobResponse.setCreatedOn(data.getCreateOn());
					jobResponse.setModifiedOn(data.getModifiedOn());

					jobResponse.setAppliedCount(data.getApplied().size());
					jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
					jobResponse.setComments(getCommentsOfJob(data));
					jobResponse.setLikeCount(getPostLikeCount(data.getId()));
					jobResponses.add(jobResponse);
				}
			});
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		jobResponseWithPagination.setContent(jobResponses);
		jobResponseWithPagination.setLastPage(findAll.isLast());
		jobResponseWithPagination.setPageNumber(findAll.getNumber());
		jobResponseWithPagination.setPageSize(findAll.getSize());
		jobResponseWithPagination.setTotalElement(findAll.getTotalElements());
		jobResponseWithPagination.setTotalPages(findAll.getTotalPages());

		return jobResponseWithPagination;
	}

	public JobResponseWithPagination getJobs(String keyword, Integer page, Integer size) {
		JobResponseWithPagination jobResponseWithPagination = new JobResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
			Page<com.tuespotsolutions.entity.Job> findAll = null;
			if ("N/A".equalsIgnoreCase(keyword)) {
				findAll = this.jobRepository.findAll(pageable);
			} else {
				Specification<com.tuespotsolutions.entity.Job> specification = Specification
						.where(JobSpecification.containsTitle(keyword)
								.or(JobSpecification.containsDepartment(keyword)
										.or(JobSpecification.containsJobLocation(keyword)
												.or(JobSpecification.containsJobType(keyword))
												.or(JobSpecification.containsType(keyword))
												.or(JobSpecification.containsExperience(keyword))
												.or(JobSpecification.containsJobSkills(keyword)))));
				findAll = this.jobRepository.findAll(specification, pageable);
			}

			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();
			List<JobResponse> jobResponses = new ArrayList<>();
			content.forEach(data -> {
				JobResponse jobResponse = new JobResponse();
				jobResponse.setTitle(data.getTitle());
				jobResponse.setId(data.getId());
				Company company2 = data.getCompany();
				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setName(company2.getName());
				companyResponse.setId(company2.getId());
				companyResponse.setMobileNumber(company2.getMobileNumber());
				companyResponse.setEmail(company2.getMobileNumber());
				if (company2.getLogo() != null) {
					if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
						companyResponse.setLogo(fileLogoUrl);
					}else {
						companyResponse.setLogo(jobLogoUrl + company2.getLogo());
					}
				}
				jobResponse.setCompany(companyResponse);

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreateOn());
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
						jobResponse.setActiveHours(diffInMinutes + " minutes");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						jobResponse.setActiveHours(diffInHours + " hours");
					} else {
						jobResponse.setActiveHours(diffInDays + " days");
					}
				} catch (ParseException e) {
					// Handle parsing exception
					e.printStackTrace();
				}

				jobResponse.setDescription(data.getDescription());
				jobResponse.setExperience(data.getExperience());
				jobResponse.setJobType(data.getJobType());
				jobResponse.setLocation(data.getLocation());
				jobResponse.setJobLink(data.getBotJobId());
				jobResponse.setSkills(data.getSkills());
				jobResponse.setStatus(data.isStatus());
				jobResponse.setDepartment(data.getDepartment());
				jobResponse.setCreatedOn(data.getCreateOn());
				jobResponse.setModifiedOn(data.getModifiedOn());
				jobResponse.setAppliedCount(data.getApplied().size());
				jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
				jobResponse.setComments(getCommentsOfJob(data));
				jobResponse.setLikeCount(getPostLikeCount(data.getId()));
				jobResponses.add(jobResponse);
			});

			jobResponseWithPagination.setContent(jobResponses);
			jobResponseWithPagination.setLastPage(findAll.isLast());
			jobResponseWithPagination.setPageNumber(findAll.getNumber());
			jobResponseWithPagination.setPageSize(findAll.getSize());
			jobResponseWithPagination.setTotalElement(findAll.getTotalElements());
			jobResponseWithPagination.setTotalPages(findAll.getTotalPages());

		} catch (Exception e) {
			// Handle exception, e.g., log or notify
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponseWithPagination;
	}

	@Override
	public JobResponse getJobById(Long jobId) {
		JobResponse jobResponse = new JobResponse();
		try {
			com.tuespotsolutions.entity.Job save = this.jobRepository.findById(jobId)
					.orElseThrow(() -> new ResourceNotFoundException("Job is not exist with jobId : " + jobId));
			jobResponse.setTitle(save.getTitle());
			jobResponse.setId(save.getId());
			Company company2 = save.getCompany();
			CompanyResponse companyResponse = new CompanyResponse();
			companyResponse.setName(company2.getName());
			companyResponse.setId(company2.getId());
			companyResponse.setMobileNumber(company2.getMobileNumber());
			companyResponse.setEmail(company2.getEmail());
			companyResponse.setAddress(company2.getAddress());
			companyResponse.setBussinessLocation(companyResponse.getBussinessLocation());
			companyResponse.setCity(company2.getCity());
			companyResponse.setDistrict(company2.getDistrict());
			companyResponse.setGstNo(company2.getGstNo());
			companyResponse.setActualEmail(company2.getActualEmail());
			companyResponse.setActualCCEamil(company2.getActualCCEamil());
			companyResponse.setActualBCCEmail(company2.getActualBCCEmail());
			companyResponse.setWhatsAppNumber(company2.getWhatsAppNumber());
			companyResponse.setPanCard(company2.getPanCard());
			companyResponse.setPinCode(company2.getPinCode());
			companyResponse.setState(company2.getState());
			if (company2.getLogo() != null) {
				if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
					companyResponse.setLogo(fileLogoUrl);
				}else {
					companyResponse.setLogo(jobLogoUrl + company2.getLogo());
				}
			}
			companyResponse.setImageName(company2.getLogo());
			jobResponse.setCompany(companyResponse);

			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(save.getCreateOn());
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

			jobResponse.setDescription(save.getDescription());
			jobResponse.setExperience(save.getExperience());
			jobResponse.setJobType(save.getJobType());
			jobResponse.setLocation(save.getLocation());
			jobResponse.setSkills(save.getSkills());
			jobResponse.setJobLink(save.getBotJobId());
			jobResponse.setStatus(save.isStatus());
			jobResponse.setWorkMode(save.getTitle());
			jobResponse.setDepartment(save.getDepartment());
			jobResponse.setCommentCount(postCommentsRepository.countByJobId(save.getId()));
			jobResponse.setComments(getCommentsOfJob(save));
			jobResponse.setLikeCount(getPostLikeCount(save.getId()));
			List<FiltersListForJobPost> filterWithValues = new ArrayList<FiltersListForJobPost>();

			// find all filters from filter table

			// fild filter value with filter id and jobid

//		List<Filters> filters = this.filterRepository.findAll();	
//		filters.forEach(data->{
//			FiltersListForJobPost filterModel=new FiltersListForJobPost();
//			filterModel.setFilterName(data.getFilterName());
//			filterModel.setId(data.getId());
//			List<JobFilter> filterJobList = this.jobFilterRepository.findByJobAndFilter(save,data);
//			filterJobList.forEach((item)->{
			//
//				FilterValues filterValue = item.getFilterValue();
//				FilterValueResponseForPostJob valueFilter=new FilterValueResponseForPostJob();
//				valueFilter.setFilterValue(filterValue.getFilterValue());
//				valueFilter.setId(filterValue.getId());	
//				filerValues.add(valueFilter);
//				filterModel.setFilterValues(filerValues);
//				filterWithValues.add(filterModel);
//				});	
//		});	

			List<FiltersListForJobPost> filerValues = new ArrayList<FiltersListForJobPost>();
			List<Filters> filters = this.filterRepository.findAll();
			filters.forEach(data -> {
				FiltersListForJobPost filterModel = new FiltersListForJobPost();
				filterModel.setId(data.getId());
				filterModel.setFilterName(data.getFilterName());
				filterModel.setStatus(data.getStatus());
				List<JobFilter> filterJobList = this.jobFilterRepository.findByJobAndFilter(save, data);
				List<FilterValueResponseForPostJob> filterValueList = new ArrayList<FilterValueResponseForPostJob>();
				filterJobList.forEach(dataValue -> {
					FilterValueResponseForPostJob valueFilter = new FilterValueResponseForPostJob();
					valueFilter.setFilterValue(dataValue.getFilterValue().getFilterValue());
					valueFilter.setId(dataValue.getFilterValue().getId());
					filterValueList.add(valueFilter);
				});
				filterModel.setFilterValues(filterValueList);
				filerValues.add(filterModel);
			});

			jobResponse.setFilterWithValues(filerValues);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponse;
	}

	@Override
	public void deleteJob(Long jobId) {
		try {
			com.tuespotsolutions.entity.Job jobs = this.jobRepository.findById(jobId)
					.orElseThrow(() -> new ResourceNotFoundException("Job is not exist with jobId : " + jobId));
			try {

				List<JobApplied> jobAppliedList = this.jobAppliedRepository.findByJob(jobs);
				if (!jobAppliedList.isEmpty()) {
					jobAppliedList.forEach(appliedList -> {
						List<InboxTimeLineStatusLogs> inboxLogs = this.inboxTimeLineStatusLogsRepository
								.findByCompanyIdAndCandidateIdAndJobId(jobs.getCompany().getId(),
										appliedList.getCompanyId(), jobs.getId());
						Optional<CandidateInboxNotification> candidateInboxNotification = this.candidateInboxNotificationRepository
								.findByCandidateIdAndCompanyIdAndJobId(appliedList.getCandidates().getId(),
										appliedList.getCompanyId(), jobs.getId());
						Optional<CompanyInboxNotification> companyInboxNotification = this.companyInboxNotificationRepository
								.findByCandidateIdAndJobIdAndCompanyId(appliedList.getCandidates().getId(),
										jobs.getId(), appliedList.getCompanyId());
						if (!inboxLogs.isEmpty()) {
							this.inboxTimeLineStatusLogsRepository.deleteAll(inboxLogs);
						}
						if (!candidateInboxNotification.isEmpty()) {
							this.candidateInboxNotificationRepository.delete(candidateInboxNotification.get());
						}
						if (!companyInboxNotification.isEmpty()) {
							this.companyInboxNotificationRepository.delete(companyInboxNotification.get());
						}
						this.jobAppliedRepository.delete(appliedList);
					});
					List<JobFilter> findByJob = this.jobFilterRepository.findByJob(jobs);
					if (!findByJob.isEmpty()) {
						findByJob.forEach(data -> {
							this.jobFilterRepository.delete(data);
						});
						this.jobRepository.delete(jobs);
					}
				} else {
					List<JobFilter> findByJob = this.jobFilterRepository.findByJob(jobs);
					if (!findByJob.isEmpty()) {
						findByJob.forEach(data -> {
							System.err.println(data.toString());
							this.jobFilterRepository.delete(data);
						});
					}
					this.jobRepository.delete(jobs);
				}

			} catch (Exception e) {
				e.printStackTrace();
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

	}

	// baljinder
	@Override
	public JobResponseWithPagination searchJobByTitleOrLocation(String jobTitle, String jobLocation, Integer page,
			Integer size) {
		JobResponseWithPagination response = new JobResponseWithPagination();
		try {
			Long userId = extractUserIdFromToken();

			Set<Long> appliedJobIds = new LinkedHashSet<Long>();
			if (userId != null) {
				Optional<Candidate> candidate = this.candidateRepository.findById(userId);

				appliedJobIds = jobAppliedRepository.findByCandidates(candidate.get()).stream()
						.map(jobApplied -> jobApplied.getJob().getId()).collect(Collectors.toSet());
			}

			Specification<com.tuespotsolutions.entity.Job> specification;
			if ((jobTitle != null && jobLocation == null) || (jobTitle == null && jobLocation != null)) {
				specification = Specification.where(JobSpecification.containsTitle(jobTitle)
						.or(JobSpecification.containsDepartment(jobTitle))
						.or(JobSpecification.containsExperience(jobTitle)).or(JobSpecification.containsType(jobTitle))
						.or(JobSpecification.containsJobType(jobTitle))
						.or(JobSpecification.containsLocation(jobLocation)));
			} else {
				specification = Specification.where(JobSpecification.containsTitle(jobTitle)
						.or(JobSpecification.containsDepartment(jobTitle))
						.or(JobSpecification.containsExperience(jobTitle)).or(JobSpecification.containsType(jobTitle))
						.or(JobSpecification.containsJobType(jobTitle))
						.or(JobSpecification.containsLocation(jobLocation)));
			}
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));
			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();
			List<JobResponse> jobResponses = new ArrayList<JobResponse>();

			for (com.tuespotsolutions.entity.Job data : content) {

				if (data.isStatus() && data.getDescription() != null && !data.getDescription().isEmpty()
						&& !data.getDescription().equalsIgnoreCase("") && data.getDescription().contains("<html>")) {
					JobResponse jobResponse = new JobResponse();
					jobResponse.setTitle(data.getTitle());
					jobResponse.setId(data.getId());
					Company company2 = data.getCompany();
					CompanyResponse companyResponse = new CompanyResponse();
					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
					companyResponse.setImageName(company2.getLogo());
					jobResponse.setCompany(companyResponse);
					jobResponse.setDescription(data.getDescription());
					jobResponse.setExperience(data.getExperience());
					jobResponse.setJobType(data.getJobType());
					jobResponse.setLocation(data.getLocation());
					jobResponse.setSkills(data.getSkills());
					jobResponse.setStatus(data.isStatus());
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreateOn());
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
					jobResponse.setDepartment(data.getDepartment());
					jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
					jobResponse.setComments(getCommentsOfJob(data));
					jobResponse.setLikeCount(getPostLikeCount(data.getId()));

					jobResponse.setAppliedStatus(appliedJobIds.contains(data.getId()) ? "Applied" : "Apply");
					jobResponses.add(jobResponse);
				}
			}
			response.setContent(jobResponses);
			response.setLastPage(findAll.isLast());
			response.setPageNumber(findAll.getNumber());
			response.setPageSize(findAll.getSize());
			response.setTotalElement(findAll.getTotalElements());
			response.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	private Long extractUserIdFromToken() {
		// Get the current authenticated user's Authentication object
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// Extract the principal (which should be your UserDetails or custom User
		// object)
		Object principal = authentication.getPrincipal();

		if (principal instanceof UserDetails) {
			// Assuming you have a custom UserDetails implementation
			UserDetails userDetails = (UserDetails) principal;

			return this.userRepository.findByUsername(userDetails.getUsername()).get().getTypeId();

		} else {
			return null;
			// If principal is not UserDetails, handle accordingly (e.g., throw exception)
			// throw new UsernameNotFoundException("User principal is not of expected type
			// UserDetails");
		}
	}

	@Override
	public JobSearchFilters jobSearchingFilters() {
		JobSearchFilters jobFilters = new JobSearchFilters();
		try {
			List<String> findDepartment = this.jobRepository.findDepartment();
			Set<DepartmentFilter> department = new HashSet<DepartmentFilter>();
			findDepartment.forEach(data -> {
				DepartmentFilter departmentFilter = new DepartmentFilter();
				if (data != null) {
					departmentFilter.setTitle(data);
					department.add(departmentFilter);
				}
			});
			jobFilters.setJobDepartment(department);

			List<String> findLocation = this.jobRepository.findLocation();
			Set<LocationFilters> locationFilters = new HashSet<LocationFilters>();
			findLocation.forEach(data -> {
				LocationFilters filters = new LocationFilters();
				if (data != null) {
					filters.setTitle(data);
					locationFilters.add(filters);
				}

			});
			jobFilters.setJobLocation(locationFilters);

//		List<String> findWorkMode = this.jobRepository.findWorkMode();
//		Set<WorkModeFilter> workMode = new HashSet<WorkModeFilter>();
//		findWorkMode.forEach(data -> {
//			WorkModeFilter workModeFilter = new WorkModeFilter();
//			if (data != null) {
//				workModeFilter.setTitle(data);
//				workMode.add(workModeFilter);
//			}
//		});
			// jobFilters.setJobWorkMode(workMode);

			// List<String> findCategory = this.jobRepository.findType();
			Set<JobCategoryFilters> categoryFilters = new HashSet<JobCategoryFilters>();
//		findCategory.forEach(data -> {
//			JobCategoryFilters categoryFilter = new JobCategoryFilters();
//			if (data != null) {
//				categoryFilter.setTitle(data);
//				categoryFilters.add(categoryFilter);
//			}
//		});
			jobFilters.setJobCategory(categoryFilters);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobFilters;
	}

	@Override
	public Set<JobResponse> findByFilters(JobSearchFilters jobSearchFilters) {
		Set<JobResponse> jobResponses = new HashSet<JobResponse>();
		try {
			Set<DepartmentFilter> jobDepartment = jobSearchFilters.getJobDepartment();
			jobDepartment.forEach(data -> {
				if (data.isStatus()) {
					List<com.tuespotsolutions.entity.Job> findByDepartment = this.jobRepository
							.findByDepartment(data.getTitle());
					findByDepartment.forEach(dept -> {
						JobResponse jobResponse = new JobResponse();
						jobResponse.setTitle(dept.getTitle());
						jobResponse.setId(dept.getId());
						Company company2 = dept.getCompany();
						CompanyResponse companyResponse = new CompanyResponse();
						companyResponse.setName(company2.getName());
						companyResponse.setId(company2.getId());
						companyResponse.setMobileNumber(company2.getMobileNumber());
						companyResponse.setEmail(company2.getMobileNumber());
						if (company2.getLogo() != null) {
							if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
							{
								String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
								companyResponse.setLogo(fileLogoUrl);
							}else {
								companyResponse.setLogo(jobLogoUrl + company2.getLogo());
							}
						}
						jobResponse.setCompany(companyResponse);
						jobResponse.setDescription(dept.getDescription());
						jobResponse.setExperience(dept.getExperience());
						jobResponse.setJobType(dept.getJobType());
						jobResponse.setLocation(dept.getLocation());
						jobResponse.setSkills(dept.getSkills());
						jobResponse.setStatus(dept.isStatus());

						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
						TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
						SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						timeStamp.setTimeZone(istTimeZone);
						try {
							Date createdOn = timeStamp.parse(dept.getCreateOn());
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
						jobResponse.setDepartment(dept.getDepartment());
						jobResponses.add(jobResponse);
					});
				}
			});

			Set<JobCategoryFilters> jobCategory = jobSearchFilters.getJobCategory();
			jobCategory.forEach(data -> {
				if (data.isStatus()) {
//				List<com.tuespotsolutions.entity.Job> findByType = this.jobRepository.findByType(data.getTitle());
//				findByType.forEach(dept -> {
//					JobResponse jobResponse = new JobResponse();
//					jobResponse.setTitle(dept.getTitle());
//					jobResponse.setId(dept.getId());
//					Company company2 = dept.getCompany();
//					CompanyResponse companyResponse = new CompanyResponse();
//					companyResponse.setName(company2.getName());
//					companyResponse.setId(company2.getId());
//					companyResponse.setMobileNumber(company2.getMobileNumber());
//					companyResponse.setEmail(company2.getMobileNumber());
//					if (company2.getLogo() != null) {
//						companyResponse.setLogo(jobLogoUrl + company2.getLogo());
//					}
//					jobResponse.setCompany(companyResponse);
//					jobResponse.setDescription(dept.getDescription());
//					jobResponse.setExperience(dept.getExperience());
//					jobResponse.setJobType(dept.getJobType());
//					jobResponse.setLocation(dept.getLocation());
//					jobResponse.setSkills(dept.getSkills());
//					jobResponse.setStatus(dept.isStatus());
//					JobWorkMode jobWorkMode = this.jobWorkModeRepository.findById(dept.getWorkModeId())
//							.orElseThrow(() -> new ResourceNotFoundException("Work Mode Not Found"));
//					jobResponse.setWorkMode(jobWorkMode.getTitle());
					//
//					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
//					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
//					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//					timeStamp.setTimeZone(istTimeZone);
//					try {
//						Date createdOn = timeStamp.parse(dept.getCreateOn());
//						Date date = new Date();
//						String format = timeStamp.format(date);
//						Date parse = timeStamp.parse(format);
//						long createdTime = createdOn.getTime();
//						long nowTime = parse.getTime();
//						long activeHours = nowTime - createdTime;
					//
//						long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
//						long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
//						long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
//						long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
//						if (diffInHours < 1) {
//							jobResponse.setActiveHours(diffInMinutes + " minuts");
//						} else if (diffInHours >= 1 && diffInHours < 24) {
//							jobResponse.setActiveHours(diffInHours + " hour");
//						} else {
//							jobResponse.setActiveHours(diffInDays + " day");
//						}
//					} catch (ParseException e) {
//						// TODO Auto-generated catch block
//						e.printStackTrace();
//					}
//					jobResponse.setDepartment(dept.getDepartment());
//					jobResponses.add(jobResponse);
					// });
				}
			});
			Set<LocationFilters> jobLocation = jobSearchFilters.getJobLocation();
			jobLocation.forEach(data -> {
				if (data.isStatus()) {
					List<com.tuespotsolutions.entity.Job> findByLocation = this.jobRepository
							.findByLocation(data.getTitle());
					findByLocation.forEach(dept -> {
						JobResponse jobResponse = new JobResponse();
						jobResponse.setTitle(dept.getTitle());
						jobResponse.setId(dept.getId());
						Company company2 = dept.getCompany();
						CompanyResponse companyResponse = new CompanyResponse();
						companyResponse.setName(company2.getName());
						companyResponse.setId(company2.getId());
						companyResponse.setMobileNumber(company2.getMobileNumber());
						companyResponse.setEmail(company2.getMobileNumber());
						if (company2.getLogo() != null) {
							if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
							{
								String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
								companyResponse.setLogo(fileLogoUrl);
							}else {
								companyResponse.setLogo(jobLogoUrl + company2.getLogo());
							}
						}
						jobResponse.setCompany(companyResponse);
						jobResponse.setDescription(dept.getDescription());
						jobResponse.setExperience(dept.getExperience());
						jobResponse.setJobType(dept.getJobType());
						jobResponse.setLocation(dept.getLocation());
						jobResponse.setSkills(dept.getSkills());
						jobResponse.setStatus(dept.isStatus());

						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
						TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
						SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						timeStamp.setTimeZone(istTimeZone);
						try {
							Date createdOn = timeStamp.parse(dept.getCreateOn());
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
						jobResponse.setDepartment(dept.getDepartment());
						jobResponse.setCreatedOn(dept.getCreateOn());
						jobResponse.setModifiedOn(dept.getModifiedOn());
						jobResponses.add(jobResponse);
					});
				}
			});
			Set<WorkModeFilter> jobWorkMode = jobSearchFilters.getJobWorkMode();
			jobWorkMode.forEach(data -> {
				if (data.isStatus()) {
					List<com.tuespotsolutions.entity.Job> findByJobType = this.jobRepository
							.findByJobType(data.getTitle());
					findByJobType.forEach(dept -> {
						JobResponse jobResponse = new JobResponse();
						jobResponse.setTitle(dept.getTitle());
						jobResponse.setId(dept.getId());
						Company company2 = dept.getCompany();
						CompanyResponse companyResponse = new CompanyResponse();
						companyResponse.setName(company2.getName());
						companyResponse.setId(company2.getId());
						companyResponse.setMobileNumber(company2.getMobileNumber());
						companyResponse.setEmail(company2.getMobileNumber());
						if (company2.getLogo() != null) {
							if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
							{
								String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
								companyResponse.setLogo(fileLogoUrl);
							}else {
								companyResponse.setLogo(jobLogoUrl + company2.getLogo());
							}
						}
						jobResponse.setCompany(companyResponse);
						jobResponse.setDescription(dept.getDescription());
						jobResponse.setExperience(dept.getExperience());
						jobResponse.setJobType(dept.getJobType());
						jobResponse.setLocation(dept.getLocation());
						jobResponse.setSkills(dept.getSkills());
						jobResponse.setStatus(dept.isStatus());

						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
						TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
						SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						timeStamp.setTimeZone(istTimeZone);
						try {
							Date createdOn = timeStamp.parse(dept.getCreateOn());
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
						jobResponse.setDepartment(dept.getDepartment());
						jobResponse.setCreatedOn(dept.getCreateOn());
						jobResponse.setModifiedOn(dept.getModifiedOn());
						jobResponses.add(jobResponse);
					});
				}
			});

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponses;
	}

	@Override
	public JobResponseWithPagination findByJobAccordingToCandidateSkillSet(Long candidateId, Integer page,
			Integer size) {
		JobResponseWithPagination jobResponseWithPagination = new JobResponseWithPagination();

		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Exist"));

		List<CandidateSkills> candidateSkills = this.candidateSkillsRepository.findByCandidate(candidate);
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

		Specification<com.tuespotsolutions.entity.Job> jobSpecification = Specification
				.where(JobListAccordingToSkillSetSpecification.containSkills(candidateSkills.get(0).getSkill()));

		Set<Long> appliedJobIds = jobAppliedRepository.findByCandidates(candidate).stream()
				.map(jobApplied -> jobApplied.getJob().getId()).collect(Collectors.toSet());

		Page<com.tuespotsolutions.entity.Job> jobPage = this.jobRepository.findAll(jobSpecification, pageable);
		List<com.tuespotsolutions.entity.Job> jobList = jobPage.getContent();

		List<JobResponse> jobResponses = jobList.stream()
				.filter(job -> job.isStatus() && job.getDescription() != null && !job.getDescription().isEmpty()
						&& !job.getDescription().equalsIgnoreCase("") && job.getDescription().contains("<html>"))
				.map(job -> createJobResponse(job, appliedJobIds)).collect(Collectors.toList());

		jobResponses.sort(Comparator.comparing(JobResponse::getId).reversed());

		jobResponseWithPagination.setContent(jobResponses);
		jobResponseWithPagination.setLastPage(jobPage.isLast());
		jobResponseWithPagination.setPageNumber(jobPage.getNumber());
		jobResponseWithPagination.setPageSize(jobPage.getSize());
		jobResponseWithPagination.setTotalElement(jobPage.getTotalElements());
		jobResponseWithPagination.setTotalPages(jobPage.getTotalPages());

		return jobResponseWithPagination;
	}

	private JobResponse createJobResponse(com.tuespotsolutions.entity.Job job, Set<Long> appliedJobIds) {
		JobResponse jobResponse = new JobResponse();
		jobResponse.setId(job.getId());
		jobResponse.setTitle(job.getTitle());
		Company company = job.getCompany();
		CompanyResponse companyResponse = new CompanyResponse();
		companyResponse.setId(company.getId());
		companyResponse.setName(company.getName());
		companyResponse.setMobileNumber(company.getMobileNumber());
		companyResponse.setEmail(company.getEmail());
		if (company.getLogo() != null) {
			if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3( company.getLogo());
				companyResponse.setLogo(fileLogoUrl);
			}else {
				companyResponse.setLogo(jobLogoUrl + company.getLogo());
			}
		}
		companyResponse.setImageName(company.getLogo());
		jobResponse.setCompany(companyResponse);
		jobResponse.setDescription(job.getDescription());
		jobResponse.setExperience(job.getExperience());
		jobResponse.setJobType(job.getJobType());
		jobResponse.setLocation(job.getLocation());
		jobResponse.setSkills(job.getSkills());
		jobResponse.setStatus(job.isStatus());

		// Calculate active hours
		try {
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));

			Date createdOn = timeStamp.parse(job.getCreateOn());
			Date now = new Date();
			long activeHours = now.getTime() - createdOn.getTime();

			long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
			if (diffInHours < 1) {
				jobResponse.setActiveHours(TimeUnit.MILLISECONDS.toMinutes(activeHours) + " minutes");
			} else if (diffInHours < 24) {
				jobResponse.setActiveHours(diffInHours + " hours");
			} else {
				jobResponse.setActiveHours(TimeUnit.MILLISECONDS.toDays(activeHours) + " days");
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}

		jobResponse.setDepartment(job.getDepartment());
		jobResponse.setCreatedOn(job.getCreateOn());
		jobResponse.setModifiedOn(job.getModifiedOn());
		jobResponse.setCommentCount(postCommentsRepository.countByJobId(job.getId()));
		jobResponse.setComments(getCommentsOfJob(job));
		jobResponse.setLikeCount(getPostLikeCount(job.getId()));
		jobResponse.setAppliedStatus(appliedJobIds.contains(job.getId()) ? "Applied" : "Apply");

		return jobResponse;
	}

	private List<PostCommentResponse> getCommentsOfJob(com.tuespotsolutions.entity.Job job) {
		Pageable pageableOnly10Record = PageRequest.of(0, 10);
		List<PostComments> commentsList = this.postCommentsRepository.findTop10ByJobIdOrderByCreatedOnDesc(job.getId(),
				pageableOnly10Record);

		List<PostCommentResponse> response = new LinkedList<PostCommentResponse>();
		for (PostComments comment : commentsList) {

			Optional<User> user = this.userRepository.findById(comment.getCandidateId());

			if (user.isPresent()) {
				Optional<Candidate> candiateDetail = this.candidateRepository.findById(user.get().getTypeId());
				if (candiateDetail.isPresent() &&  comment.isStatus()) {
					Candidate candidate = candiateDetail.get();
					PostCommentResponse commentResponse = new PostCommentResponse();
					commentResponse.setId(comment.getId());
					commentResponse.setCandiateId(user.get().getId());
					commentResponse.setCandidateName(candidate.getName());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						commentResponse.setImage(fileImageUrl);
					}else {
						commentResponse.setImage(jobLogoUrl + candidate.getImage());
					}
					commentResponse.setMessage(comment.getMessage());
					commentResponse.setCreatedAt(comment.getCreatedOn());
					commentResponse.setModifiedAt(comment.getModifiedOn());
					commentResponse.setStatus(comment.isStatus());

					response.add(commentResponse);
				}
			}
		}
		return response;
	}

	@Override
	public JobResponseWithPagination getJobsByComanyForCompanyPanelJobList(Integer page, Integer size, Long companyId) {
		JobResponseWithPagination jobResponseWithPagination = new JobResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

			Company company = this.companyRepository.findById(companyId).orElseThrow(
					() -> new ResourceNotFoundException("Company is not exist with companyId : " + companyId));
			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findByCompany(pageable, company);

			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();

			List<JobResponse> jobResponses = new ArrayList<JobResponse>();
			content.forEach(data -> {

				JobResponse jobResponse = new JobResponse();
				jobResponse.setTitle(data.getTitle());
				jobResponse.setId(data.getId());

				Company company2 = data.getCompany();
				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setName(company2.getName());
				companyResponse.setId(company2.getId());
				companyResponse.setMobileNumber(company2.getMobileNumber());
				companyResponse.setEmail(company2.getMobileNumber());
				if (company2.getLogo() != null) {
					if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
						companyResponse.setLogo(fileLogoUrl);
					}else {
						companyResponse.setLogo(jobLogoUrl + company2.getLogo());
					}
				}
				jobResponse.setCompany(companyResponse);

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreateOn());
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
				jobResponse.setDescription(data.getDescription());
				jobResponse.setExperience(data.getExperience());
				jobResponse.setJobType(data.getJobType());
				jobResponse.setLocation(data.getLocation());
				jobResponse.setSkills(data.getSkills());
				jobResponse.setAppliedCount(data.getApplied().size());
				jobResponse.setStatus(data.isStatus());
				jobResponse.setDepartment(data.getDepartment());
				jobResponse.setCreatedOn(data.getCreateOn());
				jobResponse.setModifiedOn(data.getModifiedOn());
				jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
				jobResponse.setComments(getCommentsOfJob(data));
				jobResponse.setLikeCount(getPostLikeCount(data.getId()));
				jobResponses.add(jobResponse);
			});

			Collections.sort(jobResponses, new Comparator<JobResponse>() {

				@Override
				public int compare(JobResponse o1, JobResponse o2) {
					return Boolean.compare(o2.isStatus(), o1.isStatus());
				}

			});

			jobResponseWithPagination.setContent(jobResponses);
			jobResponseWithPagination.setLastPage(findAll.isLast());
			jobResponseWithPagination.setPageNumber(findAll.getNumber());
			jobResponseWithPagination.setPageSize(findAll.getSize());
			jobResponseWithPagination.setTotalElement(findAll.getTotalElements());
			jobResponseWithPagination.setTotalPages(findAll.getTotalPages());

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponseWithPagination;
	}

	@Override
	public List<CityResponse> findAllCities() {
		List<CityResponse> cityResponses = new ArrayList<CityResponse>();
		try {
			List<City> findAll = this.cityRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
			findAll.forEach(data -> {
				CityResponse cityResponse = new CityResponse();
				cityResponse.setCityName(data.getName());
				cityResponse.setId(data.getId());
				cityResponses.add(cityResponse);
			});

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return cityResponses;
	}

	@Override
	public List<BotJobResponse> getJobByJobBotId(String jobBotId) {
		List<com.tuespotsolutions.entity.Job> botJobs = this.jobRepository.findByBotJobId(jobBotId);
		List<BotJobResponse> response = new ArrayList<BotJobResponse>();
		if (!botJobs.isEmpty()) {
			botJobs.forEach(data -> {
				BotJobResponse botJobResponse = new BotJobResponse();
				botJobResponse.setJobId(data.getId());
				botJobResponse.setBotJobId(data.getBotJobId());
				botJobResponse.setJobName(data.getTitle());
				response.add(botJobResponse);
			});
		} else {
			throw new ResourceNotFoundException("Job Not found with botJobId : " + jobBotId);
		}
		return response;
	}
	@Cacheable(value = "jobTitles")
	@Override
	public List<JobsNamesForSearch> getJobTitleForJobSearch() {
		List<com.tuespotsolutions.entity.Job> jobs = this.jobRepository.findDistictTitle();
		List<JobsNamesForSearch> response = new ArrayList<JobsNamesForSearch>();
		jobs.forEach(data -> {
			if (data.isStatus()) {
				JobsNamesForSearch namesForSearch = new JobsNamesForSearch();
				namesForSearch.setJobTitle(data.getTitle());
				response.add(namesForSearch);
			}
		});
		return response;
	}


	@CacheEvict(value = "jobTitles", allEntries = true)
	public void refreshJobTitles() {
		logger.info("Job titles cache cleared!");
	}

	@Override
	public List<JobResponseForExcel> getJobDetail(String columnName, String operator, String value) {
		// TODO Auto-generated method stub
		List<com.tuespotsolutions.entity.Job> content = new ArrayList<>();
		if ("N/A".equalsIgnoreCase(columnName) && "N/A".equalsIgnoreCase(operator) && "N/A".equalsIgnoreCase(value)) {
			content = this.jobRepository.findAll();
		} else {
			if (operator.equalsIgnoreCase("like")) {
				value += "'%" + value + "%'";
			}
			String query = "SELECT * FROM job WHERE CASE WHEN '" + operator + "' = '<=' THEN " + columnName + " <= "
					+ value + " WHEN '" + operator + "' = '!=' THEN " + columnName + " != " + value + " WHEN '"
					+ operator + "' = '<' THEN " + columnName + " < " + value + " WHEN '" + operator + "' = '<=' THEN "
					+ columnName + " <= " + value + " WHEN '" + operator + "' = '>' THEN " + columnName + " > " + value
					+ " WHEN '" + operator + "' = '=' THEN " + columnName + " = " + value + " WHEN '" + operator
					+ "' = '>=' THEN " + columnName + " >= " + value + "  ELSE " + columnName + " " + operator + " "
					+ value + "  END";
			System.err.println(query);
			content = jdbcTemplate.query(query, new BeanPropertyRowMapper<>(com.tuespotsolutions.entity.Job.class));
		}
		System.out.println("line no:1223 " + content.toString());
		List<JobResponseForExcel> jobResponses = new ArrayList<JobResponseForExcel>();
		content.forEach(data -> {
			if (data.isStatus()) {
				JobResponseForExcel jobResponse = new JobResponseForExcel();
				jobResponse.setTitle(data.getTitle());
				jobResponse.setId(data.getId());
				// Company company2 = data.getCompany();
				CompanyResponse companyResponse = new CompanyResponse();
				if (data.getCompany() != null) {
					Company company2 = this.companyRepository.findById(data.getCompany().getId()).get();

					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
				}
				// jobResponse.setCompany(companyResponse);

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreateOn());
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
						jobResponse.setActiveTime(diffInMinutes + " minuts");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						jobResponse.setActiveTime(diffInHours + " hour");
					} else {
						jobResponse.setActiveTime(diffInDays + " day");
					}
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				jobResponse.setDescription(data.getDescription());
				jobResponse.setExperience(data.getExperience());
				jobResponse.setJobType(data.getJobType());
				jobResponse.setLocation(data.getLocation());
				jobResponse.setSkills(data.getSkills());
				jobResponse.setDepartment(data.getDepartment());
				jobResponse.setCreatedOn(data.getCreateOn());
				jobResponse.setModifiedOn(data.getModifiedOn());
				jobResponses.add(jobResponse);
			}

		});

		return jobResponses;
	}

	@Override
	public Map<String, String> sendCandidateResumeMailToCompany(ComposeMailToCompanyModel composeMailToCompany) {
		Map<String, String> resp = new HashMap<String, String>();
		Company company = this.companyRepository.findById(composeMailToCompany.getCompanyId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Company Not Found with companyId : " + composeMailToCompany.getCompanyId()));
		logger.info("sendCandidateResumeMailToCompany find company : " + company.toString());
		com.tuespotsolutions.entity.Job job = this.jobRepository
				.findByIdAndCompany(composeMailToCompany.getJobId(), company)
				.orElseThrow(() -> new ResourceNotFoundException("Job Not Found : " + composeMailToCompany.getJobId()));
		logger.info("sendCandidateResumeMailToCompany find job : " + job.toString());
		try {
			List<JobApplied> applierList = this.jobAppliedRepository.findByJob(job);

			logger.info("sendCandidateResumeMailToCompany find applierList : " + applierList.toString());

			List<String> resumeList = new ArrayList<String>();
			applierList.forEach(data -> {
				Candidate candidate = this.candidateRepository.findById(data.getCandidates().getId())
						.orElseThrow(() -> new ResourceNotFoundException("Candiate Not Found : " + data.toString()));
				resumeList.add(resumePath + candidate.getResume());
			});

			if (company.getActualEmail() == null) {
				throw new NullFieldException("Acctual Email is null");
			}

			logger.info("Mail ready to send == AcctualEmail : " + company.getActualEmail() + " === companyName : "
					+ company.getName() + " ====== Subject : " + composeMailToCompany.getSubject() + " ==== Message : "
					+ composeMailToCompany.getMessage() + " == resume list : " + resumeList.toString());
			// send mail
			int response = this.emailServiceImpl.sendEmailToCompanyWithResumeListAttachemt(company.getActualEmail(),
					company.getName(), composeMailToCompany.getSubject(), composeMailToCompany.getMessage(),
					resumeList);
			logger.info("Mail response : " + response);
			if (response == 1) {
				resp.put("message", "Mail has been sended successfully");
				return resp;
			} else {
				resp.put("message", "Mail has Not sended successfully. Check the Logs");
				return resp;
			}

		} catch (Exception e) {
			resp.put("message", e.getMessage());
			logger.info("Exception : " + e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return resp;
		}

	}

	private Long getPostLikeCount(Long jobId) {
		return this.likeOnPostRepository.countByJobId(jobId);
	}

	@Override
	public JobResponse getJobByIdWithoutToken(Long jobId) {
		JobResponse jobResponse = new JobResponse();
		try {
			Long userId = extractUserIdFromToken();

			Set<Long> appliedJobIds = new LinkedHashSet<Long>();
			if (userId != null) {
				Optional<Candidate> candidate = this.candidateRepository.findById(userId);

				appliedJobIds = jobAppliedRepository.findByCandidates(candidate.get()).stream()
						.map(jobApplied -> jobApplied.getJob().getId()).collect(Collectors.toSet());
			}

			com.tuespotsolutions.entity.Job save = this.jobRepository.findById(jobId)
					.orElseThrow(() -> new ResourceNotFoundException("Job is not exist with jobId : " + jobId));
			jobResponse.setTitle(save.getTitle());
			jobResponse.setId(save.getId());
			Company company2 = save.getCompany();
			CompanyResponse companyResponse = new CompanyResponse();
			companyResponse.setName(company2.getName());
			companyResponse.setId(company2.getId());
			companyResponse.setMobileNumber(company2.getMobileNumber());
			companyResponse.setEmail(company2.getEmail());
			companyResponse.setAddress(company2.getAddress());
			companyResponse.setBussinessLocation(companyResponse.getBussinessLocation());
			companyResponse.setCity(company2.getCity());
			companyResponse.setDistrict(company2.getDistrict());
			companyResponse.setGstNo(company2.getGstNo());
			companyResponse.setActualEmail(company2.getActualEmail());
			companyResponse.setActualCCEamil(company2.getActualCCEamil());
			companyResponse.setActualBCCEmail(company2.getActualBCCEmail());
			companyResponse.setWhatsAppNumber(company2.getWhatsAppNumber());
			companyResponse.setPanCard(company2.getPanCard());
			companyResponse.setPinCode(company2.getPinCode());
			companyResponse.setState(company2.getState());
			if (company2.getLogo() != null) {
				if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
					companyResponse.setLogo(fileLogoUrl);
				}else {
					companyResponse.setLogo(jobLogoUrl + company2.getLogo());
				}
			}
			companyResponse.setImageName(company2.getLogo());
			jobResponse.setCompany(companyResponse);

			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(save.getCreateOn());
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

			jobResponse.setDescription(save.getDescription());
			jobResponse.setExperience(save.getExperience());
			jobResponse.setJobType(save.getJobType());
			jobResponse.setLocation(save.getLocation());
			jobResponse.setSkills(save.getSkills());
			jobResponse.setJobLink(save.getBotJobId());
			jobResponse.setStatus(save.isStatus());
			jobResponse.setWorkMode(save.getTitle());
			jobResponse.setDepartment(save.getDepartment());
			jobResponse.setCommentCount(postCommentsRepository.countByJobId(save.getId()));
			jobResponse.setComments(getCommentsOfJob(save));
			jobResponse.setLikeCount(getPostLikeCount(save.getId()));
			jobResponse.setAppliedStatus(appliedJobIds.contains(save.getId()) ? "Applied" : "Apply");
			List<FiltersListForJobPost> filterWithValues = new ArrayList<FiltersListForJobPost>();

			// find all filters from filter table

			// fild filter value with filter id and jobid

//		List<Filters> filters = this.filterRepository.findAll();	
//		filters.forEach(data->{
//			FiltersListForJobPost filterModel=new FiltersListForJobPost();
//			filterModel.setFilterName(data.getFilterName());
//			filterModel.setId(data.getId());
//			List<JobFilter> filterJobList = this.jobFilterRepository.findByJobAndFilter(save,data);
//			filterJobList.forEach((item)->{
			//
//				FilterValues filterValue = item.getFilterValue();
//				FilterValueResponseForPostJob valueFilter=new FilterValueResponseForPostJob();
//				valueFilter.setFilterValue(filterValue.getFilterValue());
//				valueFilter.setId(filterValue.getId());	
//				filerValues.add(valueFilter);
//				filterModel.setFilterValues(filerValues);
//				filterWithValues.add(filterModel);
//				});	
//		});	

			List<FiltersListForJobPost> filerValues = new ArrayList<FiltersListForJobPost>();
			List<Filters> filters = this.filterRepository.findAll();
			filters.forEach(data -> {
				FiltersListForJobPost filterModel = new FiltersListForJobPost();
				filterModel.setId(data.getId());
				filterModel.setFilterName(data.getFilterName());
				filterModel.setStatus(data.getStatus());
				List<JobFilter> filterJobList = this.jobFilterRepository.findByJobAndFilter(save, data);
				List<FilterValueResponseForPostJob> filterValueList = new ArrayList<FilterValueResponseForPostJob>();
				filterJobList.forEach(dataValue -> {
					FilterValueResponseForPostJob valueFilter = new FilterValueResponseForPostJob();
					valueFilter.setFilterValue(dataValue.getFilterValue().getFilterValue());
					valueFilter.setId(dataValue.getFilterValue().getId());
					filterValueList.add(valueFilter);
				});
				filterModel.setFilterValues(filterValueList);
				filerValues.add(filterModel);
			});

			jobResponse.setFilterWithValues(filerValues);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return jobResponse;
	}

	@Override
	public JobResponseWithPagination searchJobByTitleOrLocationFromHomePage(String jobTitle, String jobLocation,
			Integer page, Integer size) {
		JobResponseWithPagination response = new JobResponseWithPagination();
		try {
			Specification<com.tuespotsolutions.entity.Job> specification;
			if ((jobTitle != null && jobLocation == null) || (jobTitle == null && jobLocation != null)) {
				specification = Specification.where(JobSpecification.containsTitle(jobTitle)
						.or(JobSpecification.containsDepartment(jobTitle))
						.or(JobSpecification.containsExperience(jobTitle)).or(JobSpecification.containsType(jobTitle))
						.or(JobSpecification.containsJobType(jobTitle))
						.or(JobSpecification.containsLocation(jobLocation)));
			} else {
				specification = Specification.where(JobSpecification.containsTitle(jobTitle)
						.or(JobSpecification.containsDepartment(jobTitle))
						.or(JobSpecification.containsExperience(jobTitle)).or(JobSpecification.containsType(jobTitle))
						.or(JobSpecification.containsJobType(jobTitle))
						.or(JobSpecification.containsLocation(jobLocation)));
			}
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));
			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();
			List<JobResponse> jobResponses = new ArrayList<JobResponse>();

			for (com.tuespotsolutions.entity.Job data : content) {

				if (data.isStatus() && data.getDescription() != null && !data.getDescription().isEmpty()
						&& !data.getDescription().equalsIgnoreCase("") && data.getDescription().contains("<html>")) {
					JobResponse jobResponse = new JobResponse();
					jobResponse.setTitle(data.getTitle());
					jobResponse.setId(data.getId());
					Company company2 = data.getCompany();
					CompanyResponse companyResponse = new CompanyResponse();
					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
					companyResponse.setImageName(company2.getLogo());
					jobResponse.setCompany(companyResponse);
					jobResponse.setDescription(data.getDescription());
					jobResponse.setExperience(data.getExperience());
					jobResponse.setJobType(data.getJobType());
					jobResponse.setLocation(data.getLocation());
					jobResponse.setSkills(data.getSkills());
					jobResponse.setStatus(data.isStatus());
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreateOn());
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
					jobResponse.setDepartment(data.getDepartment());
					jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
					jobResponse.setComments(getCommentsOfJob(data));
					jobResponse.setLikeCount(getPostLikeCount(data.getId()));
					jobResponses.add(jobResponse);
				}
			}
			response.setContent(jobResponses);
			response.setLastPage(findAll.isLast());
			response.setPageNumber(findAll.getNumber());
			response.setPageSize(findAll.getSize());
			response.setTotalElement(findAll.getTotalElements());
			response.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public JobResponseWithPagination searchJobByTitleOrLocationFromHomePageV2(String title, Integer page,
			Integer size) {
		JobResponseWithPagination response = new JobResponseWithPagination();
		try {
			Specification<com.tuespotsolutions.entity.Job> specification = null;
			if ((title != null)) {
				String decodedString = new String(Base64.getDecoder().decode(title), StandardCharsets.UTF_8);
				String jobTitle = "";
				String jobLocation = "";
				String experience = "";

				if (decodedString.contains("-jobs-in-") && (!decodedString.contains("-experience-"))) {
					String[] parts = decodedString.split("-jobs-in-");
					jobTitle = parts[0];
					jobLocation = parts[1];
				} else if (decodedString.endsWith("-jobs")) {
					jobTitle = decodedString.substring(0, decodedString.length() - 5);
				} else if (decodedString.startsWith("jobs-in-")) {
					jobLocation = decodedString.substring(8);
				} else if (decodedString.contains("-jobs-experience-")) {
					String[] parts = decodedString.split("-jobs-experience-");
					jobTitle = parts[0];
					experience = parts[1];
				} else if ((decodedString.contains("-jobs-in-")) && (decodedString.contains("-experience-"))) {
					String[] parts = decodedString.split("-jobs-in-");
					jobTitle = parts[0];
					jobLocation = parts[1];

					String[] split = jobLocation.split("-experience-");

					jobLocation = split[0];
					experience = split[1];

				}

				System.out.println("Job Title : " + jobTitle);
				System.out.println("Job Location : " + jobLocation);
				System.out.println("Job experience : " + experience);

				if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {
					System.out.println("title *** location ");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle)
							.and(JobSpecification.containsLocation(jobLocation)));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (jobLocation == null || jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {
					System.out.println("title title");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle));

				} else if ((jobTitle == null || jobTitle.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {

					System.out.println("location ");

					specification = Specification.where(JobSpecification.containsLocation(jobLocation));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (experience != null && !experience.equalsIgnoreCase(""))
						&& (jobLocation == null || jobLocation.equalsIgnoreCase(""))) {
					System.out.println("experience ==================");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle)
							.and(JobSpecification.containsExperience(experience)));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (experience != null && !experience.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))) {
					System.out.println("experience ==================");
					specification = Specification.where(
							JobSpecification.containsTitle(jobTitle).and(JobSpecification.containsLocation(jobLocation))
									.and(JobSpecification.containsExperience(experience)));
				}

			}
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));
			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();
			List<JobResponse> jobResponses = new ArrayList<JobResponse>();

			for (com.tuespotsolutions.entity.Job data : content) {

				if (data.isStatus() && data.getDescription() != null && !data.getDescription().isEmpty()
						&& !data.getDescription().equalsIgnoreCase("") && data.getDescription().contains("<html>")) {
					JobResponse jobResponse = new JobResponse();
					jobResponse.setTitle(data.getTitle());
					jobResponse.setId(data.getId());
					Company company2 = data.getCompany();
					CompanyResponse companyResponse = new CompanyResponse();
					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
					companyResponse.setImageName(company2.getLogo());
					jobResponse.setCompany(companyResponse);
					jobResponse.setDescription(data.getDescription());
					jobResponse.setExperience(data.getExperience());
					jobResponse.setJobType(data.getJobType());
					jobResponse.setLocation(data.getLocation());
					jobResponse.setSkills(data.getSkills());
					jobResponse.setStatus(data.isStatus());
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreateOn());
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
					jobResponse.setDepartment(data.getDepartment());
					jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
					jobResponse.setComments(getCommentsOfJob(data));
					jobResponse.setLikeCount(getPostLikeCount(data.getId()));
					jobResponses.add(jobResponse);
				}
			}
			response.setContent(jobResponses);
			response.setLastPage(findAll.isLast());
			response.setPageNumber(findAll.getNumber());
			response.setPageSize(findAll.getSize());
			response.setTotalElement(findAll.getTotalElements());
			response.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public JobResponseWithPagination searchJobByFiltersV2(FilterRequestV2 filterRequest, Integer page, Integer size) {
		JobResponseWithPagination response = new JobResponseWithPagination();
		try {
			Specification<com.tuespotsolutions.entity.Job> specification = JobSpecification.filterJobs(true,
					filterRequest.getTitles(), filterRequest.getExperiences(), filterRequest.getLocations());
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));

			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> content = findAll.getContent();
			List<JobResponse> jobResponses = new ArrayList<JobResponse>();

			for (com.tuespotsolutions.entity.Job data : content) {
				if (data.isStatus() && data.getDescription() != null && !data.getDescription().isEmpty()
						&& !data.getDescription().equalsIgnoreCase("")) {
					JobResponse jobResponse = new JobResponse();
					jobResponse.setTitle(data.getTitle());
					jobResponse.setId(data.getId());
					Company company2 = data.getCompany();
					CompanyResponse companyResponse = new CompanyResponse();
					companyResponse.setName(company2.getName());
					companyResponse.setId(company2.getId());
					companyResponse.setMobileNumber(company2.getMobileNumber());
					companyResponse.setEmail(company2.getMobileNumber());
					if (company2.getLogo() != null) {
						if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
						{
							String fileLogoUrl = fileUploadS3.downloadFileFromS3( company2.getLogo());
							companyResponse.setLogo(fileLogoUrl);
						}else {
							companyResponse.setLogo(jobLogoUrl + company2.getLogo());
						}
					}
					companyResponse.setImageName(company2.getLogo());
					jobResponse.setCompany(companyResponse);
					jobResponse.setDescription(data.getDescription());
					jobResponse.setExperience(data.getExperience());
					jobResponse.setJobType(data.getJobType());
					jobResponse.setLocation(data.getLocation());
					jobResponse.setSkills(data.getSkills());
					jobResponse.setStatus(data.isStatus());
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					try {
						Date createdOn = timeStamp.parse(data.getCreateOn());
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
							jobResponse.setActiveHours(diffInMinutes + " minuts");
						} else if (diffInHours >= 1 && diffInHours < 24) {
							jobResponse.setActiveHours(diffInHours + " hour");
						} else {
							jobResponse.setActiveHours(diffInDays + " day");
						}

					} catch (ParseException e) {
						e.printStackTrace();
					}
					jobResponse.setDepartment(data.getDepartment());
					jobResponse.setCommentCount(postCommentsRepository.countByJobId(data.getId()));
					jobResponse.setComments(getCommentsOfJob(data));
					jobResponse.setLikeCount(getPostLikeCount(data.getId()));
					jobResponses.add(jobResponse);
				}
				response.setContent(jobResponses);
				response.setLastPage(findAll.isLast());
				response.setPageNumber(findAll.getNumber());
				response.setPageSize(findAll.getSize());
				response.setTotalElement(findAll.getTotalElements());
				response.setTotalPages(findAll.getTotalPages());
			}
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return response;
	}

	@Override
	public JobResponseWithPagination searchJobByTitleOrLocationForLoggedInCandidateV2(String title,Long candidateId, Integer page,
			Integer size) {
		JobResponseWithPagination response = new JobResponseWithPagination();
		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Exist"));
		Set<Long> appliedJobIds = jobAppliedRepository.findByCandidates(candidate).stream()
				.map(jobApplied -> jobApplied.getJob().getId()).collect(Collectors.toSet());
		try {
			Specification<com.tuespotsolutions.entity.Job> specification = null;
			if ((title != null)) {
				String decodedString = new String(Base64.getDecoder().decode(title), StandardCharsets.UTF_8);
				String jobTitle = "";
				String jobLocation = "";
				String experience = "";

				if (decodedString.contains("-jobs-in-") && (!decodedString.contains("-experience-"))) {
					String[] parts = decodedString.split("-jobs-in-");
					jobTitle = parts[0];
					jobLocation = parts[1];
				} else if (decodedString.endsWith("-jobs")) {
					jobTitle = decodedString.substring(0, decodedString.length() - 5);
				} else if (decodedString.startsWith("jobs-in-")) {
					jobLocation = decodedString.substring(8);
				} else if (decodedString.contains("-jobs-experience-")) {
					String[] parts = decodedString.split("-jobs-experience-");
					jobTitle = parts[0];
					experience = parts[1];
				} else if ((decodedString.contains("-jobs-in-")) && (decodedString.contains("-experience-"))) {
					String[] parts = decodedString.split("-jobs-in-");
					jobTitle = parts[0];
					jobLocation = parts[1];

					String[] split = jobLocation.split("-experience-");

					jobLocation = split[0];
					experience = split[1];

				}

				System.out.println("Job Title : " + jobTitle);
				System.out.println("Job Location : " + jobLocation);
				System.out.println("Job experience : " + experience);

				if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {
					System.out.println("title *** location ");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle)
							.and(JobSpecification.containsLocation(jobLocation)));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (jobLocation == null || jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {
					System.out.println("title title");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle));

				} else if ((jobTitle == null || jobTitle.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))
						&& (experience == null || experience.equalsIgnoreCase(""))) {

					System.out.println("location ");

					specification = Specification.where(JobSpecification.containsLocation(jobLocation));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (experience != null && !experience.equalsIgnoreCase(""))
						&& (jobLocation == null || jobLocation.equalsIgnoreCase(""))) {
					System.out.println("experience ==================");
					specification = Specification.where(JobSpecification.containsTitle(jobTitle)
							.and(JobSpecification.containsExperience(experience)));
				} else if ((jobTitle != null && !jobTitle.equalsIgnoreCase(""))
						&& (experience != null && !experience.equalsIgnoreCase(""))
						&& (jobLocation != null && !jobLocation.equalsIgnoreCase(""))) {
					System.out.println("experience ==================");
					specification = Specification.where(
							JobSpecification.containsTitle(jobTitle).and(JobSpecification.containsLocation(jobLocation))
									.and(JobSpecification.containsExperience(experience)));
				}

			}
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));
			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> jobList = findAll.getContent();
			List<JobResponse> jobResponses = jobList.stream()
					.filter(job -> job.isStatus() && job.getDescription() != null && !job.getDescription().isEmpty()
							&& !job.getDescription().equalsIgnoreCase("") && job.getDescription().contains("<html>"))
					.map(job -> createJobResponse(job, appliedJobIds)).collect(Collectors.toList());

			jobResponses.sort(Comparator.comparing(JobResponse::getId).reversed());

			response.setContent(jobResponses);
			response.setLastPage(findAll.isLast());
			response.setPageNumber(findAll.getNumber());
			response.setPageSize(findAll.getSize());
			response.setTotalElement(findAll.getTotalElements());
			response.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public JobResponseWithPagination searchJobByFiltersForLoggedInCandidateV2(FilterRequestV2 filterRequest,
			Long candidateId, Integer page, Integer size) {

		JobResponseWithPagination response = new JobResponseWithPagination();

		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Exist"));

		Set<Long> appliedJobIds = jobAppliedRepository.findByCandidates(candidate).stream()
				.map(jobApplied -> jobApplied.getJob().getId()).collect(Collectors.toSet());

		try {
			Specification<com.tuespotsolutions.entity.Job> specification = JobSpecification.filterJobs(true,
					filterRequest.getTitles(), filterRequest.getExperiences(), filterRequest.getLocations());
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "modifiedOn"));

			Page<com.tuespotsolutions.entity.Job> findAll = this.jobRepository.findAll(specification, pageable);
			List<com.tuespotsolutions.entity.Job> jobList = findAll.getContent();

			List<JobResponse> jobResponses = jobList.stream()
					.filter(job -> job.isStatus() && job.getDescription() != null && !job.getDescription().isEmpty()
							&& !job.getDescription().equalsIgnoreCase("") && job.getDescription().contains("<html>"))
					.map(job -> createJobResponse(job, appliedJobIds)).collect(Collectors.toList());

			response.setContent(jobResponses);
			response.setLastPage(findAll.isLast());
			response.setPageNumber(findAll.getNumber());
			response.setPageSize(findAll.getSize());
			response.setTotalElement(findAll.getTotalElements());
			response.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return response;
	}

	@Override
	public Map<String, String> sendCandidateResumeMailToCompanyV2(ComposeMailToCompanyModel composeMailToCompany) {
		Map<String, String> resp = new HashMap<String, String>();
		Company company = this.companyRepository.findById(composeMailToCompany.getCompanyId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Company Not Found with companyId : " + composeMailToCompany.getCompanyId()));
		logger.info("sendCandidateResumeMailToCompany find company : " + company.toString());
		com.tuespotsolutions.entity.Job job = this.jobRepository
				.findByIdAndCompany(composeMailToCompany.getJobId(), company)
				.orElseThrow(() -> new ResourceNotFoundException("Job Not Found : " + composeMailToCompany.getJobId()));
		logger.info("sendCandidateResumeMailToCompany find job : " + job.toString());
		try {
			List<JobApplied> applierList = this.jobAppliedRepository.findByJob(job);

			logger.info("sendCandidateResumeMailToCompany find applierList : " + applierList.toString());

			List<String> resumeList = new ArrayList<String>();
			applierList.forEach(data -> {
				Candidate candidate = this.candidateRepository.findById(data.getCandidates().getId())
						.orElseThrow(() -> new ResourceNotFoundException("Candiate Not Found : " + data.toString()));
				resumeList.add(resumePath + candidate.getResume());
			});

			if (company.getActualEmail() == null) {
				throw new NullFieldException("Acctual Email is null");
			}

			logger.info("Mail ready to send == AcctualEmail : " + company.getActualEmail() + " === companyName : "
					+ company.getName() + " ====== Subject : " + composeMailToCompany.getSubject() + " ==== Message : "
					+ composeMailToCompany.getMessage() + " == resume list : " + resumeList.toString());

			
			int response = 0;
			if((composeMailToCompany.getSubject() != null && !composeMailToCompany.getSubject().isEmpty() && !composeMailToCompany.getSubject().equalsIgnoreCase("")) && 
				(composeMailToCompany.getMessage() != null && !composeMailToCompany.getMessage().isEmpty() && !composeMailToCompany.getMessage().equalsIgnoreCase(""))) {
				// send mail
				response = this.emailServiceImpl.sendManuallyEmailToCompanyWithResumeListAttachemt(
						(!composeMailToCompany.getActualEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualEmail().isEmpty()) ? composeMailToCompany.getActualEmail().split(",") : null,
						(!composeMailToCompany.getActualCCEamil().equalsIgnoreCase("") && !composeMailToCompany.getActualCCEamil().isEmpty()) ? composeMailToCompany.getActualCCEamil().split(",") : null,
						(!composeMailToCompany.getActualBCCEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualBCCEmail().isEmpty()) ? composeMailToCompany.getActualBCCEmail().split(",") : null,company.getName(), 
						composeMailToCompany.getSubject(), composeMailToCompany.getMessage(),
						resumeList);
			}else {
				// send mail
				emailServiceImpl.sendEmailToCompanyWithResumeListAttachemt(
						(!composeMailToCompany.getActualEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualEmail().isEmpty()) ? composeMailToCompany.getActualEmail().split(",") : null,
						(!composeMailToCompany.getActualEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualEmail().isEmpty()) ? composeMailToCompany.getActualCCEamil().split(","): null,
								(!composeMailToCompany.getActualEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualEmail().isEmpty()) ? composeMailToCompany.getActualBCCEmail().split(",") : null,
						company.getName(), resumeList, "", job.getTitle()
						);

//				publishEmailToCompanyWithResumeListAttachmentThroughKafka(composeMailToCompany, company, resumeList, job);
			}

			logger.info("Mail response : " + response);
			if (response == 1) {
				resp.put("message", "Mail has been sended successfully");
				return resp;
			} else {
				resp.put("message", "Mail has Not sended successfully. Check the Logs");
				return resp;
			}

		} catch (Exception e) {
			resp.put("message", e.getMessage());
			logger.info("Exception : " + e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return resp;
		}

	}

//	private void publishEmailToCompanyWithResumeListAttachmentThroughKafka(ComposeMailToCompanyModel composeMailToCompany, Company company, List<String> resumeList, com.tuespotsolutions.entity.Job job) {
//		try {
//			Map<String, Object> emailContent = new HashMap<>();
	//
//			// Email fields (to, cc, bcc)
//			String[] toEmails = (!composeMailToCompany.getActualEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualEmail().isEmpty())
//					? composeMailToCompany.getActualEmail().split(",") : null;
	//
//			String[] ccEmails = (!composeMailToCompany.getActualCCEamil().equalsIgnoreCase("") && !composeMailToCompany.getActualCCEamil().isEmpty())
//					? composeMailToCompany.getActualCCEamil().split(",") : null;
	//
//			String[] bccEmails = (!composeMailToCompany.getActualBCCEmail().equalsIgnoreCase("") && !composeMailToCompany.getActualBCCEmail().isEmpty())
//					? composeMailToCompany.getActualBCCEmail().split(",") : null;
	//
//			// Add data to the map for Kafka
//			emailContent.put("to", toEmails);
//			emailContent.put("cc", ccEmails);
//			emailContent.put("bcc", bccEmails);
//			emailContent.put("name", company.getName());
//			emailContent.put("resumeList", resumeList);
//			emailContent.put("jobName", job.getTitle());
	//
//			String emailContentJson = objectMapper.writeValueAsString(emailContent);
	//
//			kafkaProducerService.sendEmailList(emailContentJson);
	//
//		} catch (Exception e) {
//			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
//		}
//	}

}

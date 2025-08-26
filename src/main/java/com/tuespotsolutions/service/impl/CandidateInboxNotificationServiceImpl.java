package com.tuespotsolutions.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.repository.*;
import com.tuespotsolutions.service.KafkaProducerService;
import com.tuespotsolutions.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateInboxNotification;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyInboxNotification;
import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;
import com.tuespotsolutions.entity.InboxTimelineStatus;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.entity.JobWorkMode;
import com.tuespotsolutions.models.CandidateInboxDetailResponse;
import com.tuespotsolutions.models.CandidateInboxReponseRecieved;
import com.tuespotsolutions.models.CandidateInboxReponseShortlisted;
import com.tuespotsolutions.models.CandidateInboxResponse;
import com.tuespotsolutions.models.CandidateInboxResponseWithPagination;
import com.tuespotsolutions.models.CandidateInboxShortListNotification;
import com.tuespotsolutions.models.CandidateInboxTrashNotification;
import com.tuespotsolutions.models.CandidateInpboxAllNotification;
import com.tuespotsolutions.models.CompanyInboxNotificationAll;
import com.tuespotsolutions.models.InboxTimelineStatusResponse;
import com.tuespotsolutions.models.SendInviteByCompany;
import com.tuespotsolutions.models.SendInviteToCandidateModel;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.InboxTimelineStatusRespository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.JobWorkModeRepository;
import com.tuespotsolutions.service.CandidateInboxNotificationService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.DateUtils;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CandidateInboxNotificationServiceImpl implements CandidateInboxNotificationService {

	@Autowired
	private CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private JobAppliedRepository jobAppliedRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private JobWorkModeRepository jobWorkModeRepository;

	@Autowired
	private CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	private InboxTimelineStatusRespository inboxTimelineStatusRespository;

	@Autowired
	private InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

	@Autowired
	EmailServiceImpl emailServiceImpl;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	KafkaProducerService kafkaProducerService;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${file.get.url}")
	private String downloadResume;

	@Value("${file.get.url}")
	private String fileGetUrl;

	@Override
	public Map<String, String> sendNotificationToCandidate(Long notificationId) {
		Map<String, String> map = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository
					.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("Company Notification Not Found"));

			Candidate candidate = this.candidateRepository.findById(companyInboxNotification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(companyInboxNotification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(companyInboxNotification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxNotification candidateInboxNotification = new CandidateInboxNotification();
			candidateInboxNotification.setCandidateId(candidate.getId());
			candidateInboxNotification.setCompanyId(company.getId());
			candidateInboxNotification.setJobId(job.getId());
			candidateInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			candidateInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			candidateInboxNotification.setCreatedOn(sqlDate);
			candidateInboxNotification.setModifiedOn(sqlDate);
			candidateInboxNotification.setSelfCheck(false);
			candidateInboxNotification.setSubject(downloadResume);
			candidateInboxNotification.setMessage(downloadResume);
			this.candidateInboxNotificationRepository.save(candidateInboxNotification);

//			emailServiceImpl.sendInterviewInviteMailToCandidate(candidate.getName(), company.getInterviewLink(),
//					candidate.getEmail(), candidateInboxNotification.getSubject(),
//					candidateInboxNotification.getMessage());

			publishInterviewInviteMailToCandidateThroughKafka(candidate,company,candidateInboxNotification);

			CompanyInboxNotification companyInbox = new CompanyInboxNotification();
			companyInboxNotification.setCandidateId(candidate.getId());
			companyInboxNotification.setCreatedOn(sqlDate);
			companyInboxNotification.setJobId(job.getId());
			companyInboxNotification.setModifiedOn(sqlDate);
			companyInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			companyInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			companyInboxNotification.setCompanyId(company.getId());
			companyInboxNotification.setSelfCheck(true);
			this.companyInboxNotificationRepository.save(companyInbox);

			map.put("message", "LinkShaired SuccessFully");

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	@Override
	public List<CandidateInboxResponseWithPagination> getNotficationList(Integer page, Integer size, Long candidateId) {
		List<CandidateInboxResponseWithPagination> inboxResponseWithPaginations = new ArrayList<>();
		try {
			Pageable pageable = PageRequest.of(page, size);
			Page<CandidateInboxNotification> findByCandidateId = this.candidateInboxNotificationRepository
					.findByCandidateId(pageable, candidateId);

			List<CandidateInboxNotification> content = findByCandidateId.getContent();

			List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
			content.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {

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
					if(company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					System.err.println(job.getDescription());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					candidateInboxResponses.add(candidateInboxResponse);

				}
			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			CandidateInboxResponseWithPagination candidateInboxResponseWithPagination = new CandidateInboxResponseWithPagination();
//		candidateInboxResponseWithPagination.setCandidateInboxResponsesTrash(candidateInboxResponses);
//		candidateInboxResponseWithPagination.setLastPage(findByCandidateId.isLast());
//		candidateInboxResponseWithPagination.setPageNumber(findByCandidateId.getNumber());
//		candidateInboxResponseWithPagination.setPageSize(findByCandidateId.getSize());
//		candidateInboxResponseWithPagination.setTotalElement(findByCandidateId.getTotalElements());
//		candidateInboxResponseWithPagination.setTotalPages(findByCandidateId.getTotalPages());
//		inboxResponseWithPaginations.add(candidateInboxResponseWithPagination);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return inboxResponseWithPaginations;
	}

	@Override
	public CandidateInboxDetailResponse getCandidateInboxNotificationDetail(Long notificationId) {
		CandidateInboxDetailResponse candidateInboxDetailResponse = new CandidateInboxDetailResponse();
		try {
			CandidateInboxNotification notification = this.candidateInboxNotificationRepository.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));

			Job job = this.jobRepository.findById(notification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(notification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			Candidate candidate = this.candidateRepository.findById(notification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			candidateInboxDetailResponse.setNotificationId(notification.getId());
			candidateInboxDetailResponse.setCompanyName(company.getName());
			candidateInboxDetailResponse.setDate(notification.getCreatedOn() + "");
			candidateInboxDetailResponse.setInterviewUrl(company.getInterviewLink());
			candidateInboxDetailResponse.setJobName(job.getTitle());
			candidateInboxDetailResponse.setJobType(job.getJobType());
			candidateInboxDetailResponse.setLocation(job.getLocation());
			candidateInboxDetailResponse.setCandidateName(candidate.getName());
			candidateInboxDetailResponse.setCompanyEmail(company.getEmail());
			if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				candidateInboxDetailResponse.setCompanyLogo(fileLogoUrl);
			}else {
				candidateInboxDetailResponse.setCompanyLogo(fileGetUrl + company.getLogo());
			}
			candidateInboxDetailResponse.setCompanyMobileNumber(company.getMobileNumber());
			candidateInboxDetailResponse.setExperiece(job.getExperience());
			candidateInboxDetailResponse.setSkillSet(job.getSkills());
			candidateInboxDetailResponse.setDiscription(job.getDescription());
			candidateInboxDetailResponse.setSelfCheck(notification.isSelfCheck());
			candidateInboxDetailResponse.setSubject(notification.getSubject());
			candidateInboxDetailResponse.setMessage(notification.getMessage());
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(notification.getCreatedOn() + "");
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
					candidateInboxDetailResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					candidateInboxDetailResponse.setActiveHour(diffInHours + " hour");
				} else {
					candidateInboxDetailResponse.setActiveHour(diffInDays + " day");
				}

				if (notification.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(notification.getCurrentStatus()).get();
					candidateInboxDetailResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}

				List<InboxTimeLineStatusLogs> inboxStatusLogs = this.inboxTimeLineStatusLogsRepository
						.findByNotificationIdAndCompanyIdAndCandidateIdAndJobId(notification.getId(), company.getId(),
								candidate.getId(), job.getId());
				List<InboxTimelineStatusResponse> timeLine = new LinkedList<InboxTimelineStatusResponse>();
				System.out.println(inboxStatusLogs.toString());
				for (InboxTimeLineStatusLogs logs : inboxStatusLogs) {
//				inboxStatusLogs.forEach(logs->{
					InboxTimelineStatusResponse logsData = new InboxTimelineStatusResponse();
					logsData.setCreatedOn(logs.getCreatedOn());
					logsData.setId(logs.getId());
					logsData.setModifiedOn(logs.getModifiedOn());
					// logsData.setRole(logs.getRole());
					if (logs.getStatusId() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(logs.getStatusId()).get();
						logsData.setStatus(inboxTimelineStatus.getRole());
						if (ConstantConfiguration.CANDIDATE.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Candidate candidateData = this.candidateRepository.findById(logs.getCandidateId())
									.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
							logsData.setName(candidateData.getName());
						}

						if (ConstantConfiguration.COMPANY.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Company companyData = this.companyRepository.findById(logs.getCompanyId())
									.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));
							logsData.setName(companyData.getName());
						}
					}

					timeLine.add(logsData);

				}

				candidateInboxDetailResponse.setTimeLine(timeLine);

			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return candidateInboxDetailResponse;
	}


	@Override
	public CandidateInboxResponseWithPagination getLatestNotification(String keyword ,Long candidateId, Integer page, Integer size) {
		CandidateInboxResponseWithPagination allWithPagination = new CandidateInboxResponseWithPagination();

		try {
		Pageable pageable = PageRequest.of(page, size);
			Page<CandidateInboxNotification> latestInboxNotification;
			if ("N/A".equalsIgnoreCase(keyword)) {
				latestInboxNotification = this.candidateInboxNotificationRepository
						.getLatestInboxNotificationWithoutKeyword(candidateId, pageable);
			} else {

				latestInboxNotification = this.candidateInboxNotificationRepository
						.getLatestInboxNotificationWithKeyword(candidateId, keyword, pageable);
			}
			List<CandidateInboxNotification> content = latestInboxNotification.getContent();
			List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
			content.forEach(data -> {
				if (data.getJobId() != null) {
					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Company company = this.companyRepository.findById(data.getCompanyId())
							.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

					CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();
					candidateInboxResponse.setId(data.getId());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setExperience(job.getExperience());
					candidateInboxResponse.setCompanyName(company.getName());
					candidateInboxResponse.setJobName(job.getTitle());
					candidateInboxResponse.setLocation(job.getLocation());
					candidateInboxResponse.setSelfCheck(data.isSelfCheck());
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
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
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					candidateInboxResponses.add(candidateInboxResponse);
				}
			});

			allWithPagination.setAllNotifications(candidateInboxResponses);
			allWithPagination.setLastPage(latestInboxNotification.isLast());
			allWithPagination.setPageNumber(latestInboxNotification.getNumber());
			allWithPagination.setPageSize(latestInboxNotification.getSize());
			allWithPagination.setTotalElement(latestInboxNotification.getTotalElements());
			allWithPagination.setTotalPages(latestInboxNotification.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public List<CandidateInboxResponse> shortListCandidateNotifion(List<Long> notificationId) {
		List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			List<CandidateInboxNotification> findAllById = this.candidateInboxNotificationRepository
					.findAllById(notificationId);
			findAllById.forEach(inbox -> {
				if (inbox.getStatus().contains(ConstantConfiguration.NOTIFICATION_SHORTLISTED)) {

				} else {
					inbox.setStatus(ConstantConfiguration.NOTIFICATION_SHORTLISTED);
					inbox.setCurrentStatus(2L);
					Optional<CompanyInboxNotification> candidateNotificationId = this.companyInboxNotificationRepository
							.findByCandidateNotificationId(inbox.getCompanyNotificationId());
					candidateNotificationId.get().setStatus(ConstantConfiguration.NOTIFICATION_APPROVED);
					this.companyInboxNotificationRepository.save(candidateNotificationId.get());

					InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
					// inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
					inboxTimeLineStatusLogsForCandidate.setCandidateId(inbox.getCandidateId());
					inboxTimeLineStatusLogsForCandidate.setCompanyId(inbox.getCompanyId());
					inboxTimeLineStatusLogsForCandidate.setJobId(inbox.getJobId());
					inboxTimeLineStatusLogsForCandidate.setNotificationId(inbox.getId());
					inboxTimeLineStatusLogsForCandidate.setStatusId(2L);
					inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
					inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
					inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
				}
			});

			List<CandidateInboxNotification> saveAll = this.candidateInboxNotificationRepository.saveAll(findAllById);
			saveAll.forEach(data -> {

				Job job = this.jobRepository.findById(data.getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Company company = this.companyRepository.findById(data.getCompanyId())
						.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

				CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();
				candidateInboxResponse.setId(data.getId());

				candidateInboxResponse.setCompanyName(company.getName());
				candidateInboxResponse.setJobName(job.getTitle());
				candidateInboxResponse.setLocation(job.getLocation());

//			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
//			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//			timeStamp.setTimeZone(istTimeZone);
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

				candidateInboxResponses.add(candidateInboxResponse);
			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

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

		return candidateInboxResponses;
	}

	@Override
	public CandidateInboxResponseWithPagination getShortListCandidateNotifion(long candidateId, Integer page,
			Integer size) {
		CandidateInboxResponseWithPagination allWithPagination = new CandidateInboxResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);
			List<CandidateInboxNotification> inboxList = this.candidateInboxNotificationRepository
					.findByCandidateId(candidateId);
			List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
			inboxList.forEach(data -> {
				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_SHORTLISTED)
						|| data.getStatus().contains(ConstantConfiguration.NOTIFICATION_COMPLETED)) {
					System.out.println(data.toString());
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
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					System.err.println(job.getDescription());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}

					candidateInboxResponses.add(candidateInboxResponse);
				}
			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			PageImpl<CandidateInboxResponse> pageImplAllNotification = new PageImpl<CandidateInboxResponse>(
					candidateInboxResponses, pageable, candidateInboxResponses.size());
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
	public List<CandidateInboxResponse> trashListCandidateNotifion(List<Long> notificationId) {
		List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
		try {

			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);

			List<CandidateInboxNotification> findAllById = this.candidateInboxNotificationRepository
					.findAllById(notificationId);
			findAllById.forEach(inbox -> {
				if (inbox.getStatus().contains(ConstantConfiguration.NOTIFICATION_TRASH)) {

				} else {
					inbox.setStatus(ConstantConfiguration.NOTIFICATION_TRASH);
					inbox.setCurrentStatus(4L);
					Optional<CompanyInboxNotification> candidateNotificationId = this.companyInboxNotificationRepository
							.findByCandidateNotificationId(inbox.getCompanyNotificationId());
					candidateNotificationId.get().setStatus(ConstantConfiguration.NOTIFICATION_REJECTED);
					this.companyInboxNotificationRepository.save(candidateNotificationId.get());

					InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
					// inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
					inboxTimeLineStatusLogsForCandidate.setCandidateId(inbox.getCandidateId());
					inboxTimeLineStatusLogsForCandidate.setCompanyId(inbox.getCompanyId());
					inboxTimeLineStatusLogsForCandidate.setJobId(inbox.getJobId());
					inboxTimeLineStatusLogsForCandidate.setNotificationId(inbox.getId());
					inboxTimeLineStatusLogsForCandidate.setStatusId(4L);
					inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
					inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
					inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);

				}
			});
			List<CandidateInboxNotification> saveAll = this.candidateInboxNotificationRepository.saveAll(findAllById);
			saveAll.forEach(data -> {

				Job job = this.jobRepository.findById(data.getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Company company = this.companyRepository.findById(data.getCompanyId())
						.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

				CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();
				candidateInboxResponse.setId(data.getId());

				candidateInboxResponse.setCompanyName(company.getName());
				candidateInboxResponse.setJobName(job.getTitle());
				candidateInboxResponse.setLocation(job.getLocation());

//			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
//			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				// timeStamp.setTimeZone(istTimeZone);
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

				candidateInboxResponses.add(candidateInboxResponse);
			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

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
		return candidateInboxResponses;
	}

	@Override
	public CandidateInboxResponseWithPagination getTrashListCandidateNotifion(Long candidateId, Integer page,
			Integer size) {
		CandidateInboxResponseWithPagination allWithPagination = new CandidateInboxResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);

			List<CandidateInboxNotification> inboxList = this.candidateInboxNotificationRepository
					.findByCandidateId(candidateId);
			List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
			inboxList.forEach(data -> {

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_TRASH)) {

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
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					System.err.println(job.getDescription());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					candidateInboxResponses.add(candidateInboxResponse);
				}
			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			PageImpl<CandidateInboxResponse> pageImplAllNotification = new PageImpl<CandidateInboxResponse>(
					candidateInboxResponses, pageable, candidateInboxResponses.size());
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
	public void changeStatusUnseenToSeen(Long notificationId) {
		try {
			CandidateInboxNotification notification = this.candidateInboxNotificationRepository.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));
			notification.setStatusSeen(ConstantConfiguration.NOTIFICATION_SEEN);
			this.candidateInboxNotificationRepository.save(notification);
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public CandidateInboxResponse getNotificationByCandidateIdAndCompanyIdAndJobId(Long candidateId, Long companyId,
			Long jobId) {
		CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();
		try {
			Optional<CandidateInboxNotification> data = this.candidateInboxNotificationRepository
					.findByCandidateIdAndCompanyIdAndJobId(candidateId, companyId, jobId);
			// .orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));

			if (data.isPresent()) {
				Job job = this.jobRepository.findById(data.get().getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Company company = this.companyRepository.findById(data.get().getCompanyId())
						.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.get().getCreatedOn() + "");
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
				candidateInboxResponse.setId(data.get().getId());
				if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
					candidateInboxResponse.setCompanyLogo(fileLogoUrl);
				}else {
					candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
				}
				candidateInboxResponse.setExperience(job.getExperience());
				System.err.println(job.getDescription());
				candidateInboxResponse.setSelfCheck(data.get().isSelfCheck());
				candidateInboxResponse.setDescription(job.getDescription());
				candidateInboxResponse.setMessage(data.get().getMessage());
				candidateInboxResponse.setSubject(data.get().getSubject());
				candidateInboxResponse.setStatus(data.get().getStatus());
				candidateInboxResponse.setStatusSeen(data.get().getStatusSeen());
				if (data.get().getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(data.get().getCurrentStatus()).get();
					candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}

			}
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateInboxResponse;
	}

	@Override
	public void deleteNotificationByCandidateIdAndCompanyIdAndJobId(Long candidateId, Long companyId, Long jobId) {
		try {

			Optional<CandidateInboxNotification> data = this.candidateInboxNotificationRepository
					.findByCandidateIdAndCompanyIdAndJobId(candidateId, companyId, jobId);
			// .orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));

			Optional<CompanyInboxNotification> companyInbox = this.companyInboxNotificationRepository
					.findByCandidateIdAndJobIdAndCompanyId(candidateId, jobId, companyId);

			if (data.isPresent()) {
				Candidate candidate = this.candidateRepository.findById(data.get().getCandidateId())
						.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

//				emailServiceImpl.sendInterviewUnscheduleMailToCandidate(candidate.getName(), candidate.getEmail());

				publishInterviewUnScheduleMailToCandidateThroughKafka(candidate);
				this.candidateInboxNotificationRepository.delete(data.get());
				this.companyInboxNotificationRepository.delete(companyInbox.get());
			}

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	private void publishInterviewUnScheduleMailToCandidateThroughKafka(Candidate candidate)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("name",candidate.getName());
			emailContent.put("email", candidate.getEmail());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.CANDIDATE_INTERVIEW_UNSCHEDULE_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	@Override
	public Map<String, String> sendNotificationToSearchedPeople(long candidateId, long companyId) {
		Map<String, String> map = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());
			Candidate candidate = this.candidateRepository.findById(candidateId)
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
			Company company = this.companyRepository.findById(companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxNotification candidateInboxNotification = new CandidateInboxNotification();
			candidateInboxNotification.setCandidateId(candidate.getId());
			candidateInboxNotification.setCompanyId(company.getId());
			candidateInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			candidateInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			candidateInboxNotification.setCreatedOn(sqlDate);
			candidateInboxNotification.setModifiedOn(sqlDate);

			this.candidateInboxNotificationRepository.save(candidateInboxNotification);
			map.put("message", "LinkShaired SuccessFully");

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	@Override
	public CandidateInboxResponseWithPagination getNotficationListwithPagination(Integer page, Integer size,
			Long candidateId) {
		CandidateInboxResponseWithPagination candidateInboxResponseWithPagination = new CandidateInboxResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size);
			List<CandidateInboxResponse> candidateInboxResponses = new ArrayList<CandidateInboxResponse>();
			List<CandidateInboxReponseShortlisted> candidateInboxReponseShortlisteds = new ArrayList<CandidateInboxReponseShortlisted>();
			List<CandidateInboxReponseRecieved> candidateInboxReponseReceived = new ArrayList<>();
			List<CandidateInboxNotification> findByCandidateId = this.candidateInboxNotificationRepository
					.findByCandidateId(candidateId);

			findByCandidateId.forEach(data -> {
				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_TRASH)) {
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
					if (company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					System.err.println(job.getDescription());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());
					if (data.getCurrentStatus() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(data.getCurrentStatus()).get();
						candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
					}
					candidateInboxResponses.add(candidateInboxResponse);

				}

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_SHORTLISTED)) {
					System.out.println(data.toString());
					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

					Company company = this.companyRepository.findById(data.getCompanyId())
							.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

					CandidateInboxReponseShortlisted candidateInboxResponse = new CandidateInboxReponseShortlisted();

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
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());

					candidateInboxReponseShortlisteds.add(candidateInboxResponse);
				}

				if (data.getStatus().contains(ConstantConfiguration.NOTIFICATION_RECIVED)) {
					Job job = this.jobRepository.findById(data.getJobId())
							.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));
					Company company = this.companyRepository.findById(data.getCompanyId())
							.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));
					CandidateInboxReponseRecieved candidateInboxResponse = new CandidateInboxReponseRecieved();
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
					if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
						candidateInboxResponse.setCompanyLogo(fileLogoUrl);
					}else {
						candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
					}
					candidateInboxResponse.setExperience(job.getExperience());
					System.err.println(job.getDescription());
					candidateInboxResponse.setDescription(job.getDescription());
					candidateInboxResponse.setStatus(data.getStatus());
					candidateInboxResponse.setStatusSeen(data.getStatusSeen());

					candidateInboxReponseReceived.add(candidateInboxResponse);

				}

			});

			Collections.sort(candidateInboxResponses, new Comparator<CandidateInboxResponse>() {

				@Override
				public int compare(CandidateInboxResponse o1, CandidateInboxResponse o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			Collections.sort(candidateInboxReponseShortlisteds, new Comparator<CandidateInboxReponseShortlisted>() {

				@Override
				public int compare(CandidateInboxReponseShortlisted o1, CandidateInboxReponseShortlisted o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			Collections.sort(candidateInboxReponseReceived, new Comparator<CandidateInboxReponseRecieved>() {

				@Override
				public int compare(CandidateInboxReponseRecieved o1, CandidateInboxReponseRecieved o2) {

					if (o1.getId() < o2.getId()) {
						return 1;
					} else if (o1.getId() == o2.getId()) {
						return 0;
					} else {
						return -1;
					}

				}

			});

			PageImpl<CandidateInboxResponse> pageImpl = new PageImpl<CandidateInboxResponse>(candidateInboxResponses,
					pageable, 10L);
			CandidateInboxTrashNotification candidateInboxTrashNotification = new CandidateInboxTrashNotification();
			candidateInboxTrashNotification.setCandidateInboxResponsesTrash(pageImpl.getContent());
			candidateInboxTrashNotification.setLastPage(pageImpl.isLast());
			candidateInboxTrashNotification.setPageNumber(pageImpl.getNumber());
			candidateInboxTrashNotification.setPageSize(pageImpl.getSize());
			candidateInboxTrashNotification.setTotalElement(pageImpl.getTotalElements());
			candidateInboxTrashNotification.setTotalPages(pageImpl.getTotalPages());

			CandidateInpboxAllNotification candidateInpboxAllNotification = new CandidateInpboxAllNotification();
			PageImpl<CandidateInboxReponseRecieved> pageImplAll = new PageImpl<CandidateInboxReponseRecieved>(
					candidateInboxReponseReceived, pageable, 10L);
			candidateInpboxAllNotification.setCandidateInboxReponseReceived(pageImplAll.getContent());
			candidateInpboxAllNotification.setLastPage(pageImplAll.isLast());
			candidateInpboxAllNotification.setPageNumber(pageImplAll.getNumber());
			candidateInpboxAllNotification.setPageSize(pageImplAll.getSize());
			candidateInpboxAllNotification.setTotalElement(pageImplAll.getTotalElements());
			candidateInpboxAllNotification.setTotalPages(pageImplAll.getTotalPages());

			CandidateInboxShortListNotification candidateInboxShortListNotification = new CandidateInboxShortListNotification();
			PageImpl<CandidateInboxReponseShortlisted> pageImpl2 = new PageImpl<CandidateInboxReponseShortlisted>(
					candidateInboxReponseShortlisteds, pageable, 10L);
			candidateInboxShortListNotification.setCandidateInboxReponseShortlisteds(pageImpl2.getContent());
			candidateInboxShortListNotification.setLastPage(pageImpl2.isLast());
			candidateInboxShortListNotification.setPageNumber(pageImpl2.getNumber());
			candidateInboxShortListNotification.setPageSize(pageImpl2.getSize());
			candidateInboxShortListNotification.setTotalElement(pageImpl2.getTotalElements());
			candidateInboxShortListNotification.setTotalPages(pageImpl2.getTotalPages());

//		candidateInboxResponseWithPagination.setCandidateInboxShortListNotification(candidateInboxShortListNotification);
//		candidateInboxResponseWithPagination.setCandidateInboxTrashNotification(candidateInboxTrashNotification);
//		candidateInboxResponseWithPagination.setCandidateInpboxAllNotification(candidateInpboxAllNotification);

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateInboxResponseWithPagination;
	}

	@Override
	public Map<String, String> sendNotificationToCandidateFromSearchedPeople(Long comanyId, Long candidateId,
			Long jobId) {
		Map<String, String> map = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			Candidate candidate = this.candidateRepository.findById(candidateId)
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(jobId)
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(comanyId)
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxNotification candidateInboxNotification = new CandidateInboxNotification();
			candidateInboxNotification.setCandidateId(candidate.getId());
			candidateInboxNotification.setCompanyId(company.getId());
			candidateInboxNotification.setJobId(job.getId());
			candidateInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			candidateInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			candidateInboxNotification.setCreatedOn(sqlDate);
			candidateInboxNotification.setModifiedOn(sqlDate);
			candidateInboxNotification.setSelfCheck(false);
			this.candidateInboxNotificationRepository.save(candidateInboxNotification);
//
//		emailServiceImpl.sendInterviewInviteMailToCandidate(candidate.getName(), company.getInterviewLink(),
//				candidate.getEmail());

			CompanyInboxNotification companyInbox = new CompanyInboxNotification();
			companyInbox.setCandidateId(candidate.getId());
			companyInbox.setCreatedOn(sqlDate);
			companyInbox.setJobId(job.getId());
			companyInbox.setModifiedOn(sqlDate);
			companyInbox.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			companyInbox.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			companyInbox.setCompanyId(company.getId());
			companyInbox.setSelfCheck(true);
			this.companyInboxNotificationRepository.save(companyInbox);
			map.put("message", "LinkShaired SuccessFully");
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	public Map<String, String> ShowMessageNotificationByCandidate(
			CandidateInboxNotification candidateInboxNotification) {

		Map<String, String> map = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			Candidate candidate = this.candidateRepository.findById(candidateInboxNotification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(candidateInboxNotification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(candidateInboxNotification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxNotification candidateInboxNotification1 = new CandidateInboxNotification();
			candidateInboxNotification1.setCandidateId(candidate.getId());
			candidateInboxNotification1.setCompanyId(company.getId());
			candidateInboxNotification1.setJobId(job.getId());
			candidateInboxNotification1.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			candidateInboxNotification1.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			candidateInboxNotification1.setCreatedOn(sqlDate);
			candidateInboxNotification1.setModifiedOn(sqlDate);
			candidateInboxNotification1.setSelfCheck(false);
			candidateInboxNotification1.setMessage(candidateInboxNotification.getMessage());
			candidateInboxNotification1.setSubject(candidateInboxNotification.getSubject());
			CandidateInboxNotification save = this.candidateInboxNotificationRepository
					.save(candidateInboxNotification1);

//			emailServiceImpl.sendInterviewInviteMailToCandidate(candidate.getName(), company.getInterviewLink(),
//					candidate.getEmail(), candidateInboxNotification.getSubject(),
//					candidateInboxNotification.getMessage());

			publishInterviewInviteMailToCandidateThroughKafka(candidate, company, candidateInboxNotification);


			CompanyInboxNotification companyInbox = new CompanyInboxNotification();
			companyInbox.setCandidateId(candidate.getId());
			companyInbox.setCreatedOn(sqlDate);
			companyInbox.setJobId(job.getId());
			companyInbox.setModifiedOn(sqlDate);
			companyInbox.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			companyInbox.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			companyInbox.setCompanyId(company.getId());
			companyInbox.setSelfCheck(true);
			companyInbox.setCandidateNotificationId(save.getId());
			CompanyInboxNotification companyInboxNotification = this.companyInboxNotificationRepository
					.save(companyInbox);
			save.setCompanyNotificationId(companyInboxNotification.getId());

			CandidateInboxNotification save2 = this.candidateInboxNotificationRepository.save(save);

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
//			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(candidate.getId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(company.getId());
			inboxTimeLineStatusLogsForCandidate.setJobId(job.getId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(save2.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(15L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setRemarks("");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);

			map.put("message", "LinkShared SuccessFully");

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;

	}

	 private void publishInterviewInviteMailToCandidateThroughKafka(Candidate candidate, Company company, CandidateInboxNotification candidateInboxNotification)
	{
		try {
			Map<String, String> emailContent = new HashMap<String, String>();
			emailContent.put("name", candidate.getName());
			emailContent.put("interviewLink", company.getInterviewLink());
			emailContent.put("email", candidate.getEmail());
			emailContent.put("subject", candidateInboxNotification.getSubject());
			emailContent.put("message", candidateInboxNotification.getMessage());
			emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.CANDIDATE_INTERVIEW_INVITE_EMAIL.name());
			String otpEmailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(otpEmailJson);
		}catch (Exception e){
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public List<InboxTimelineStatusResponse> getInboxStatusList() {
		List<InboxTimelineStatus> findByRole = this.inboxTimelineStatusRespository
				.findByRole(ConstantConfiguration.CANDIDATE);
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
	public CandidateInboxResponseWithPagination getNotificationListWithCurrentStatus(long candidateId, Integer page,
			Integer size) {

		CandidateInboxResponseWithPagination allWithPagination = new CandidateInboxResponseWithPagination();
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

			Page<CandidateInboxNotification> notificationAllList = this.candidateInboxNotificationRepository
					.findByCandidateId(candidateId, pageable);
			List<CandidateInboxNotification> content = notificationAllList.getContent();
			List<CandidateInboxResponse> candidateInboxResponses = new LinkedList<CandidateInboxResponse>();
			content.forEach(data -> {

				Job job = this.jobRepository.findById(data.getJobId())
						.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

				Company company = this.companyRepository.findById(data.getCompanyId())
						.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

				CandidateInboxResponse candidateInboxResponse = new CandidateInboxResponse();
				candidateInboxResponse.setApproved(data.getApproved());
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(job.getCreateOn());
					Date date = new Date();
					String format = timeStamp.format(date);
					Date parse = timeStamp.parse(format);
					long createdTime = createdOn.getTime();
					long nowTime = parse.getTime();
					long activeHours = nowTime - createdTime;

//					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
//					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
//					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
//					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
//					if (diffInHours < 1) {
//						candidateInboxResponse.setActiveHour(diffInMinutes + " mins");
//					} else if (diffInHours >= 1 && diffInHours < 24) {
//						candidateInboxResponse.setActiveHour(diffInHours + " hour");
//					} else {
//						candidateInboxResponse.setActiveHour(diffInDays + " day");
//					}

					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
					if (diffInHours < 1) {
						candidateInboxResponse.setActiveHour(diffInMinutes + " minuts");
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
				if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
					candidateInboxResponse.setCompanyLogo(fileLogoUrl);
				}else {
					candidateInboxResponse.setCompanyLogo(fileGetUrl + company.getLogo());
				}
				candidateInboxResponse.setExperience(job.getExperience());
				System.err.println(job.getDescription());
				candidateInboxResponse.setDescription(job.getDescription());
				candidateInboxResponse.setStatus(data.getStatus());
				candidateInboxResponse.setStatusSeen(data.getStatusSeen());
				if (data.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(data.getCurrentStatus()).get();
					candidateInboxResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}
				candidateInboxResponses.add(candidateInboxResponse);
			});

			allWithPagination.setAllNotifications(candidateInboxResponses);
			allWithPagination.setLastPage(notificationAllList.isLast());
			allWithPagination.setPageNumber(notificationAllList.getNumber());
			allWithPagination.setPageSize(notificationAllList.getSize());
			allWithPagination.setTotalElement(notificationAllList.getTotalElements());
			allWithPagination.setTotalPages(notificationAllList.getTotalPages());
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return allWithPagination;
	}

	@Override
	public Map<String, String> accepteNotication(Long notificationId) {
		Map<String, String> response = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CandidateInboxNotification notifications = this.candidateInboxNotificationRepository
					.findById(notificationId).orElseThrow(
							() -> new ResourceNotFoundException("Notification not found with id : " + notificationId));
			notifications.setCurrentStatus(6L);
			notifications.setModifiedOn(sqlDate);
			notifications.setApproved("Approved");
			notifications.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			CompanyInboxNotification companyInbox = this.companyInboxNotificationRepository.findById(notificationId)
					.orElseThrow(
							() -> new ResourceNotFoundException("Notification not found with id : " + notificationId));
			companyInbox.setCurrentStatus(6L);
			companyInbox.setModifiedOn(sqlDate);
			companyInbox.setApproved("Approved");
			companyInbox.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			this.companyInboxNotificationRepository.save(companyInbox);

			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifications.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifications.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifications.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifications.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(6L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
			CandidateInboxNotification save = this.candidateInboxNotificationRepository.save(notifications);
			if (save.getCurrentStatus() == 6L) {
				response.put("message", "Notification Approved");
			} else {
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
	public Map<String, String> rejectNotication(Long notificationId) {
		Map<String, String> response = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());
			CandidateInboxNotification notifications = this.candidateInboxNotificationRepository
					.findById(notificationId).orElseThrow(
							() -> new ResourceNotFoundException("Notification not found with id : " + notificationId));
			notifications.setCurrentStatus(7L);
			notifications.setModifiedOn(sqlDate);
			notifications.setApproved("Rejected");
			notifications.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);

			CompanyInboxNotification companyInbox = this.companyInboxNotificationRepository.findById(notificationId)
					.orElseThrow(
							() -> new ResourceNotFoundException("Notification not found with id : " + notificationId));
			companyInbox.setCurrentStatus(7L);
			companyInbox.setModifiedOn(sqlDate);
			companyInbox.setApproved("Rejected");
			companyInbox.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			this.companyInboxNotificationRepository.save(companyInbox);
			InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
			inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.CANDIDATE);
			inboxTimeLineStatusLogsForCandidate.setCandidateId(notifications.getCandidateId());
			inboxTimeLineStatusLogsForCandidate.setCompanyId(notifications.getCompanyId());
			inboxTimeLineStatusLogsForCandidate.setJobId(notifications.getJobId());
			inboxTimeLineStatusLogsForCandidate.setNotificationId(notifications.getId());
			inboxTimeLineStatusLogsForCandidate.setStatusId(7L);
			inboxTimeLineStatusLogsForCandidate.setCreatedOn(utilDate + "");
			inboxTimeLineStatusLogsForCandidate.setModifiedOn(utilDate + "");
			inboxTimeLineStatusLogsRepository.save(inboxTimeLineStatusLogsForCandidate);
			CandidateInboxNotification save = this.candidateInboxNotificationRepository.save(notifications);
			Candidate candidate = this.candidateRepository.findById(notifications.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Candidate not found with id : " + notifications.getCandidateId()));
			Job job = this.jobRepository.findById(notifications.getJobId()).orElseThrow(
					() -> new ResourceNotFoundException("Job not found with id : " + notifications.getJobId()));
			JobApplied appliedJob = this.jobAppliedRepository
					.findByJobAndCandidatesAndCompanyIdAndCurrentStatus(job, candidate, notifications.getCompanyId(),
							"Applied")
					.orElseThrow(() -> new ResourceNotFoundException("Applied Job not found with id"));
			appliedJob.setCurrentStatus("Rejected By Candidate");
			appliedJob.setModifiedOn(utilDate);
			this.jobAppliedRepository.save(appliedJob);
			if (save.getCurrentStatus() == 7L) {
				response.put("message", "Notification Rejected");
			} else {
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
	public CandidateInboxDetailResponse getCandidateInboxNotificationDetailWithTimelineLogs(Long notificationId) {
		CandidateInboxDetailResponse candidateInboxDetailResponse = new CandidateInboxDetailResponse();
		try {
			CandidateInboxNotification notification = this.candidateInboxNotificationRepository.findById(notificationId)
					.orElseThrow(() -> new ResourceNotFoundException("Notification Not Found"));

			Job job = this.jobRepository.findById(notification.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(notification.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			Candidate candidate = this.candidateRepository.findById(notification.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Optional<JobApplied> appliedJobDetail = this.jobAppliedRepository
					.findByCompanyIdAndCandidatesAndJob(company.getId(), candidate, job);

			if (appliedJobDetail.isPresent()) {
				JobApplied jobApplied = appliedJobDetail.get();
				candidateInboxDetailResponse.setMeetingBetween(jobApplied.getMeetingBetween() != null ? jobApplied.getMeetingBetween() : "N/A");
				candidateInboxDetailResponse.setMeetingLink(jobApplied.getMeetingLink() != null ? jobApplied.getMeetingLink() : "N/A");
				candidateInboxDetailResponse.setStartTime(jobApplied.getStartTime() != null ? jobApplied.getStartTime() : "N/A");
				candidateInboxDetailResponse.setEndTime(jobApplied.getEndTime() != null ? jobApplied.getEndTime() : "N/A");
			}

			candidateInboxDetailResponse.setApproved(notification.getApproved());
			candidateInboxDetailResponse.setNotificationId(notification.getId());
			candidateInboxDetailResponse.setCompanyName(company.getName());
			candidateInboxDetailResponse.setDate(notification.getCreatedOn() + "");
			candidateInboxDetailResponse.setInterviewUrl(company.getInterviewLink());
			candidateInboxDetailResponse.setJobName(job.getTitle());
			candidateInboxDetailResponse.setJobType(job.getJobType());
			candidateInboxDetailResponse.setLocation(job.getLocation());
			candidateInboxDetailResponse.setCandidateName(candidate.getName());
			candidateInboxDetailResponse.setCompanyEmail(company.getEmail());
			if (company.getStorage() != null && company.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3(company.getLogo());
				candidateInboxDetailResponse.setCompanyLogo(fileLogoUrl);
			}else {
				candidateInboxDetailResponse.setCompanyLogo(fileGetUrl + company.getLogo());
			}
			candidateInboxDetailResponse.setCompanyMobileNumber(company.getMobileNumber());
			candidateInboxDetailResponse.setExperiece(job.getExperience());
			candidateInboxDetailResponse.setSkillSet(job.getSkills());
			candidateInboxDetailResponse.setDiscription(job.getDescription());
			candidateInboxDetailResponse.setSelfCheck(notification.isSelfCheck());
			candidateInboxDetailResponse.setSubject(notification.getSubject());
			candidateInboxDetailResponse.setMessage(notification.getMessage());
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			try {
				Date createdOn = timeStamp.parse(notification.getCreatedOn() + "");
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
					candidateInboxDetailResponse.setActiveHour(diffInMinutes + " mins");
				} else if (diffInHours >= 1 && diffInHours < 24) {
					candidateInboxDetailResponse.setActiveHour(diffInHours + " hour");
				} else {
					candidateInboxDetailResponse.setActiveHour(diffInDays + " day");
				}

				if (notification.getCurrentStatus() != null) {
					InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
							.findById(notification.getCurrentStatus()).get();
					candidateInboxDetailResponse.setCurrentStatus(inboxTimelineStatus.getRole());
				}

				List<InboxTimeLineStatusLogs> inboxStatusLogs = this.inboxTimeLineStatusLogsRepository
						.findByCompanyIdAndCandidateIdAndJobId(company.getId(), candidate.getId(), job.getId(),
								Sort.by(Sort.Direction.DESC, "id"));
				List<InboxTimelineStatusResponse> timeLine = new LinkedList<InboxTimelineStatusResponse>();
				System.out.println(inboxStatusLogs.toString());
				for (InboxTimeLineStatusLogs logs : inboxStatusLogs) {
//				inboxStatusLogs.forEach(logs->{
					InboxTimelineStatusResponse logsData = new InboxTimelineStatusResponse();
					logsData.setCreatedOn(logs.getCreatedOn());
					logsData.setId(logs.getId());
					logsData.setModifiedOn(logs.getModifiedOn());

					if (logs.getStatusId() != null) {
						InboxTimelineStatus inboxTimelineStatus = this.inboxTimelineStatusRespository
								.findById(logs.getStatusId()).get();
						logsData.setStatus(inboxTimelineStatus.getRole());
						logsData.setRole(inboxTimelineStatus.getStatus());
						if (ConstantConfiguration.CANDIDATE.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Candidate candidateData = this.candidateRepository.findById(logs.getCandidateId())
									.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
							logsData.setName(candidateData.getName());
						}

						if (ConstantConfiguration.COMPANY.equalsIgnoreCase(inboxTimelineStatus.getStatus())) {
							Company companyData = this.companyRepository.findById(logs.getCompanyId())
									.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));
							logsData.setName(companyData.getName());
						}
					}

					timeLine.add(logsData);

				}

				candidateInboxDetailResponse.setTimeLine(timeLine);

			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return candidateInboxDetailResponse;
	}

	@Override
	public Map<String, String> sentInviteByCompany(SendInviteToCandidateModel invite) {
		Map<String, String> resp = new LinkedHashMap<String, String>();
		try {

			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			CompanyInboxNotification companyNotitcation = this.companyInboxNotificationRepository
					.findById(invite.getNotiticationId()).orElseThrow(() -> new ResourceNotFoundException(
							"Notification Not Found with id : " + invite.getNotiticationId()));
			CandidateInboxNotification candidateNotitication = this.candidateInboxNotificationRepository
					.findById(companyNotitcation.getCandidateNotificationId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Notification Not Found with id : " + invite.getNotiticationId()));
			Job job = this.jobRepository.findById(candidateNotitication.getJobId()).orElseThrow(
					() -> new ResourceNotFoundException("Job Not Found with id : " + candidateNotitication.getJobId()));

			Candidate candidate = this.candidateRepository.findById(candidateNotitication.getCandidateId()).get();

			if (candidateNotitication.getCurrentStatus() != null) {
				candidateNotitication.setCurrentStatus(5L);
				candidateNotitication.setSubject(invite.getSubject());
				candidateNotitication.setMessage(invite.getMessage());
				candidateNotitication.setCreatedOn(sqlDate);
				candidateNotitication.setModifiedOn(sqlDate);
				candidateNotitication.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
				this.candidateInboxNotificationRepository.save(candidateNotitication);

				companyNotitcation.setCurrentStatus(15L);
				companyNotitcation.setCreatedOn(sqlDate);
				companyNotitcation.setModifiedOn(sqlDate);
				companyNotitcation.setSubject(invite.getSubject());
				companyNotitcation.setMessage(invite.getMessage());
				companyNotitcation.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
				this.companyInboxNotificationRepository.save(companyNotitcation);

//				emailServiceImpl.sendInviteMailToCandidate(candidate.getEmail(), invite.getSubject(),
//						invite.getMessage());

				publishInviteMailToCandidate(candidate, invite);

				InboxTimeLineStatusLogs inboxTimeLineStatusLogsForCandidate = new InboxTimeLineStatusLogs();
				inboxTimeLineStatusLogsForCandidate.setRole(ConstantConfiguration.COMPANY);
				inboxTimeLineStatusLogsForCandidate.setCandidateId(candidateNotitication.getCandidateId());
				inboxTimeLineStatusLogsForCandidate.setCompanyId(candidateNotitication.getCompanyId());
				inboxTimeLineStatusLogsForCandidate.setJobId(candidateNotitication.getJobId());
				inboxTimeLineStatusLogsForCandidate.setNotificationId(candidateNotitication.getId());
				inboxTimeLineStatusLogsForCandidate.setStatusId(15L);
				inboxTimeLineStatusLogsForCandidate
						.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate() + "");
				inboxTimeLineStatusLogsForCandidate
						.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate() + "");
				InboxTimeLineStatusLogs save = inboxTimeLineStatusLogsRepository
						.save(inboxTimeLineStatusLogsForCandidate);

				if (save.getStatusId() == 15L) {
					resp.put("message", "Invite Sended");
				} else {
					resp.put("message", "Invite Not Sended");
				}
			}
		} catch (Exception e) {
			resp.put("message", e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			return resp;
		}
		return resp;
	}

	private void publishInviteMailToCandidate(Candidate candidate, SendInviteToCandidateModel  invite)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("email", candidate.getEmail());
			emailContent.put("name", candidate.getName());
			emailContent.put("subject", invite.getSubject());
			emailContent.put("message", invite.getMessage());
			emailContent.put("emailFlag",ConstantConfiguration.EmailTemplateEnum.CANDIDATE_INTERVIEW_INVITE_EMAIL.name());
			String emailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(emailJson);
		}catch(Exception e)
		{
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public Map<String, String> sendInviteByCompany(SendInviteByCompany sendInviteByCompany) {
		Map<String, String> map = new HashMap<String, String>();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());

			Candidate candidate = this.candidateRepository.findById(sendInviteByCompany.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));

			Job job = this.jobRepository.findById(sendInviteByCompany.getJobId())
					.orElseThrow(() -> new ResourceNotFoundException("Job Not Found"));

			Company company = this.companyRepository.findById(sendInviteByCompany.getCompanyId())
					.orElseThrow(() -> new ResourceNotFoundException("Company Not Found"));

			CandidateInboxNotification candidateInboxNotification = new CandidateInboxNotification();
			candidateInboxNotification.setCandidateId(candidate.getId());
			candidateInboxNotification.setCompanyId(company.getId());
			candidateInboxNotification.setJobId(job.getId());
			candidateInboxNotification.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			candidateInboxNotification.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			candidateInboxNotification.setCreatedOn(sqlDate);
			candidateInboxNotification.setModifiedOn(sqlDate);
			candidateInboxNotification.setSelfCheck(true);

			candidateInboxNotification.setMessage(sendInviteByCompany.getMessage());
			candidateInboxNotification.setSubject(sendInviteByCompany.getSubject());

			CompanyInboxNotification companyInbox = new CompanyInboxNotification();
			companyInbox.setCandidateId(candidate.getId());
			companyInbox.setCreatedOn(sqlDate);
			companyInbox.setJobId(job.getId());
			companyInbox.setModifiedOn(sqlDate);
			companyInbox.setStatus(ConstantConfiguration.NOTIFICATION_RECIVED);
			companyInbox.setStatusSeen(ConstantConfiguration.NOTIFICATION_UNSEEN);
			companyInbox.setCompanyId(company.getId());
			companyInbox.setSelfCheck(true);
			companyInbox.setMessage(sendInviteByCompany.getMessage());
			companyInbox.setSubject(sendInviteByCompany.getSubject());

			CompanyInboxNotification save = this.companyInboxNotificationRepository.save(companyInbox);
			candidateInboxNotification.setCompanyNotificationId(save.getId());
			CandidateInboxNotification save2 = this.candidateInboxNotificationRepository
					.save(candidateInboxNotification);
			save.setCandidateNotificationId(save2.getId());
			this.companyInboxNotificationRepository.save(save);

//			emailServiceImpl.sendInviteMailToCandidate(candidate.getEmail(), sendInviteByCompany.getSubject(),
//					sendInviteByCompany.getMessage());

			publishInviteMailToCandidate(candidate, sendInviteByCompany);

			map.put("message", "Candiate Invite Sended Successfully");
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return map;
	}

	private void publishInviteMailToCandidate(Candidate candidate, SendInviteByCompany  sendInviteByCompany)
	{
		try{
			Map<String, String> emailContent = new HashMap<>();
			emailContent.put("email", candidate.getEmail());
			emailContent.put("subject", sendInviteByCompany.getSubject());
			emailContent.put("message", sendInviteByCompany.getMessage());
			emailContent.put("emailFlag",ConstantConfiguration.EmailTemplateEnum.CANDIDATE_INTERVIEW_REMINDER_EMAIL.name());
			String emailJson = objectMapper.writeValueAsString(emailContent);
			kafkaProducerService.sendEmailList(emailJson);
		}catch(Exception e)
		{
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

}

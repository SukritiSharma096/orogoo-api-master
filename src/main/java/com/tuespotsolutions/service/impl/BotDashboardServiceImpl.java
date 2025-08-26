package com.tuespotsolutions.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.models.*;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.specifications.JobSpecification;
import com.tuespotsolutions.util.FileUploadS3;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.service.BotDashboardService;

@Service
public class BotDashboardServiceImpl implements BotDashboardService {

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${file.get.url}")
	private String downloadResume;

	@Value("${file.get.url}")
	private String jobLogoUrl;

	@Value("${file.resume.for.mail.to.company}")
	private String resumePath;

	@Override
	public BotDashboardJobCount getBotJobCount() {

		Long indeedJobCount = this.jobRepository.countByBotName("Indeed");
		Integer indeedTodayJobCount = this.jobRepository.getTodayJobCountByBotName("Indeed");

		Long naukriJobCount = this.jobRepository.countByBotName("Naukri");
		Integer naukriTodayJobCount = this.jobRepository.getTodayJobCountByBotName("Naukri");

		Long googleJobCount = this.jobRepository.countByBotName("Google");
		Integer googleTodayJobCount = this.jobRepository.getTodayJobCountByBotName("Google");

		Long linkedInJobCount = this.jobRepository.countByBotName("LinkedIn");
		Integer linkedInTodayJobCount = this.jobRepository.getTodayJobCountByBotName("LinkedIn");

		return BotDashboardJobCount.builder().indeedTodayJobCount(indeedTodayJobCount)
				.indeedTotalJobCount(indeedJobCount).naukriTodayJobCount(naukriTodayJobCount)
				.naukriTotalJobCount(naukriJobCount).googleTodayJobCount(googleTodayJobCount)
				.googleTotalJobCount(googleJobCount).linkedInTodayJobCount(linkedInTodayJobCount)
				.linkedInTotalJobCount(linkedInJobCount).build();
	}
	@Override
	public JobResponseWithDuplicateCountWithPagingnation getJobList( String keyword,int pageNumber, int pageSize, String botName,boolean isToday) {
		// Create pageable object for pagination
		Pageable pageable = PageRequest.of(pageNumber, pageSize);
		Page<Object[]> page;
		 if("N/A".equalsIgnoreCase(keyword)) {
		page=jobRepository.findJobsWithoutKeyword(pageable,botName,isToday);
		 }else{
			 page =jobRepository.findJobsWithKeyword(pageable,keyword,botName,isToday);
		 }
		// Map paginated data to response model
		JobResponseWithDuplicateCountWithPagingnation response = new JobResponseWithDuplicateCountWithPagingnation();
		response.setPageNumber(page.getNumber());
		response.setPageSize(page.getSize());
		response.setTotalElement(page.getTotalElements());
		response.setTotalPages(page.getTotalPages());
		response.setLastPage(page.isLast());
		List<JobResponseWithDuplicateCount> content = new ArrayList<>();
		for (Object[] row : page.getContent()) {
			Job job = (Job) row[0];
			String duplicateStatus = (String) row[1];
			Long duplicateCountPerJob = (Long) row[2];

			JobResponseWithDuplicateCount jobResponse = new JobResponseWithDuplicateCount();
			jobResponse.setId(job.getId());
			jobResponse.setTitle(job.getTitle());

				jobResponse.setCompanyName(job.getCompany().getName()); // Assuming you have a getName() method in your
				// Company entity
				jobResponse.setStatus(duplicateStatus);
				jobResponse.setBotName(job.getBotName());
				if(job.getCompany().getStorage() != null && job.getCompany().getStorage().equalsIgnoreCase(StorageType.S3.name()))
				{
					String fileLogoUrl = fileUploadS3.downloadFileFromS3(job.getCompany().getLogo());
					jobResponse.setLogo(fileLogoUrl);
				}else {
					jobResponse.setLogo(jobLogoUrl + job.getCompany().getLogo());
				}
				 // Assuming you have a getLogo() method in

			     jobResponse.setCreatedOn(job.getCreateOn());
			   jobResponse.setModifiedOn(job.getModifiedOn());

			content.add(jobResponse);
		}
		response.setContent(content);

		return response;
	}

	@Override
	public List<DuplicateJobHistory> getJobHistroy() {
		List<DuplicateJobHistory> duplicateJobHistories = new ArrayList<>();
		List<Object[]> duplicates = jobRepository.findDuplicateJobsCount();
		for (Object[] duplicate : duplicates) {
			String botJobId = Objects.toString(duplicate[0], "");
			String duplicateCount = Objects.toString(duplicate[1], "0");

			DuplicateJobHistory jobHistory = new DuplicateJobHistory();
			jobHistory.setJobBotLink(botJobId);
			jobHistory.setDuplicateCount(duplicateCount);

			duplicateJobHistories.add(jobHistory);
		}
		return duplicateJobHistories;
	}

	@Override
	public JobResponseWithDuplicateCountWithPagingnation findByBotJobId(int pageNumber, int pageSize, JobLinkModel jobLink) {
		Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Direction.DESC, "id"));

		Page<Job> jobPage = jobRepository.findByBotJobId(jobLink.getJobLink(), pageable);

		List<JobResponseWithDuplicateCount> jobResponses = jobPage.getContent().stream().map(this::mapToJobResponse)
				.collect(Collectors.toList());
		JobResponseWithDuplicateCountWithPagingnation response = new JobResponseWithDuplicateCountWithPagingnation();
		response.setContent(jobResponses);
		response.setPageNumber(jobPage.getNumber());
		response.setPageSize(jobPage.getSize());
		response.setTotalElement(jobPage.getTotalElements());
		response.setTotalPages(jobPage.getTotalPages());
		response.setLastPage(jobPage.isLast());

		return response;
	}

	private JobResponseWithDuplicateCount mapToJobResponse(Job job) {
		JobResponseWithDuplicateCount jobResponse = new JobResponseWithDuplicateCount();
		jobResponse.setId(job.getId());
		jobResponse.setTitle(job.getTitle());
		jobResponse.setCompanyName(job.getCompany().getName());
		jobResponse.setBotName(job.getBotName());
		if (job.getCompany().getStorage() != null && job.getCompany().getStorage().equalsIgnoreCase(StorageType.S3.name()))
		{
			String fileLogoUrl = fileUploadS3.downloadFileFromS3(job.getCompany().getLogo());
			jobResponse.setLogo(fileLogoUrl);
		}else {
			jobResponse.setLogo(jobLogoUrl + job.getCompany().getLogo());
		}
		jobResponse.setCreatedOn(job.getCreateOn());
		jobResponse.setModifiedOn(job.getModifiedOn());
		;
		// Map other fields accordingly
		return jobResponse;
	}

}

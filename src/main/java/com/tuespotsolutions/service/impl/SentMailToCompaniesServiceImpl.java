package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.service.SentMailToCompaniesService;
import org.slf4j.Logger;

@Service
public class SentMailToCompaniesServiceImpl implements SentMailToCompaniesService {

	Logger logger = LoggerFactory.getLogger(SentMailToCompaniesServiceImpl.class);

	@Autowired
	private JobAppliedRepository jobAppliedRepository;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	CompanyRepository companyRepository;

	@Autowired
	EmailServiceImpl emailServiceImpl;

	@Value("${file.resume.for.mail.to.company}")
	private String resumePath;
	
	@Value("${if.company.mail.not.exist.sent.mail.to}")
	private String selfMailIfCompanyAcctuallMailNotExist;

	@Scheduled(cron = "${scheduler.corn.time}", zone = "Asia/Kolkata")
	@Override
	public Map<String, String> sentMailToCompanies() {
		Map<String, String> resp = new HashMap<>();
		List<JobApplied> appliedJobList = jobAppliedRepository.findTodaysAppliedJobs();
		
		List<JobApplied> appliedJobsGroupByJob = appliedJobList.stream().collect(
				Collectors.toMap(JobApplied::getJob, Function.identity(), (job1, job2) -> job1, LinkedHashMap::new))
				.values().stream().collect(Collectors.toList());
		
		for (JobApplied apply : appliedJobsGroupByJob) {
			sendEmailToCompany(apply);
		}
		resp.put("message",
				"The Process is in progress. You can check by visit sendbox of info@Orogoo.com post 20 mins later");
		return resp;
	}

	private void sendEmailToCompany(JobApplied apply) {
		System.out.println(apply.getCompanyId());
		Optional<Job> jobOptional = jobRepository.findById(apply.getJob().getId());

		if (jobOptional.isPresent()) {
			Job job = jobOptional.get();
			List<JobApplied> applierList = jobAppliedRepository.findByJob(job);
			String jobLink = buildJobLink(job);
			List<String> resumeList = getResumeList(applierList);

			Optional<Company> companyOptional = companyRepository.findById(apply.getCompanyId());
			companyOptional.ifPresent(company -> {
				if (
					company.getActualEmail() != null && 
					!company.getActualEmail().isEmpty() && 
					!company.getActualEmail().equalsIgnoreCase("") && 
					!resumeList.isEmpty()
					){
					
					emailServiceImpl.sendEmailToCompanyWithResumeListAttachemt(company.getActualEmail().split(","),
							company.getActualCCEamil().split(","),company.getActualBCCEmail().split(","),company.getName(), resumeList, jobLink, job.getTitle());
				}else if(
						company.getActualEmail() == null || 
						company.getActualEmail().isEmpty() || 
						company.getActualEmail().equalsIgnoreCase("")
						) {
					emailServiceImpl.sendEmailToCompanyWithResumeListAttachemt(selfMailIfCompanyAcctuallMailNotExist,
							company.getName(), resumeList, jobLink, job.getTitle());
				}
			});
		}
	}

	private List<String> getResumeList(List<JobApplied> applierList) {
		List<String> resumeList = new ArrayList<>();
		applierList.forEach(data -> {
			Candidate candidate = candidateRepository.findById(data.getCandidates().getId())
					.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found : " + data.toString()));
			resumeList.add(resumePath + candidate.getResume());
		});
		return resumeList;
	}

	private String buildJobLink(Job job) {
		StringBuilder jobLink = new StringBuilder("https://www.orogoo.com/#/home/jobsearch/");

		if (job.getTitle() != null) {
			String[] words = job.getTitle().split("\\s+");
			String firstTwoWords = (words.length > 1)
					? words[0].replaceAll("[^a-zA-Z0-9]", "").trim() + "-"
							+ words[1].replaceAll("[^a-zA-Z0-9]", "").trim()
					: words[0].replaceAll("[^a-zA-Z0-9]", "").trim();
			String titleWithHyphens = firstTwoWords.replace(" ", "-");
			titleWithHyphens = titleWithHyphens.replaceAll("-{2,}", "-");
			jobLink.append(titleWithHyphens).append("-jobs");
		}
		jobLink.append("/jobdetail/").append(job.getId());

		return jobLink.toString();
	}

	private List<JobApplied> getDistinctJobAppliedList(List<JobApplied> appliedJobList) {
		return appliedJobList.stream().collect(
				Collectors.toMap(JobApplied::getJob, Function.identity(), (job1, job2) -> job1, LinkedHashMap::new))
				.values().stream().collect(Collectors.toList());
	}
}

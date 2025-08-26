package com.tuespotsolutions.service;


import java.util.List;
import java.util.Map;
import java.util.Set;

import com.tuespotsolutions.models.BotJobResponse;
import com.tuespotsolutions.models.CityResponse;
import com.tuespotsolutions.models.ComposeMailToCompanyModel;
import com.tuespotsolutions.models.Job;
import com.tuespotsolutions.models.JobResponse;
import com.tuespotsolutions.models.JobResponseForExcel;
import com.tuespotsolutions.models.JobResponseWithPagination;
import com.tuespotsolutions.models.JobSearchFilters;
import com.tuespotsolutions.models.JobWorkModeModel;
import com.tuespotsolutions.models.JobsNamesForSearch;
import com.tuespotsolutions.models.FilterRequestV2;

public interface JobService {
	
	//save job
	public JobResponse saveJob(Job job);
	
	//save job
	public JobResponse updateJob(Job job);
	
	// get Job by company;
	public JobResponseWithPagination getJobsByComany(Integer page, Integer size, Long companyId);
	
	// get all jobs
	public JobResponseWithPagination getJobs(String keyword,Integer page, Integer size);
	
	//get job by id
	public JobResponse getJobById(Long jobId);
	
	public JobResponse getJobByIdWithoutToken(Long jobId);
	
	//delete job
	public void deleteJob(Long jobId);
	
	
	// search job by title and location
	public JobResponseWithPagination searchJobByTitleOrLocation(String jobTitle, String jobLocation, Integer page, Integer size);
	
	// search job by title and location from home page
	public JobResponseWithPagination searchJobByTitleOrLocationFromHomePage(String jobTitle, String jobLocation, Integer page, Integer size);
	
	public JobResponseWithPagination searchJobByTitleOrLocationFromHomePageV2(String title, Integer page, Integer size);

	public JobResponseWithPagination searchJobByTitleOrLocationForLoggedInCandidateV2(String title,Long candidateId, Integer page, Integer size);

	public JobResponseWithPagination searchJobByFiltersV2(FilterRequestV2 filterRequest, Integer page, Integer size);
	
	public JobResponseWithPagination searchJobByFiltersForLoggedInCandidateV2(FilterRequestV2 filterRequest, Long candidateId, Integer page, Integer size);

	// job filters
	public JobSearchFilters jobSearchingFilters();
	
	// job search by filters
	public Set<JobResponse> findByFilters(JobSearchFilters jobSearchFilters);
	
	// find all cities 
	public List<CityResponse> findAllCities();
	
	// find job according to skills of candidate
	public JobResponseWithPagination findByJobAccordingToCandidateSkillSet(Long candidateId, Integer page, Integer size);
	
	// get Job by company;
	public JobResponseWithPagination getJobsByComanyForCompanyPanelJobList(Integer page, Integer size, Long companyId);

	
	// get job by job bot id
	public List<BotJobResponse> getJobByJobBotId(String jobBotId);
	
	public List<JobsNamesForSearch> getJobTitleForJobSearch();

	public void refreshJobTitles();

	public List<JobResponseForExcel> getJobDetail(String columnName, String operator, String value);
	
	public Map<String, String> sendCandidateResumeMailToCompany(ComposeMailToCompanyModel composeMailToCompany);
	
	public Map<String, String> sendCandidateResumeMailToCompanyV2(ComposeMailToCompanyModel composeMailToCompany);
	
	
}

package com.tuespotsolutions.service;

import java.util.Map;

import com.tuespotsolutions.models.AppliedJobWithPagination;
import com.tuespotsolutions.models.CandiateListWithPagination;
import com.tuespotsolutions.models.JobAppliedRequest;

public interface JobAppliedService {

	public Map<String, Long> jobApply(JobAppliedRequest jobAppliedRequest);

	public Long jobApplied(Long companyId, Long candidateId, Long jobId);

	public CandiateListWithPagination appliedCandidateByJob(Integer pageNumber, Integer pageSize,Long companyId, Long jobId);	

	// change
	public AppliedJobWithPagination appliedJobList(String keyword ,Long companyId, Integer pageNumber, Integer pageSize, String startDate, String endDate);
	
	public AppliedJobWithPagination appliedJobListWithCodeBase(Long companyId, Integer pageNumber, Integer pageSize);
}

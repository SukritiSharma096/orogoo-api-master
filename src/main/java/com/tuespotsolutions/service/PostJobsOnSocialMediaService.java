package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.JobResponse;

public interface PostJobsOnSocialMediaService {

	public List<JobResponse> getJobs(int pageNumber, int pageSize);

}

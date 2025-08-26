package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.*;

public interface BotDashboardService {
	
	public BotDashboardJobCount getBotJobCount();

	public JobResponseWithDuplicateCountWithPagingnation getJobList(String keyword,int pageNumber, int pageSize, String botName,boolean isToday);
	
	public List<DuplicateJobHistory> getJobHistroy();

	public JobResponseWithDuplicateCountWithPagingnation findByBotJobId(int pageNumber, int pageSize,JobLinkModel jobLink);
}



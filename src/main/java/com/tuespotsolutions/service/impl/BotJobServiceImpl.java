package com.tuespotsolutions.service.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.models.BotJobRequest;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.BotJobService;

@Service
public class BotJobServiceImpl implements BotJobService {
	
	
	@Autowired
	private JobRepository jobRepository;
	
	@Autowired
	private CompanyRepository companyRepository;
	
	@Autowired
	private UserRepository userRepository;
	

	@Override
	public Map<String, String> saveJob(BotJobRequest botJobRequest) {
		// TODO Auto-generated method stub
		return null;
	}

}

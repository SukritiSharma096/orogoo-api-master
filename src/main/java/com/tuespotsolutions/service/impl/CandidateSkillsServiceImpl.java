package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateSkills;
import com.tuespotsolutions.models.CandidateSkillsRequest;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CandidateSkillsRepository;
import com.tuespotsolutions.service.CandidateSkillsService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CandidateSkillsServiceImpl implements CandidateSkillsService {

	@Autowired
	private CandidateSkillsRepository candidateSkillsRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Override
	public Map<String, String> addSillDetail(List<CandidateSkillsRequest> candidateSkillsRequest) {
		Map<String, String> respose = new HashMap<String, String>();
		try {
		if(!candidateSkillsRequest.isEmpty()) {
		Candidate candidate = this.candidateRepository.findById(candidateSkillsRequest.get(0).getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Canidate Not Exist !!"));
		List<CandidateSkills> findAll = this.candidateSkillsRepository.findByCandidate(candidate);
		if(!findAll.isEmpty()) {
			this.candidateSkillsRepository.deleteAll(findAll);
		}
		}
		List<CandidateSkills> candidateSkillsList = new ArrayList<CandidateSkills>();
		candidateSkillsRequest.forEach(data -> {
			CandidateSkills candidateSkills = new CandidateSkills();
			candidateSkills.setSkill(data.getSkill());
			Candidate candidate = this.candidateRepository.findById(data.getCandidateId())
					.orElseThrow(() -> new ResourceNotFoundException("Canidate Not Exist !!"));
			candidateSkills.setCandidate(candidate);
			candidateSkillsList.add(candidateSkills);
		});

		this.candidateSkillsRepository.saveAll(candidateSkillsList);
		respose.put("status", "Skill added successfully");
		
		} catch (Exception e) {
          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return respose;
	}

	@Override
	public List<CandidateSkillsRequest> getSkillDetailList() {
		List<CandidateSkillsRequest> response = new ArrayList<CandidateSkillsRequest>();
		try {
		List<CandidateSkills> findAll = this.candidateSkillsRepository.findAll();
		findAll.forEach(data -> {
			CandidateSkillsRequest candidateSkillsRequest = new CandidateSkillsRequest();
			candidateSkillsRequest.setId(data.getId());
			candidateSkillsRequest.setSkill(data.getSkill());
			candidateSkillsRequest.setCandidateId(data.getCandidate().getId());
			response.add(candidateSkillsRequest);
		});
		
		} catch (Exception e) {
	          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public CandidateSkillsRequest getSkillDetailById(long skillId) {
		// TODO Auto-generated method stub
		try {
			
		} catch (Exception e) {
          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;
	}

	@Override
	public void deleteSalaryDetail(long salaryDetailId) {
		try {
		CandidateSkills skills = this.candidateSkillsRepository.findById(salaryDetailId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill Not Exist !!"));
		this.candidateSkillsRepository.delete(skills);
		
		} catch (Exception e) {
	          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public List<CandidateSkillsRequest> getSkillDetailByCandidateId(Long candidateId) {
		List<CandidateSkillsRequest> candidateSkillsRequests = new ArrayList<CandidateSkillsRequest>();
		try {
		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Canidate Not Exist !!"));
		List<CandidateSkills> findByCandidate = this.candidateSkillsRepository.findByCandidate(candidate);
		
		findByCandidate.forEach(data->{
			CandidateSkillsRequest candidateSkillsRequest = new CandidateSkillsRequest();
			candidateSkillsRequest.setId(data.getId());
			candidateSkillsRequest.setSkill(data.getSkill());
			candidateSkillsRequest.setCandidateId(data.getCandidate().getId());
			candidateSkillsRequests.add(candidateSkillsRequest);
		});
		
		} catch (Exception e) {
	          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateSkillsRequests;
	}

}

package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.CheckCurrentCompany;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.models.CandidateExperience;
import com.tuespotsolutions.repository.CandidateExperienceRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.service.CandidateExperienceService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CandidateExperienceServiceImpl implements CandidateExperienceService {

	@Autowired
	private CandidateExperienceRepository candidateExperienceRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Override
	public CandidateExperience addCanidateExperience(CandidateExperience candidateExperience) {
		CandidateExperience candidateExperienceResponse = new CandidateExperience();
		try {
		com.tuespotsolutions.entity.CandidateExperience experience = new com.tuespotsolutions.entity.CandidateExperience();
		experience.setCompanyName(candidateExperience.getCompanyName());

		Candidate candidate = this.candidateRepository.findById(candidateExperience.getCandidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not exist with id " + candidateExperience.getCandidateId()));

		List<com.tuespotsolutions.entity.CandidateExperience> candidateExprienceDetail = this.candidateExperienceRepository.findByCandidateandCurrent(candidate.getId());
	//	List<com.tuespotsolutions.entity.CandidateExperience> candidateExprienceDetail = this.candidateExperienceRepository.findByCandidate(candidate);
		
			if(!candidateExprienceDetail.isEmpty()) {
				if(candidateExperience.isCurrent()) {
					 throw new CheckCurrentCompany("A candidate can only have one current company experience at a time.");
				}
				else {
					experience.setCurrent(candidateExperience.isCurrent());
				}
				
			}
			else {
				experience.setCurrent(candidateExperience.isCurrent());
			}
		
		experience.setCandidate(candidate);
		experience.setCtc(candidateExperience.getCtc());
		
		experience.setDesignation(candidateExperience.getDesignation());
		experience.setEmploymentType(candidateExperience.getEmploymentType());
		experience.setJobProfile(candidateExperience.getJobProfile());
		experience.setJoingDate(candidateExperience.getJoingDate());
		experience.setEndDate(candidateExperience.getEndDate());
		experience.setCtcBreakup(candidateExperience.getCtcBreakup());
		experience.setInHandSalary(candidateExperience.getInHandSalary());
		experience.setSalaryInHandBreakup(candidateExperience.getSalaryInHandBreakup());
		
		com.tuespotsolutions.entity.CandidateExperience save = this.candidateExperienceRepository.save(experience);
		candidateExperienceResponse.setCompanyName(save.getCompanyName());
		candidateExperienceResponse.setCtc(save.getCtc());
		candidateExperienceResponse.setCurrent(save.isCurrent());
		candidateExperienceResponse.setId(save.getId());
		candidateExperienceResponse.setDesignation(save.getDesignation());
		candidateExperienceResponse.setInHandSalary(save.getInHandSalary());
		candidateExperienceResponse.setEmploymentType(save.getEmploymentType());
		candidateExperienceResponse.setJobProfile(save.getJobProfile());
		candidateExperienceResponse.setJoingDate(save.getJoingDate());
		candidateExperienceResponse.setEndDate(save.getEndDate());
		candidateExperienceResponse.setCtcBreakup(save.getCtcBreakup());
		candidateExperienceResponse.setSalaryInHandBreakup(save.getSalaryInHandBreakup());
		} catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateExperienceResponse;
	}

	@Override
	public CandidateExperience updateCanidateExperience(CandidateExperience candidateExperience) {
		CandidateExperience candidateExperienceResponse = new CandidateExperience();
		try {
		com.tuespotsolutions.entity.CandidateExperience experience = new com.tuespotsolutions.entity.CandidateExperience();
		experience.setId(candidateExperience.getId());
		experience.setCompanyName(candidateExperience.getCompanyName());

		Candidate candidate = this.candidateRepository.findById(candidateExperience.getCandidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not exist with id " + candidateExperience.getCandidateId()));
		List<com.tuespotsolutions.entity.CandidateExperience> candidateExprienceDetail = this.candidateExperienceRepository.findByCandidateandCurrent(candidate.getId());
		if(!candidateExprienceDetail.isEmpty()) {
				if(candidateExperience.isCurrent()) {
					 throw new CheckCurrentCompany("A candidate can only have one current company experience at a time.");
				}
				else {
					experience.setCurrent(candidateExperience.isCurrent());
				}
				
			}
	
		experience.setCandidate(candidate);
		experience.setCtc(candidateExperience.getCtc());
		experience.setDesignation(candidateExperience.getDesignation());
		experience.setEmploymentType(candidateExperience.getEmploymentType());
		experience.setJobProfile(candidateExperience.getJobProfile());
		experience.setJoingDate(candidateExperience.getJoingDate());
		experience.setEndDate(candidateExperience.getEndDate());
		experience.setInHandSalary(candidateExperience.getInHandSalary());
		experience.setCtcBreakup(candidateExperience.getCtcBreakup());
		
		experience.setSalaryInHandBreakup(candidateExperience.getSalaryInHandBreakup());
		
		com.tuespotsolutions.entity.CandidateExperience save = this.candidateExperienceRepository.save(experience);
		candidateExperienceResponse.setId(save.getId());
		candidateExperienceResponse.setCompanyName(save.getCompanyName());
		candidateExperienceResponse.setCtc(save.getCtc());
		candidateExperienceResponse.setCurrent(save.isCurrent());
		candidateExperienceResponse.setInHandSalary(save.getInHandSalary());
		candidateExperienceResponse.setDesignation(save.getDesignation());
		candidateExperienceResponse.setEmploymentType(save.getEmploymentType());
		candidateExperienceResponse.setJobProfile(save.getJobProfile());
		candidateExperienceResponse.setJoingDate(save.getJoingDate());
		candidateExperienceResponse.setEndDate(save.getEndDate());
		candidateExperienceResponse.setCtcBreakup(save.getCtcBreakup());
		candidateExperienceResponse.setSalaryInHandBreakup(save.getSalaryInHandBreakup());
		} catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateExperienceResponse;
	}

	@Override
	public List<CandidateExperience> getCandidateExperience(long candidateId) {
		List<CandidateExperience> candidateExperienceList = new ArrayList<CandidateExperience>();
		try {
		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not exist with id " +candidateId));
		List<com.tuespotsolutions.entity.CandidateExperience> findByCandidate = this.candidateExperienceRepository.findByCandidate(candidate);
		findByCandidate.forEach(candateList->{
			CandidateExperience candidateExperienceResponse = new CandidateExperience();
			candidateExperienceResponse.setId(candateList.getId());
			candidateExperienceResponse.setCompanyName(candateList.getCompanyName());
			candidateExperienceResponse.setCtc(candateList.getCtc());
			candidateExperienceResponse.setCurrent(candateList.isCurrent());
			candidateExperienceResponse.setDesignation(candateList.getDesignation());
			candidateExperienceResponse.setEmploymentType(candateList.getEmploymentType());
			candidateExperienceResponse.setJobProfile(candateList.getJobProfile());
			candidateExperienceResponse.setJoingDate(candateList.getJoingDate());
			candidateExperienceResponse.setInHandSalary(candateList.getInHandSalary());
			candidateExperienceResponse.setEndDate(candateList.getEndDate());
			candidateExperienceResponse.setCtcBreakup(candateList.getCtcBreakup());
			candidateExperienceResponse.setSalaryInHandBreakup(candateList.getSalaryInHandBreakup());
			candidateExperienceList.add(candidateExperienceResponse);
		});
		
		} catch (Exception e) {
          MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateExperienceList;
	}

	@Override
	public void deleteCandidateExperience(long experienceId) {
		try {
		com.tuespotsolutions.entity.CandidateExperience experience = this.candidateExperienceRepository.findById(experienceId).orElseThrow(() -> new ResourceNotFoundException(
				"Candidate experience not exist with id " +experienceId));
		this.candidateExperienceRepository.delete(experience);
		
		} catch (Exception e) {
         MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

	}

	@Override
	public CandidateExperience getCandidateExperienceByExperienceId(long experienceId) {
		CandidateExperience candidateExperienceResponse = new CandidateExperience();
		try {
		com.tuespotsolutions.entity.CandidateExperience experience = this.candidateExperienceRepository.findById(experienceId).orElseThrow(() -> new ResourceNotFoundException(
				"Candidate experience not exist with id " +experienceId));
		candidateExperienceResponse.setId(experience.getId());
		candidateExperienceResponse.setCompanyName(experience.getCompanyName());
		candidateExperienceResponse.setCtc(experience.getCtc());
		candidateExperienceResponse.setCurrent(experience.isCurrent());
		candidateExperienceResponse.setDesignation(experience.getDesignation());
		candidateExperienceResponse.setInHandSalary(experience.getInHandSalary());
		candidateExperienceResponse.setEmploymentType(experience.getEmploymentType());
		candidateExperienceResponse.setJobProfile(experience.getJobProfile());
		candidateExperienceResponse.setJoingDate(experience.getJoingDate());
		candidateExperienceResponse.setEndDate(experience.getEndDate());
		candidateExperienceResponse.setCtcBreakup(experience.getCtcBreakup());
		candidateExperienceResponse.setSalaryInHandBreakup(experience.getSalaryInHandBreakup());
		
		
		} catch (Exception e) {
         MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateExperienceResponse;
	}

}

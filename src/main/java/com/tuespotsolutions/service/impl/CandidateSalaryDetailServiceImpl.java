package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateSalary;
import com.tuespotsolutions.models.CandidateSalaryDetail;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CandidateSalaryRepository;
import com.tuespotsolutions.service.CandidateSalaryDetailService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CandidateSalaryDetailServiceImpl implements CandidateSalaryDetailService {

	@Autowired
	public CandidateSalaryRepository candidateSalaryRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Override
	public CandidateSalaryDetail addSalaryDetail(CandidateSalaryDetail candidateSalaryDetail) {
		CandidateSalaryDetail candidateSalaryResponse = new CandidateSalaryDetail();
		try {
		CandidateSalary candidateSalary = new CandidateSalary();

		Candidate candidate = this.candidateRepository.findById(candidateSalaryDetail.getCanidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Salary detail not found with id : " + candidateSalaryDetail.getCanidateId()));
		candidateSalary.setCandidate(candidate);
		candidateSalary.setCurrentCtc(candidateSalaryDetail.getCurrentCtc());
		candidateSalary.setExpectedCtc(candidateSalaryDetail.getExpectedCtc());
		candidateSalary.setNoticePeriod(candidateSalaryDetail.getNoticePeriod());
		candidateSalary.setCtcBreakup(candidateSalaryDetail.getCtcBreakup());
		candidateSalary.setSalaryInHandBreakup(candidateSalaryDetail.getSalaryInHandBreakup());

		CandidateSalary save = this.candidateSalaryRepository.save(candidateSalary);
		candidateSalaryResponse.setId(save.getId());
		candidateSalaryResponse.setCurrentCtc(save.getCurrentCtc());
		candidateSalaryResponse.setExpectedCtc(save.getExpectedCtc());
		candidateSalaryResponse.setNoticePeriod(save.getNoticePeriod());
		candidateSalaryResponse.setCtcBreakup(save.getCtcBreakup());
		candidateSalaryResponse.setSalaryInHandBreakup(save.getSalaryInHandBreakup());
		
		} catch (Exception e) {
           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateSalaryResponse;
	}

	@Override
	public CandidateSalaryDetail updateSalaryDetail(CandidateSalaryDetail candidateSalaryDetail) {
		CandidateSalaryDetail candidateSalaryResponse = new CandidateSalaryDetail();
		try {
		CandidateSalary candidateSalary = new CandidateSalary();

		Candidate candidate = this.candidateRepository.findById(candidateSalaryDetail.getCanidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not found with id : " + candidateSalaryDetail.getCanidateId()));
		candidateSalary.setId(candidateSalaryDetail.getId());
		candidateSalary.setCandidate(candidate);
		candidateSalary.setCurrentCtc(candidateSalaryDetail.getCurrentCtc());
		candidateSalary.setExpectedCtc(candidateSalaryDetail.getExpectedCtc());
		candidateSalary.setNoticePeriod(candidateSalaryDetail.getNoticePeriod());
		candidateSalary.setCtcBreakup(candidateSalaryDetail.getCtcBreakup());
		candidateSalary.setSalaryInHandBreakup(candidateSalaryDetail.getSalaryInHandBreakup());

		CandidateSalary save = this.candidateSalaryRepository.save(candidateSalary);
		candidateSalaryResponse.setId(save.getId());
		candidateSalaryResponse.setCurrentCtc(save.getCurrentCtc());
		candidateSalaryResponse.setExpectedCtc(save.getExpectedCtc());
		candidateSalaryResponse.setNoticePeriod(save.getNoticePeriod());
		candidateSalaryResponse.setCtcBreakup(save.getCtcBreakup());
		candidateSalaryResponse.setSalaryInHandBreakup(save.getSalaryInHandBreakup());
		} catch (Exception e) {
        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateSalaryResponse;
	}

	@Override
	public List<CandidateSalaryDetail> getSalaryDetailList(long canidateId) {
		List<CandidateSalaryDetail> salaryDtailList = new ArrayList<CandidateSalaryDetail>();
		try {
		Candidate candidate = this.candidateRepository.findById(canidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id : " + canidateId));
		List<CandidateSalary> findByCandidate = this.candidateSalaryRepository.findByCandidate(candidate);
		findByCandidate.forEach(salaryDtail -> {
			CandidateSalaryDetail candidateSalaryResponse = new CandidateSalaryDetail();
			candidateSalaryResponse.setId(salaryDtail.getId());
			candidateSalaryResponse.setCurrentCtc(salaryDtail.getCurrentCtc());
			candidateSalaryResponse.setExpectedCtc(salaryDtail.getExpectedCtc());
			candidateSalaryResponse.setNoticePeriod(salaryDtail.getNoticePeriod());
			candidateSalaryResponse.setCtcBreakup(salaryDtail.getCtcBreakup());
			candidateSalaryResponse.setSalaryInHandBreakup(salaryDtail.getSalaryInHandBreakup());
			salaryDtailList.add(candidateSalaryResponse);
		});
		
		} catch (Exception e) {
	        MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return salaryDtailList;
	}

	@Override
	public CandidateSalaryDetail getSalaryDetailById(long salaryDetailId) {
		CandidateSalaryDetail candidateSalaryResponse = new CandidateSalaryDetail();
		try {
		CandidateSalary candidateSalary = this.candidateSalaryRepository.findById(salaryDetailId).orElseThrow(
				() -> new ResourceNotFoundException("Salary Detail Not Found with id : " + salaryDetailId));
		candidateSalaryResponse.setId(candidateSalary.getId());
		candidateSalaryResponse.setCurrentCtc(candidateSalary.getCurrentCtc());
		candidateSalaryResponse.setExpectedCtc(candidateSalary.getExpectedCtc());
		candidateSalaryResponse.setNoticePeriod(candidateSalary.getNoticePeriod());
		candidateSalaryResponse.setCtcBreakup(candidateSalary.getCtcBreakup());
		candidateSalaryResponse.setSalaryInHandBreakup(candidateSalary.getSalaryInHandBreakup());
		
		} catch (Exception e) {
       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return candidateSalaryResponse;
	}

	@Override
	public void deleteSalaryDetail(long salaryDetailId) {
		try {
		CandidateSalary candidateSalary = this.candidateSalaryRepository.findById(salaryDetailId).orElseThrow(
				() -> new ResourceNotFoundException("Salary Detail Not Found with id : " + salaryDetailId));
		this.candidateSalaryRepository.delete(candidateSalary);
		
		} catch (Exception e) {
           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

}

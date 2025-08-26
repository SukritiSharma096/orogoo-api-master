package com.tuespotsolutions.service;

import java.util.List;
import java.util.Map;

import com.tuespotsolutions.models.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;

public interface CandidateRegistrationService {
	
	//register Candidate
	public Map<String, String> registerCandidate(CandidateRequest candidateRequest);
	public Map<String, String> updateCandidate(CandidateRegistrationResponse candidateRequest);
	
	// getCandidateById
	public CandidateRegistrationResponse getCandidate(long candidateId);
	
	public CandiateListWithPagination getCandidateList(String keyword,Integer pageNumber, Integer pageSize);
	
	public SearchedPeopleResponseWithPagination searchedPeople(String profileHeadline, Integer pageNumber, Integer pageSize);
	
	public SearchPeopleDetail searchedpeopleDetailById(Long candidateId);

	Map<String, String> updateCandidateStatus(CandidateStatusRequest candidateStatusRequest);
	
	public List<CandidateRegistrationResponse> getCandidateDetail();
	
	public Map<String, String> deleteCandidate(Long id);

	public  searchPeopleFilter getSearchFilterPeople(String profileHeadline);


	public SearchedPeopleResponseWithPagination searchCandidateByFilters(FilterRequestPeople filterRequestPeople, Integer page, Integer size);
	
	public profilePercentage getCandidateCompletionStatus(Long candidateId);

	public Map<String, String> updateImage(CandiadateImage candiadateImage) ;

}

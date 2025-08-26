package com.tuespotsolutions.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.ManageInterviwerDetail;
import com.tuespotsolutions.models.ManageInterviwerDetailModel;
import com.tuespotsolutions.models.ManageInterviwerDetailResponse;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.ManageInterviwerDetailRepository;
import com.tuespotsolutions.service.ManageInterviwerDetailService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class ManageInterviwerDetailServiceImpl implements ManageInterviwerDetailService {

	@Autowired
	private ManageInterviwerDetailRepository manageInterviwerDetailRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private JobRepository jobRepository;

	@Override
	public ManageInterviwerDetailResponse saveInterviewerDetail(ManageInterviwerDetailModel interviwerDetailModel) {
		ManageInterviwerDetailResponse resp = new ManageInterviwerDetailResponse();
		try {
		Candidate canidate = getCandidateDetail(interviwerDetailModel);
		Company company = getCompanyDetail(interviwerDetailModel);
		Job job = getJobDetail(interviwerDetailModel);

		ManageInterviwerDetail manageInterviwerDetail = convertModelToEntity(interviwerDetailModel, 1);
		ManageInterviwerDetail save = manageInterviwerDetailRepository.save(manageInterviwerDetail);
		resp = convertEntityToModel(canidate, company, job, save);
		;
		
  		} catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
  		}

		return resp;
	}

	private Job getJobDetail(ManageInterviwerDetailModel interviwerDetailModel) {
		Job job = this.jobRepository.findById(interviwerDetailModel.getJobId()).orElseThrow(
				() -> new ResourceNotFoundException("Company not found with id : " + interviwerDetailModel.getJobId()));
		return job;
	}

	private Company getCompanyDetail(ManageInterviwerDetailModel interviwerDetailModel) {
		Company company = this.companyRepository.findById(interviwerDetailModel.getCompanyId()).orElseThrow(
				() -> new ResourceNotFoundException("Job not found with id : " + interviwerDetailModel.getCompanyId()));
		return company;
	}

	private Candidate getCandidateDetail(ManageInterviwerDetailModel interviwerDetailModel) {
		Candidate canidate = this.candidateRepository.findById(interviwerDetailModel.getCandidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not found with id : " + interviwerDetailModel.getCandidateId()));
		return canidate;
	}

	private ManageInterviwerDetailResponse convertEntityToModel(Candidate canidate, Company company, Job job,
			ManageInterviwerDetail save) {
		ManageInterviwerDetailResponse resp = new ManageInterviwerDetailResponse();
		try {
		resp.setId(save.getId());
		resp.setRemark(save.getRemarks());
		resp.setCandidateName(canidate.getName() != null ? canidate.getName() : "");
		resp.setCompanyName(company.getName() != null ? company.getName() : "");
		resp.setJobName(job.getTitle() != null ? job.getTitle() : "");
		resp.setCreatedOn(save.getCreatedOn() + "");
		resp.setModifiedOn(save.getModifiedOn() + "");
		
		} catch (Exception e) {
         MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return resp;
	}

	private ManageInterviwerDetail convertModelToEntity(ManageInterviwerDetailModel interviwerDetailModel, int status) {
		ManageInterviwerDetail manageInterviwerDetail = new ManageInterviwerDetail();
		try {
		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);
		String sqlDate = timeStamp.format(utilDate.getTime());
		if (status == 1) {
			// save
			manageInterviwerDetail.setCandidateId(interviwerDetailModel.getCandidateId());
			manageInterviwerDetail.setJobId(interviwerDetailModel.getJobId());
			manageInterviwerDetail.setCompanyId(interviwerDetailModel.getCompanyId());
			manageInterviwerDetail.setRemarks(interviwerDetailModel.getRemarks());
			manageInterviwerDetail.setCreatedOn(sqlDate);
			manageInterviwerDetail.setModifiedOn(sqlDate);
		} else if (status == 2) {
			// update
			manageInterviwerDetail.setId(interviwerDetailModel.getId());
			manageInterviwerDetail.setCandidateId(interviwerDetailModel.getCandidateId());
			manageInterviwerDetail.setJobId(interviwerDetailModel.getJobId());
			manageInterviwerDetail.setCompanyId(interviwerDetailModel.getCompanyId());
			manageInterviwerDetail.setRemarks(interviwerDetailModel.getRemarks());
			manageInterviwerDetail.setModifiedOn(sqlDate);
		}
		
 		} catch (Exception e) {
 	         MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
 		}

		return manageInterviwerDetail;
	}

	@Override
	public ManageInterviwerDetailResponse updateInterviewerDetail(ManageInterviwerDetailModel interviwerDetailModel) {
		ManageInterviwerDetailResponse resp =new ManageInterviwerDetailResponse();
		try {
		Candidate canidate = getCandidateDetail(interviwerDetailModel);
		Company company = getCompanyDetail(interviwerDetailModel);
		Job job = getJobDetail(interviwerDetailModel);

		ManageInterviwerDetail manageInterviwerDetail = convertModelToEntity(interviwerDetailModel, 2);
		ManageInterviwerDetail save = manageInterviwerDetailRepository.save(manageInterviwerDetail);
		resp = convertEntityToModel(canidate, company, job, save);
		
 		} catch (Exception e) {
 	         MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
 		}
		return resp;
	}

	@Override
	public void deleteInterviewerDetail(long id) {
		try {
		ManageInterviwerDetail data = this.manageInterviwerDetailRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id : " + id));
		this.manageInterviwerDetailRepository.delete(data);
		
		} catch (Exception e) {
     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public List<ManageInterviwerDetailResponse> getAll() {
		 List<ManageInterviwerDetailResponse>  resp = new ArrayList<ManageInterviwerDetailResponse>();
		try {
		 List<ManageInterviwerDetail> findAll = this.manageInterviwerDetailRepository.findAll();
		 
		 for(ManageInterviwerDetail data : findAll) {
			 Job job = this.jobRepository.findById(data.getJobId()).orElseThrow(
						() -> new ResourceNotFoundException("Company not found with id : " + data.getJobId()));
			 
			 Company company = this.companyRepository.findById(data.getCompanyId()).orElseThrow(
						() -> new ResourceNotFoundException("Job not found with id : " + data.getCompanyId()));
			 
			 Candidate canidate = this.candidateRepository.findById(data.getCandidateId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"Candidate not found with id : " + data.getCandidateId()));
			 
			 ManageInterviwerDetailResponse convertEntityToModel = convertEntityToModel(canidate, company, job, data);
			 resp.add(convertEntityToModel);
		 }
			
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return resp;
	}

	@Override
	public ManageInterviwerDetailResponse getById(long id) {
		try {
		ManageInterviwerDetail data = this.manageInterviwerDetailRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Interviwer Detail not found with id : " +id));
		
		Job job = this.jobRepository.findById(data.getJobId()).orElseThrow(
				() -> new ResourceNotFoundException("Company not found with id : " + data.getJobId()));
	 
	   Company company = this.companyRepository.findById(data.getCompanyId()).orElseThrow(
				() -> new ResourceNotFoundException("Job not found with id : " + data.getCompanyId()));
	 
	   Candidate canidate = this.candidateRepository.findById(data.getCandidateId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Candidate not found with id : " + data.getCandidateId())); 
		
		return convertEntityToModel(canidate, company, job, data);

		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return null;
	}

}

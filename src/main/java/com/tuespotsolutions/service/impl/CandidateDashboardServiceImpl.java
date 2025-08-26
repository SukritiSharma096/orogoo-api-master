package com.tuespotsolutions.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.models.CandidateDashboardModel;
import com.tuespotsolutions.models.CandidateProfileOnDashboard;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.service.CandidateDashboardService;
import com.tuespotsolutions.util.FileUploadS3;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class CandidateDashboardServiceImpl implements CandidateDashboardService {

	@Autowired
	private CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${file.get.url}")
	private String fileGetUrl;
	


	@Autowired
	private CompanyInboxNotificationRepository  companyInboxNotificationRepository;

	@Autowired
	private PackagesRepository packagesRepository;

	@Override
	public CandidateDashboardModel getCandidateDashboardData(long candidateId) {
		CandidateDashboardModel response = new CandidateDashboardModel();
		Candidate candidate = this.candidateRepository.findById(candidateId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate Not Found"));
		
		response.setEmail(candidate.getEmail());
		if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
		{
			String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
			response.setImage(fileImageUrl);
		}else{
			response.setImage(fileGetUrl + candidate.getImage());
		}
		response.setName(candidate.getName());
		try {
			List<Integer> candidateById = this.candidateInboxNotificationRepository.getCandidateById(candidateId);
			if (candidateById != null) {	
				Integer shortListedNotificationCountByCandidateId = this.candidateInboxNotificationRepository
						.getShortListedNotificationCountByCandidateId(candidateId);
				response.setAccepted(shortListedNotificationCountByCandidateId);
				response.setTotalInterview(shortListedNotificationCountByCandidateId);
				Integer trashedListedCount = this.candidateInboxNotificationRepository
						.getTrashedListedNotificationCountByCandidateId(candidateId);
				response.setRejected(trashedListedCount);
			}
			
			Integer activePackage = this.packagesRepository.getActivePackage(candidateId);
			response.setPackageActive(activePackage);
			
			
			Integer totalAppliedJobs = this.companyInboxNotificationRepository.getTotalAppliedJobs(candidateId);
			response.setTotalAppliedJobs(totalAppliedJobs);

		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}


}

package com.tuespotsolutions.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.util.FileUploadS3;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.models.CompanyResponse;
import com.tuespotsolutions.models.JobResponse;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.service.PostJobsOnSocialMediaService;

@Service
public class PostJobsOnSocialMediaServiceImpl implements PostJobsOnSocialMediaService {

	@Autowired
	JobRepository jobRepository;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${application.bucket.name}")
	private String bucketName;

	@Value("${file.get.url}")
	private String jobLogoUrl;

	@Override
	public List<JobResponse> getJobs(int pageNumber, int pageSize) {
		Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Direction.DESC, "id"));
		Page<Job> jobList = this.jobRepository.findAll(pageable);
		List<Job> content = jobList.getContent();
		List<JobResponse> jobResp = new ArrayList<JobResponse>();
		for (Job data : content) {
			if (data.isStatus()) {
				JobResponse jobResponse = new JobResponse();
				jobResponse.setTitle(data.getTitle());
				jobResponse.setId(data.getId());
				Company company2 = data.getCompany();
				CompanyResponse companyResponse = new CompanyResponse();
				companyResponse.setName(company2.getName());
				companyResponse.setId(company2.getId());
				companyResponse.setMobileNumber(company2.getMobileNumber());
				companyResponse.setEmail(company2.getMobileNumber());
				if (company2.getLogo() != null) {
					if(company2.getStorage() != null && company2.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileLogoUrl = fileUploadS3.downloadFileFromS3(company2.getLogo());
						companyResponse.setLogo(fileLogoUrl);
					}else {
						companyResponse.setLogo(jobLogoUrl + company2.getLogo());
					}
				}
				jobResponse.setCompany(companyResponse);

				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);
				try {
					Date createdOn = timeStamp.parse(data.getCreateOn());
					Date date = new Date();
					String format = timeStamp.format(date);
					Date parse = timeStamp.parse(format);
					long createdTime = createdOn.getTime();
					long nowTime = parse.getTime();
					long activeHours = nowTime - createdTime;

					long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(activeHours);
					long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(activeHours);
					long diffInHours = TimeUnit.MILLISECONDS.toHours(activeHours);
					long diffInDays = TimeUnit.MILLISECONDS.toDays(activeHours);
					if (diffInHours < 1) {
						jobResponse.setActiveHours(diffInMinutes + " minuts");
					} else if (diffInHours >= 1 && diffInHours < 24) {
						jobResponse.setActiveHours(diffInHours + " hour");
					} else {
						jobResponse.setActiveHours(diffInDays + " day");
					}
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				jobResponse.setDescription(data.getDescription());
				jobResponse.setExperience(data.getExperience());
				jobResponse.setJobType(data.getJobType());
				jobResponse.setLocation(data.getLocation());
				jobResponse.setJobLink(data.getBotJobId());
				jobResponse.setSkills(data.getSkills());
				jobResponse.setStatus(data.isStatus());
				jobResponse.setDepartment(data.getDepartment());
				jobResponse.setCreatedOn(data.getCreateOn());
				jobResponse.setModifiedOn(data.getModifiedOn());
				jobResponse.setAppliedCount(data.getApplied().size());
				jobResp.add(jobResponse);
			}
		}
		return jobResp;
	}

}

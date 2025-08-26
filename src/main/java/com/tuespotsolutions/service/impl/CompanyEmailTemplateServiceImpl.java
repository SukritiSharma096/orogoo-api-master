package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.CompanyEmailTemplates;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.enums.CompanyEmailTemplateName;
import com.tuespotsolutions.models.CompanyEmailTemplateRequest;
import com.tuespotsolutions.models.CompanyEmailTemplateResponse;
import com.tuespotsolutions.models.EmailTemplateResponse;
import com.tuespotsolutions.repository.CandidateInboxNotificationRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CandidateSkillsRepository;
import com.tuespotsolutions.repository.CityRepository;
import com.tuespotsolutions.repository.CompanyEmailTemplateRepository;
import com.tuespotsolutions.repository.CompanyInboxNotificationRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.FilterRepository;
import com.tuespotsolutions.repository.FilterValueRepository;
import com.tuespotsolutions.repository.InboxTimeLineStatusLogsRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobFilterRepository;
import com.tuespotsolutions.repository.JobFilterValuesRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.JobWorkModeRepository;
import com.tuespotsolutions.repository.LikeOnPostRepository;
import com.tuespotsolutions.repository.PostCommentsRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.CompanyEmailTemplateService;

@Service
public class CompanyEmailTemplateServiceImpl implements CompanyEmailTemplateService {

	Logger logger = LoggerFactory.getLogger(CompanyEmailTemplateServiceImpl.class);

	@Autowired
	JobRepository jobRepository;

	@Autowired
	FilterValueRepository filterValueRepository;

	@Autowired
	FilterRepository filterRepository;

	@Autowired
	CompanyRepository companyRepository;

	@Autowired
	CandidateRepository candidateRepository;

	@Autowired
	UserRepository userRepository;

	@Autowired
	CandidateSkillsRepository candidateSkillsRepository;

	@Autowired
	CityRepository cityRepository;

	@Autowired
	JobWorkModeRepository jobWorkModeRepository;

	@Autowired
	JobFilterRepository jobFilterRepository;

	@Autowired
	JobFilterValuesRepository jobFilterValuesRepository;

	@Autowired
	InboxTimeLineStatusLogsRepository inboxTimeLineStatusLogsRepository;

	@Autowired
	JobAppliedRepository jobAppliedRepository;

	@Autowired
	EmailServiceImpl emailServiceImpl;

	@Autowired
	CandidateInboxNotificationRepository candidateInboxNotificationRepository;

	@Autowired
	CompanyInboxNotificationRepository companyInboxNotificationRepository;

	@Autowired
	PostCommentsRepository postCommentsRepository;

	@Autowired
	LikeOnPostRepository likeOnPostRepository;

	@Autowired
	CompanyEmailTemplateRepository companyEmailTemplateRepository;

	@Value("${file.get.url}")
	private String jobLogoUrl;

	@Value("${file.resume.for.mail.to.company}")
	private String resumePath;

	@Override
	public CompanyEmailTemplateResponse getCompanyEmailTemplate(
			CompanyEmailTemplateRequest companyEmailTemplateRequest) {

		CompanyEmailTemplateResponse reponse = new CompanyEmailTemplateResponse();

		Company company = this.companyRepository.findById(companyEmailTemplateRequest.getCompanyId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Company Not Found with companyId : " + companyEmailTemplateRequest.getCompanyId()));

		com.tuespotsolutions.entity.Job job = this.jobRepository
				.findByIdAndCompany(companyEmailTemplateRequest.getJobId(), company)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Job Not Found : " + companyEmailTemplateRequest.getJobId()));

		try {

			List<JobApplied> applierList = this.jobAppliedRepository.findByJob(job);

			List<String> resumeList = new ArrayList<String>();
			applierList.forEach(data -> {
				Candidate candidate = this.candidateRepository.findById(data.getCandidates().getId())
						.orElseThrow(() -> new ResourceNotFoundException("Candiate Not Found : " + data.toString()));
				resumeList.add(resumePath + candidate.getResume());
			});

			if (companyEmailTemplateRequest.getTemplateName()
					.equalsIgnoreCase(CompanyEmailTemplateName.TEMPLATE_ONE.name())) {

				reponse.setSubject("Top Candidates for Your " + job.getTitle());

				String htmlContent = """
<div class="text-cancelled" style="margin: 30px 0px 5px 0px; padding: 0px 20px 0px 20px;">
  <p style="margin: 20px 0px 30px 0px; font-size: 15px;">
						                Dear <b>Team</b>,
						                <br><br>
						                Greetings of the day from <a href="https://www.orogoo.com/#/login">Orogoo!</a>
						                <br><br><br>

						                We take pride in being a top HR consulting firm, fully equipped to assist with your needs. We're ready to provide you with resources on a cost-effective basis and we have several highly skilled candidates who match your needs and are eager to work on the current opening <b>${jobTitle}</b>.
						                <br><br>

						                Attached is the refined list of candidate resumes for your review. Should you require more tailored profiles, we encourage you to register your company on <a href="https://www.orogoo.com/#/home">Orogoo!</a> for access to a broader range of qualified candidates. For more relevant profiles you can register your company on
						                <a href="https://www.orogoo.com/#/home">Orogoo!</a>
						                <br><br>

						                For Registering the company on Orogoo
						                <a href="https://www.orogoo.com/#/home/companySignUp">click here</a>.
						                <br><br>
						                Thank you for considering Orogoo for your hiring needs. We look forward to assisting you in finding the perfect candidate for your team.
						            </p>
<hr>
 <p style="margin: 10px 0px 0px 0px; font-size: 15px;">Best regards,</p>
						            <p>The OROGOO Team</p>
						""";

				String htmlContentResp = htmlContent.replace("${jobTitle}", job.getTitle());
	            htmlContentResp = htmlContentResp.replaceAll("\\\\", "").replaceAll("\n", "");
				reponse.setMessage(htmlContentResp);

				return reponse;
			}

		} catch (Exception e) {
			logger.info("CompanyEmailTemplateServiceImpl method getCompanyEmailTemplate " + e.getMessage());
		}
		return reponse;
	}

	@Override
	public List<EmailTemplateResponse> getEmailTemplate() {
		List<CompanyEmailTemplates> companyEmailTemplates = companyEmailTemplateRepository.findAll();
		List<EmailTemplateResponse> resp = new ArrayList<EmailTemplateResponse>();
		companyEmailTemplates.forEach(template -> {
			EmailTemplateResponse temp = new EmailTemplateResponse();
			temp.setId(template.getId());
			temp.setTemplateName(template.getTemplateName().name());
			resp.add(temp);
		});
		return resp;
	}

}

package com.tuespotsolutions.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.JobApplied;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.JobAppliedRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.Candidate;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class ScheduledEmailService {

    @Autowired
    private JobAppliedRepository jobAppliedRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CompanyRepository companyRepository;

    @Value("${file.get.url}")
    private String getBaseUrl;

    @Transactional
    @Scheduled(cron = "0 0 18 * * ?") // Every day at 6PM
    public void sendDailyJobApplicationEmail() {
        try {
            List<JobApplied> jobApplications = jobAppliedRepository.findTodaysAppliedJobs();
            System.out.println(jobApplications);
            if (jobApplications.isEmpty()) {
                return;
            }

            initializeLazyLoadedEntities(jobApplications);

            Map<Long, List<JobApplied>> applicationsByCompany = new HashMap<>();
            for (JobApplied jobApplied : jobApplications) {
                Long companyId = jobApplied.getJob().getCompany().getId();
                applicationsByCompany
                        .computeIfAbsent(companyId, k -> new ArrayList<>())
                        .add(jobApplied);
            }

            List<Map<String, String>> emailContents = new ArrayList<>();
            for (Map.Entry<Long, List<JobApplied>> entry : applicationsByCompany.entrySet()) {
                Long companyId = entry.getKey();
                List<JobApplied> companyJobApplications = entry.getValue();

                Company company = companyRepository.findById(companyId)
                        .orElseThrow(() -> new IllegalStateException("Company not found"));

                String applicationInfo = generateDailyReport(company, companyJobApplications);
                System.out.println(applicationInfo);
                Map<String, String> emailContent = new HashMap<>();
                emailContent.put("email", company.getEmail());
                emailContent.put("subject", "Daily Job Applications Report");
                emailContent.put("message", applicationInfo);
                emailContent.put("emailFlag", ConstantConfiguration.EmailTemplateEnum.DAILY_JOB_APPLY_MAIL.name());

                emailContents.add(emailContent);

            }
            if (!emailContents.isEmpty()) {
                System.out.println("company: "+emailContents);
                String emailListJson = objectMapper.writeValueAsString(emailContents);
                System.out.println("company: "+emailListJson);
                kafkaProducerService.sendEmailList(emailListJson);
            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
    }

    @Transactional
    public void initializeLazyLoadedEntities(List<JobApplied> jobApplications) {
        for (JobApplied jobApplied : jobApplications) {
            Hibernate.initialize(jobApplied.getJob());
            Hibernate.initialize(jobApplied.getJob().getCompany());
            Hibernate.initialize(jobApplied.getCandidates());
        }
    }

    private String generateDailyReport(Company company, List<JobApplied> jobApplications) {
        try {
            InputStream templateStream = getClass().getClassLoader().getResourceAsStream("template/dailyJobApplicationReport.html");

            if (templateStream == null) {
                throw new FileNotFoundException("Template file not found in classpath");
            }

            String templateContent = new String(templateStream.readAllBytes());

            String companyName = company.getName();
            StringBuilder applicationsTable = new StringBuilder();

            for (JobApplied application : jobApplications) {
                Candidate candidate = application.getCandidates();
                String dateString = application.getJob().getCreateOn();  // Get the raw string
                String formattedDate = dateString.split(" ")[0];

                String resumeFileName = candidate.getResume();
                String resumeUrl = getBaseUrl + resumeFileName;

                applicationsTable.append("<tr>")
                        .append("<td>").append(candidate.getName()).append("</td>")
                        .append("<td>").append(candidate.getEmail()).append("</td>")
                        .append("<td>").append(application.getJob().getTitle()).append("</td>")
                        .append("<td><a href='").append(resumeUrl).append("' target='_blank'>View Resume</a></td>")
                        .append("<td>").append(formattedDate).append("</td>")
                        .append("</tr>");
            }

            String reportContent = templateContent
                    .replace("{{company_name}}", companyName)
                    .replace("{{applications_table}}", applicationsTable.toString());

            return reportContent;
        } catch (IOException e) {
            e.printStackTrace();
            return "<p>Error generating the report</p>";
        }
    }

    @Transactional
    @Scheduled(cron = "0 9,18 * * * ?")//Every Day at 9 AM and 6 PM
    public void sendDailyMatchingSkillsJobToCandidates() {
        try {
            List<Candidate> candidates = candidateRepository.findAll();
            System.out.println(candidates);
            List<Map<String, String>> emailContents = new ArrayList<>();

            for (Candidate candidate : candidates) {
                Hibernate.initialize(candidate.getCandidateSkills());
                Hibernate.initialize(candidate.getJobApplieds());

                List<Job> matchingJobs = jobRepository.findJobsByCandidateSkills(candidate.getId());

                if (matchingJobs.isEmpty()) {
                    continue;
                }
                String emailContent = generateCandidateJobReport(candidate, matchingJobs);

                Map<String, String> emailContentMap = Map.of(
                        "email", candidate.getEmail(),
                        "subject", "New Job Opportunities for You",
                        "message", emailContent,
                        "emailFlag", ConstantConfiguration.EmailTemplateEnum.DAILY_JOB_APPLICATION_EMAIL.name()
                );

                emailContents.add(emailContentMap);
            }
            if (!emailContents.isEmpty()) {
                System.out.println("candidate: "+emailContents);
                String emailListJson = objectMapper.writeValueAsString(emailContents);
                System.out.println("candidate: "+emailListJson);
                kafkaProducerService.sendEmailList(emailListJson);
            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
    }

    private String generateCandidateJobReport(Candidate candidate, List<Job> matchingJobs) {
        try {
            InputStream templateStream = getClass().getClassLoader().getResourceAsStream("template/dailySkillBasedJobReport.html");
            if (templateStream == null) {
                throw new FileNotFoundException("Template file not found in classpath");
            }

            String templateContent = new String(templateStream.readAllBytes());
            String reportContent = templateContent.replace("{{candidateName}}", candidate.getName());

            StringBuilder applicationsTable = new StringBuilder();
            for (Job job : matchingJobs) {
                String dateString = job.getCreateOn();
                String formattedDate = dateString.split(" ")[0];
                String publicLink = generatePublicLinkForJob(job);

                applicationsTable.append("<ul>")
                        .append("<li>")
                        .append(formattedDate).append(" - ")
                        .append("<u><a href='").append(publicLink).append("' target='_blank'>")
                        .append(job.getTitle()).append(" - ")
                        .append(job.getSkills()).append(" (")
                        .append(job.getExperience()).append(") - ")
                        .append("</a></u>")
                        .append(job.getLocation())
                        .append("</li>")
                        .append("</ul>");
            }
            reportContent = reportContent.replace("{{applicationsTable}}", applicationsTable.toString());
            return reportContent;
        } catch (IOException e) {
            e.printStackTrace();
            return "<p>Error generating the report</p>";
        }
    }

    private String generatePublicLinkForJob(Job job) {
        String baseUrl = "https://www.orogoo.com/#/home/jobsearch/";
        String titleWithSuffix = job.getTitle() + "-jobs";
        String encodedTitle = Base64.getEncoder().encodeToString(titleWithSuffix.getBytes());
        encodedTitle = encodedTitle.replace("=", "");
        String jobUrl = baseUrl + encodedTitle + "/jobdetail/" + job.getId();
        return jobUrl;
    }
}


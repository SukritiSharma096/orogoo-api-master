package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.models.AdminDashboardCountModel;
import com.tuespotsolutions.models.CandidatePieChart;
import com.tuespotsolutions.models.CompanyPieChart;
import com.tuespotsolutions.models.FiltersPieChart;
import com.tuespotsolutions.models.JobDetailPieChart;
import com.tuespotsolutions.models.PackagesPieChart;
import com.tuespotsolutions.models.PaymentGatewayPieChart;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.CompanyRepository;
import com.tuespotsolutions.repository.FilterRepository;
import com.tuespotsolutions.repository.JobRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.PaymentGatwaysRespository;
import com.tuespotsolutions.service.AdminDashboardCountService;

@Service
public class AdminDashboardCountServiceImpl implements AdminDashboardCountService{

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private CompanyRepository companyRepository;
	
	@Autowired
	private CandidateRepository candidateRepository;
	
	@Autowired
	private PaymentGatwaysRespository paymentGatwaysRespository;
	
	@Autowired 
	private PackagesRepository packagesRepository;
	
	@Autowired
	private FilterRepository filterRepository;
	
	@Override
	public AdminDashboardCountModel getAdminDashboardCount() {
		
		long countOfActiveJobs = this.jobRepository.countByStatus(true);
		long countOfInActiveJobs = this.jobRepository.countByStatus(false);
		
		long countOfActiveCompanies = companyRepository.countByStatus(true);
		long countOfInActiveCompanies = companyRepository.countByStatus(false);
		
		long countOfActiveCandidate = candidateRepository.countByStatus(true);
		long countOfInActiveCandidate = candidateRepository.countByStatus(false);
		
		long countOfActivePaymentGateways = paymentGatwaysRespository.countByStatus(true);
		long countOfInActivePaymentGateways = paymentGatwaysRespository.countByStatus(false);
		
		long countOfActivePackages = packagesRepository.countByStatus(true);
		long countOfInActivePackages = packagesRepository.countByStatus(false);
		
		long countOfActiveFilters = filterRepository.countByStatus(true);
		long countOfInActiveFilters = filterRepository.countByStatus(false);
		
		
		List<JobDetailPieChart> jobDetailPieChart = new ArrayList<JobDetailPieChart>();
		
		JobDetailPieChart activeJob = new JobDetailPieChart();
		activeJob.setName("Active");
		activeJob.setColor("green");
		activeJob.setValue(countOfActiveJobs);
		
		JobDetailPieChart inActiveJob = new JobDetailPieChart();
		inActiveJob.setName("Inactive");
		inActiveJob.setColor("red");
		inActiveJob.setValue(countOfInActiveJobs);
		jobDetailPieChart.add(activeJob);
		jobDetailPieChart.add(inActiveJob);
		
		
		
		List<CompanyPieChart> companyPieChartCount = new ArrayList<CompanyPieChart>();
		CompanyPieChart activeCompany = new CompanyPieChart();
		activeCompany.setColor("green");
		activeCompany.setName("Active");
		activeCompany.setValue(countOfActiveCompanies);
		
		CompanyPieChart InActiveCompany = new CompanyPieChart();
		InActiveCompany.setColor("red");
		InActiveCompany.setName("Inactive");
		InActiveCompany.setValue(countOfInActiveCompanies);
		
		companyPieChartCount.add(activeCompany);
		companyPieChartCount.add(InActiveCompany);
		
		List<CandidatePieChart> candidatePieCharts = new ArrayList<CandidatePieChart>();
		CandidatePieChart activeCandidate = new CandidatePieChart();
		activeCandidate.setColor("green");
		activeCandidate.setName("Active");
		activeCandidate.setValue(countOfActiveCandidate);
		
		CandidatePieChart inActiveCandidate = new CandidatePieChart();
		inActiveCandidate.setColor("red");
		inActiveCandidate.setName("Inactive");
		inActiveCandidate.setValue(countOfInActiveCandidate);
		
		candidatePieCharts.add(activeCandidate);
		candidatePieCharts.add(inActiveCandidate);
		
		List<PaymentGatewayPieChart> paymentGatewayPieCharts = new ArrayList<PaymentGatewayPieChart>();
		PaymentGatewayPieChart activePaymentGateway = new PaymentGatewayPieChart();
		activePaymentGateway.setColor("Active");
		activePaymentGateway.setName("green");
		activePaymentGateway.setValue(countOfActivePaymentGateways);
		PaymentGatewayPieChart inActivePaymentGateway = new PaymentGatewayPieChart();
		inActivePaymentGateway.setColor("Inactive");
		inActivePaymentGateway.setName("red");
		inActivePaymentGateway.setValue(countOfInActivePaymentGateways);
		paymentGatewayPieCharts.add(activePaymentGateway);
		paymentGatewayPieCharts.add(inActivePaymentGateway);
		
	    List<PackagesPieChart> packagesPieCharts = new ArrayList<PackagesPieChart>();
	    PackagesPieChart activePackages = new PackagesPieChart();
	    activePackages.setColor("Active");
	    activePackages.setName("green");
	    activePackages.setValue(countOfActivePackages);
	    PackagesPieChart inActivePackages = new PackagesPieChart();
	    inActivePackages.setColor("Inactive");
	    inActivePackages.setName("red");
	    inActivePackages.setValue(countOfInActivePackages);
	    
	    packagesPieCharts.add(activePackages);
	    packagesPieCharts.add(inActivePackages);
	    
	    
		List<FiltersPieChart> filtersPieCharts = new ArrayList<FiltersPieChart>();
		FiltersPieChart activeFilters = new FiltersPieChart();
		activeFilters.setColor("Active");
		activeFilters.setName("green");
		activeFilters.setValue(countOfActiveFilters);
		    
		FiltersPieChart inActiveFilters = new FiltersPieChart();
		inActiveFilters.setColor("Inactive");
		inActiveFilters.setName("red");
		inActiveFilters.setValue(countOfInActiveFilters);
		
		filtersPieCharts.add(activeFilters);
		filtersPieCharts.add(inActiveFilters);
		
		AdminDashboardCountModel adminDashboardCount = new AdminDashboardCountModel();
		adminDashboardCount.setJobPieChart(jobDetailPieChart);
		adminDashboardCount.setCompanyPieCharts(companyPieChartCount);
		adminDashboardCount.setCandidatePieCharts(candidatePieCharts);
		adminDashboardCount.setPackagesPieCharts(packagesPieCharts);
		adminDashboardCount.setPaymentGatewayPieCharts(paymentGatewayPieCharts);
		adminDashboardCount.setFiltersPieCharts(filtersPieCharts);		
		
		return adminDashboardCount;
	}

}

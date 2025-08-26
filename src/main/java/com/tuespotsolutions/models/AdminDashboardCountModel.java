package com.tuespotsolutions.models;

import java.util.List;

import lombok.Data;

@Data
public class AdminDashboardCountModel {

	private List<JobDetailPieChart> jobPieChart;
	
	private List<CandidatePieChart> candidatePieCharts;
	
	private List<CompanyPieChart> companyPieCharts;
	
	private List<PaymentGatewayPieChart> paymentGatewayPieCharts;
	
	private List<PackagesPieChart> packagesPieCharts;
	
	private List<FiltersPieChart> filtersPieCharts;
	
}

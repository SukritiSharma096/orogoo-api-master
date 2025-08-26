package com.tuespotsolutions.models;

public class CompanyIdModel {

	private long companyId;
	private String companyName;
	public long getCompanyId() {
		return companyId;
	}
	public void setCompanyId(long companyId) {
		this.companyId = companyId;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	@Override
	public String toString() {
		return "CompanyIdModel [companyId=" + companyId + ", companyName=" + companyName + "]";
	}
	public CompanyIdModel() {
		super();
		// TODO Auto-generated constructor stub
	}
	public CompanyIdModel(long companyId, String companyName) {
		super();
		this.companyId = companyId;
		this.companyName = companyName;
	}
	
	
}

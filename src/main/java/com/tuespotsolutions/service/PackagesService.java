package com.tuespotsolutions.service;

import java.util.List;
import java.util.Map;

import com.tuespotsolutions.models.*;

public interface PackagesService {

	public PackagesResponse savePackages(PackagesRequest packagesRequest);
	
	public Map<String, String> updatePackages(List<PackagesRequest> packagesRequest);
	
	public PackagesResponseWithPagination findAllPackages(int page, int size);
	
	public PackagesResponse findByPackagesId(Long packageId);
	
	public void deletePackage(Long packageId);
	
	public PackagesResponseWithPagination findPackagesByCompany(int page, int size);
	
	public PackagesResponseWithPagination findPackagesByCandidate(int page, int size);
	
	public List<PackagesResponse> findCompanyPackagesForWesite(); 
	
	public List<PackagesResponse> findCandidatePackagesForWesite();

	public Map<String, String> updateDefaultPackage(PackageUpdate packageUpdate);

	public Map<String, String> updatePackageStatus(PackageStatus packageStatus);
}

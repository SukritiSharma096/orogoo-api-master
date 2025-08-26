package com.tuespotsolutions.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.tuespotsolutions.customexception.InvalidDefaultPacakges;
import com.tuespotsolutions.customexception.InvalidMobileNumberException;
import com.tuespotsolutions.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.email.service.EmailServiceImpl;
import com.tuespotsolutions.entity.AssignedPackages;
import com.tuespotsolutions.entity.PackageDiscription;
import com.tuespotsolutions.entity.Packages;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.models.PackageDiscriptionResponse;
import com.tuespotsolutions.models.PackageWithActiveStatusListForCompany;
import com.tuespotsolutions.models.PackagesRequest;
import com.tuespotsolutions.models.PackagesResponse;
import com.tuespotsolutions.models.PackagesResponseWithPagination;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.PackagesService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
@EnableScheduling
public class PackagesServiceImpl implements PackagesService {

	@Autowired
	PackagesRepository packagesRepository;

	@Autowired
	AssignedPackagesRepository assignedPackagesRepository;
	
	@Autowired
	EmailServiceImpl emailServiceImpl;
	
	@Autowired
	UserRepository userRepository;

	@Override
	public PackagesResponse savePackages(PackagesRequest packagesRequest) {
		PackagesResponse packagesResponse = new PackagesResponse();
    try {
		java.util.Date utilDate = new java.util.Date();
		Timestamp ts = new Timestamp(utilDate.getTime());
		java.sql.Date sqlDate = new java.sql.Date(ts.getTime());
		if(packagesRequest.isCompany() && packagesRequest.isCandidate()){
			throw new InvalidDefaultPacakges("Both Candidate and Company can't be true");
		}
		Packages packages = new Packages();
		packages.setCandidate(packagesRequest.isCandidate());
		packages.setCompany(packagesRequest.isCompany());
		packages.setCreatedOn(sqlDate);
		packages.setCreatedBy(packagesRequest.getUserId());
		packages.setDays(packagesRequest.getDays());
		packages.setDiscount(packagesRequest.getDiscount());
		packages.setModifiedBy(packagesRequest.getUserId());
		packages.setModifiedOn(sqlDate);
		packages.setName(packagesRequest.getName());
		packages.setPrice(packagesRequest.getPrice());
		packages.setType(packagesRequest.getType());
		packages.setStatus(false);
		packages.setDefaultPackage(false);
		Packages save = this.packagesRepository.save(packages);
		packagesResponse.setCandidate(save.isCandidate());
		packagesResponse.setCompany(save.isCompany());
		packagesResponse.setDays(save.getDays());
		packagesResponse.setDiscount(save.getDiscount());
		packagesResponse.setId(save.getId());
		packagesResponse.setName(save.getName());
		packagesResponse.setPrice(save.getPrice());
		packagesResponse.setType(save.getType());
		packagesResponse.setStatus(save.isStatus());
		packagesResponse.setDefaultPackage(save.isDefaultPackage());
		
		} catch (Exception e) {
	     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		 throw new InvalidDefaultPacakges(e.getMessage());
		}
		return packagesResponse;
	}

	@Override
	public Map<String, String> updatePackages(List<PackagesRequest> packageRequest) {
		Map<String, String> resp = new HashMap<String, String>();
		try {
		java.util.Date utilDate = new java.util.Date();
		Timestamp ts = new Timestamp(utilDate.getTime());
		java.sql.Date sqlDate = new java.sql.Date(ts.getTime());
			packageRequest.forEach(packagesRequest->{
			if(packagesRequest.isCandidate() && packagesRequest.isCompany()){
				throw new InvalidDefaultPacakges("Both Candidate and Company can't be true");
			}
			Packages packages = this.packagesRepository.findById(packagesRequest.getId())
					.orElseThrow(() -> new ResourceNotFoundException("Package Not Found"));
			packages.setCandidate(packagesRequest.isCandidate());
			packages.setCompany(packagesRequest.isCompany());
			packages.setCreatedBy(packagesRequest.getUserId());
			packages.setDays(packagesRequest.getDays());
			packages.setDiscount(packagesRequest.getDiscount());
			packages.setModifiedBy(packagesRequest.getUserId());
			packages.setModifiedOn(sqlDate);
			packages.setName(packagesRequest.getName());
			packages.setPrice(packagesRequest.getPrice());
			packages.setType(packagesRequest.getType());
			packages.setStatus(packagesRequest.isStatus());
			packages.setDefaultPackage(packagesRequest.isDefaultPackage());
			Packages save = this.packagesRepository.save(packages);
		});

		resp.put("message", "package updated successfully");
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			throw new InvalidDefaultPacakges(e.getMessage());
		}
		return resp;
	}

	@Override
	public PackagesResponseWithPagination findAllPackages(int page, int size) {
		PackagesResponseWithPagination packagesResponseWithPagination = new PackagesResponseWithPagination();
		try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<Packages> findAll = this.packagesRepository.findAll(pageable);
		List<Packages> content = findAll.getContent();
		List<PackagesResponse> packagesResponses = new ArrayList<PackagesResponse>();
		content.forEach(data -> {
			PackagesResponse packagesResponse = new PackagesResponse();
			packagesResponse.setCandidate(data.isCandidate());
			packagesResponse.setCompany(data.isCompany());
			packagesResponse.setDays(data.getDays());
			packagesResponse.setDiscount(data.getDiscount());
			packagesResponse.setId(data.getId());
			packagesResponse.setName(data.getName());
			packagesResponse.setPrice(data.getPrice());
			packagesResponse.setType(data.getType());
			packagesResponse.setStatus(data.isStatus());
			packagesResponse.setDefaultPackage(data.isDefaultPackage());
			List<PackageDiscription> packageDiscriptions = data.getPackageDiscriptions();
			List<PackageDiscriptionResponse> discriptionResponses = new ArrayList<PackageDiscriptionResponse>();
			packageDiscriptions.forEach(disc -> {
				PackageDiscriptionResponse discriptionResponse = new PackageDiscriptionResponse();
				discriptionResponse.setId(disc.getId());
				discriptionResponse.setDescription(disc.getDescription());
				discriptionResponse.setPackageId(disc.getPackages().getId());
				discriptionResponses.add(discriptionResponse);
			});
			packagesResponses.add(packagesResponse);
			packagesResponse.setDiscription(discriptionResponses);
		});

		packagesResponseWithPagination.setContent(packagesResponses);
		packagesResponseWithPagination.setLastPage(findAll.isLast());
		packagesResponseWithPagination.setPageNumber(findAll.getNumber());
		packagesResponseWithPagination.setPageSize(findAll.getSize());
		packagesResponseWithPagination.setTotalElement(findAll.getTotalElements());
		packagesResponseWithPagination.setTotalPages(findAll.getTotalPages());
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return packagesResponseWithPagination;
	}

	@Override
	public PackagesResponse findByPackagesId(Long packageId) {
		PackagesResponse packagesResponse = new PackagesResponse();
		try {
		Packages packages = this.packagesRepository.findById(packageId).orElseThrow(
				() -> new ResourceNotFoundException("Package is not exist with package id : " + packageId));
		packagesResponse.setCandidate(packages.isCandidate());
		packagesResponse.setCompany(packages.isCompany());
		packagesResponse.setDays(packages.getDays());
		packagesResponse.setDiscount(packages.getDiscount());
		packagesResponse.setId(packages.getId());
		packagesResponse.setName(packages.getName());
		packagesResponse.setPrice(packages.getPrice());
		packagesResponse.setType(packages.getType());
		packagesResponse.setStatus(packages.isStatus());
		packagesResponse.setDefaultPackage(packages.isDefaultPackage());
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return packagesResponse;
	}

	@Override
	public void deletePackage(Long packageId) {
		try {
		Packages packages = this.packagesRepository.findById(packageId).orElseThrow(
				() -> new ResourceNotFoundException("Package is not exist with package id : " + packageId));
		this.packagesRepository.delete(packages);
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

	}

	@Override
	public PackagesResponseWithPagination findPackagesByCompany(int page, int size) {
		PackagesResponseWithPagination packagesResponseWithPagination = new PackagesResponseWithPagination();
		try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<Packages> findByCompany = this.packagesRepository.findByCompany(pageable, true);
		List<Packages> content = findByCompany.getContent();
		List<PackagesResponse> packagesResponses = new ArrayList<PackagesResponse>();
		content.forEach(data -> {
			if(data.isStatus() && !data.isDefaultPackage()) {
			PackagesResponse packagesResponse = new PackagesResponse();
			packagesResponse.setCandidate(data.isCandidate());
			packagesResponse.setCompany(data.isCompany());
			packagesResponse.setDays(data.getDays());
			packagesResponse.setId(data.getId());
			packagesResponse.setName(data.getName());
			packagesResponse.setPrice(data.getPrice());
			packagesResponse.setType(data.getType());
			packagesResponse.setStatus(data.isStatus());
			packagesResponse.setDefaultPackage(data.isDefaultPackage());
			List<PackageDiscription> packageDiscriptions = data.getPackageDiscriptions();
			if (!packageDiscriptions.isEmpty()) {
				List<PackageDiscriptionResponse> discriptionResponses = new ArrayList<PackageDiscriptionResponse>();
				packageDiscriptions.forEach(disc -> {
					PackageDiscriptionResponse discriptionResponse = new PackageDiscriptionResponse();
					discriptionResponse.setId(disc.getId());
					discriptionResponse.setDescription(disc.getDescription());
					discriptionResponse.setPackageId(disc.getPackages().getId());
					discriptionResponses.add(discriptionResponse);
				});
				packagesResponse.setDiscription(discriptionResponses);
			}

			packagesResponses.add(packagesResponse);
			}
		});
		packagesResponseWithPagination.setContent(packagesResponses);
		packagesResponseWithPagination.setLastPage(findByCompany.isLast());
		packagesResponseWithPagination.setPageNumber(findByCompany.getNumber());
		packagesResponseWithPagination.setPageSize(findByCompany.getSize());
		packagesResponseWithPagination.setTotalElement(findByCompany.getTotalElements());
		packagesResponseWithPagination.setTotalPages(findByCompany.getTotalPages());
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return packagesResponseWithPagination;
	}

	@Override
	public PackagesResponseWithPagination findPackagesByCandidate(int page, int size) {
		PackagesResponseWithPagination packagesResponseWithPagination = new PackagesResponseWithPagination();
        try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<Packages> findByCompany = this.packagesRepository.findByCandidate(pageable, true);
		List<Packages> content = findByCompany.getContent();
		List<PackagesResponse> packagesResponses = new LinkedList<PackagesResponse>();
		content.forEach(data -> {
			if(data.isStatus() && !data.isDefaultPackage()) {
			PackagesResponse packagesResponse = new PackagesResponse();
			packagesResponse.setCandidate(data.isCandidate());
			packagesResponse.setCompany(data.isCompany());
			packagesResponse.setDays(data.getDays());
			packagesResponse.setDiscount(data.getDiscount());
			packagesResponse.setId(data.getId());
			packagesResponse.setName(data.getName());
			packagesResponse.setPrice(data.getPrice());
			packagesResponse.setType(data.getType());
			packagesResponse.setStatus(data.isStatus());
			packagesResponse.setDefaultPackage(data.isDefaultPackage());
			List<PackageDiscription> packageDiscriptions = data.getPackageDiscriptions();
			if (!packageDiscriptions.isEmpty()) {
				List<PackageDiscriptionResponse> discriptionResponses = new ArrayList<PackageDiscriptionResponse>();
				packageDiscriptions.forEach(disc -> {
					PackageDiscriptionResponse discriptionResponse = new PackageDiscriptionResponse();
					discriptionResponse.setId(disc.getId());
					discriptionResponse.setDescription(disc.getDescription());
					discriptionResponse.setPackageId(disc.getPackages().getId());
					discriptionResponses.add(discriptionResponse);
				});
				packagesResponse.setDiscription(discriptionResponses);
			}
			packagesResponses.add(packagesResponse);
			}
		});
		packagesResponseWithPagination.setContent(packagesResponses);
		packagesResponseWithPagination.setLastPage(findByCompany.isLast());
		packagesResponseWithPagination.setPageNumber(findByCompany.getNumber());
		packagesResponseWithPagination.setPageSize(findByCompany.getSize());
		packagesResponseWithPagination.setTotalElement(findByCompany.getTotalElements());
		packagesResponseWithPagination.setTotalPages(findByCompany.getTotalPages());
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return packagesResponseWithPagination;

	}

	@Override
	public List<PackagesResponse> findCompanyPackagesForWesite() {
		List<PackagesResponse> packagesResponses = new ArrayList<PackagesResponse>();
        try {
		List<Packages> findByCompany = this.packagesRepository.findByCompany(true);

		System.err.println(findByCompany);


		findByCompany.forEach(data -> {
			if(data.isStatus() && !data.isDefaultPackage()) {
			PackagesResponse packagesResponse = new PackagesResponse();
			packagesResponse.setCandidate(data.isCandidate());
			packagesResponse.setCompany(data.isCompany());
			packagesResponse.setDays(data.getDays());
			packagesResponse.setDiscount(data.getDiscount());
			packagesResponse.setId(data.getId());
			packagesResponse.setName(data.getName());
			packagesResponse.setPrice(data.getPrice());
			packagesResponse.setType(data.getType());
			packagesResponse.setStatus(data.isStatus());
			packagesResponse.setDefaultPackage(data.isDefaultPackage());
			List<PackageDiscription> packageDiscriptions = data.getPackageDiscriptions();
			if (!packageDiscriptions.isEmpty()) {
				List<PackageDiscriptionResponse> discriptionResponses = new ArrayList<PackageDiscriptionResponse>();
				packageDiscriptions.forEach(disc -> {
					PackageDiscriptionResponse discriptionResponse = new PackageDiscriptionResponse();
					discriptionResponse.setId(disc.getId());
					discriptionResponse.setDescription(disc.getDescription());
					discriptionResponse.setPackageId(disc.getPackages().getId());
					discriptionResponses.add(discriptionResponse);
				});
				packagesResponse.setDiscription(discriptionResponses);
			}
			packagesResponses.add(packagesResponse);
			}
		});
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return packagesResponses;
	}

	@Override
	public List<PackagesResponse> findCandidatePackagesForWesite() {
		List<PackagesResponse> packagesResponses = new ArrayList<PackagesResponse>();
		try {
		List<Packages> findByCandidate = this.packagesRepository.findByCandidate(true);
		findByCandidate.forEach(data -> {
			if(data.isStatus()&& !data.isDefaultPackage()) {
			PackagesResponse packagesResponse = new PackagesResponse();
			packagesResponse.setCandidate(data.isCandidate());
			packagesResponse.setCompany(data.isCompany());
			packagesResponse.setDays(data.getDays());
			packagesResponse.setDiscount(data.getDiscount());
			packagesResponse.setId(data.getId());
			packagesResponse.setName(data.getName());
			packagesResponse.setPrice(data.getPrice());
			packagesResponse.setType(data.getType());
			packagesResponse.setStatus(data.isStatus());
			packagesResponse.setDefaultPackage(data.isDefaultPackage());
			List<PackageDiscription> packageDiscriptions = data.getPackageDiscriptions();
			if (!packageDiscriptions.isEmpty()) {
				List<PackageDiscriptionResponse> discriptionResponses = new ArrayList<PackageDiscriptionResponse>();
				packageDiscriptions.forEach(disc -> {
					PackageDiscriptionResponse discriptionResponse = new PackageDiscriptionResponse();
					discriptionResponse.setId(disc.getId());
					discriptionResponse.setDescription(disc.getDescription());
					discriptionResponse.setPackageId(disc.getPackages().getId());
					discriptionResponses.add(discriptionResponse);
				});
				packagesResponse.setDiscription(discriptionResponses);
			}
			packagesResponses.add(packagesResponse);
			}
		});
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return packagesResponses;
	}
	
	//@Scheduled(cron = "0 9 * * * *")
	public String sendMailOnExpirePackage() {
		try {
		List<AssignedPackages> packageDetail = this.assignedPackagesRepository.findPackagesWithPendingDaysLessThanOrEqualTo3();
		
		packageDetail.forEach((item)->{
		
			User user = this.userRepository.findById(item.getUserId()).get();
			 Packages packages = this.packagesRepository.findById(item.getPackageId()).orElseThrow(()-> new ResourceNotFoundException("Package Not Found with id : "+item.getPackageId()));
			 // due to incorrect mail addresses. We have to sending mail.
			//this.emailServiceImpl.sendEmailMessageOnPackageExpire(user.getEmail(),item.getEndDate(),user.getApplicantName(), packages.getName());
		});	
		
		} catch (Exception e) {
		     MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return "mail send successfullyy!";
		
	}

	@Override
	public Map<String, String> updateDefaultPackage(PackageUpdate packageUpdate) {
		Map<String, String> resp = new HashMap<>();

		if (packageUpdate.isCandidate() && packageUpdate.isCompany() && packageUpdate.isDefaultPackage()) {
			throw new InvalidDefaultPacakges("Please select only one. Either Candidate or Company should be true, not both.");
		}

		try {
			List<Packages> allPackages = this.packagesRepository.findAll();

			Optional<Packages> packages = this.packagesRepository.findById(packageUpdate.getId());


				if (packageUpdate.isCandidate()) {

					allPackages.stream()
							.filter(p -> p.isCandidate() && p.isDefaultPackage())
							.forEach(p -> {
								p.setDefaultPackage(false);
								this.packagesRepository.save(p);
							});
				}

				if (packageUpdate.isCompany()) {
					allPackages.stream()
							.filter(p -> p.isCompany() && p.isDefaultPackage())
							.forEach(p -> {
								p.setDefaultPackage(false);
								this.packagesRepository.save(p);
							});
				}

				packages.ifPresent(p -> {
					if ((packageUpdate.isCandidate() && p.isCandidate()) || (packageUpdate.isCompany() && p.isCompany())) {
						p.setDefaultPackage(packageUpdate.isDefaultPackage());
						this.packagesRepository.save(p);
					}
				});


			resp.put("status", "success");
			resp.put("message", "Package update successful.");
			return resp;

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			throw new InvalidDefaultPacakges(" Package updation Error.");
		}
    }


	public Map<String, String> updatePackageStatus(PackageStatus packageStatus) {
		Map<String, String> resp = new HashMap<>();
		try {

			Optional<Packages> packages = this.packagesRepository.findById(packageStatus.getId());

			if(packages.isPresent()){
				Packages packageToUpdate = packages.get();

				if(packageToUpdate.isDefaultPackage()){
					throw new InvalidDefaultPacakges("Default Package Status Can't be False");
				}else{
					packageToUpdate.setStatus(packageStatus.isStatus());

					this.packagesRepository.save(packageToUpdate);
				}

			}
			resp.put("status", "success");
			resp.put("message", "Package Status successful.");
			return resp;

		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			throw new InvalidDefaultPacakges(e.getMessage());
		}
    }

}
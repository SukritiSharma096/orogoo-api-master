package com.tuespotsolutions.service.impl;

import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.repository.*;
import com.tuespotsolutions.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.AssignedPackages;
import com.tuespotsolutions.entity.BuyPackageByQrCodeScanner;
import com.tuespotsolutions.entity.Packages;
import com.tuespotsolutions.entity.PaymentGateways;
import com.tuespotsolutions.entity.Transcation;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.models.Payment;
import com.tuespotsolutions.models.PaymentGatewaysRequest;
import com.tuespotsolutions.models.PaymentResponse;
import com.tuespotsolutions.models.QrCodePaymentListForApproval;
import com.tuespotsolutions.models.QrCodeRequest;
import com.tuespotsolutions.models.QrCodeResponse;
import com.tuespotsolutions.models.QrCodeResponseList;
import com.tuespotsolutions.models.TransactionResponse;
import com.tuespotsolutions.models.Transactions;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.BuyPackageByQrCodeScannerRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.PaymentGatwaysRespository;
import com.tuespotsolutions.repository.TranscationRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.PaymentGatwaysService;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.FileUpload;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;
import com.tuespotsolutions.util.QRCodeGenerator;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Service
public class PaymentGatwaysServiceImpl implements PaymentGatwaysService {

	@Autowired
	private PaymentGatwaysRespository paymentGatwaysRespository;

	@Autowired
	private TranscationRepository transcationRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PackagesRepository packagesRepository;

	@Autowired
	private AssignedPackagesRepository assignedPackagesRepository;
	
	@Autowired
	private BuyPackageByQrCodeScannerRepository buyPackageByQrCodeScannerRepository;

	@Value("${file.upload.path}")
	private String fileUploadUrl;

	@Value("${file.get.url}")
	private String downloadResume;
	
	@Value("${payment.gateway}")
	private String paymentUrl;
	
	@Value("${qr.code.generator.url}")
	private String qrCodeGeneratorUrl;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${application.bucket.name}")
	private String bucketName;

	private static final DecimalFormat df = new DecimalFormat("0.00");

	@Override
	public PaymentGatewaysRequest postPaymentGatway(PaymentGatewaysRequest gatewaysRequest) {
		PaymentGatewaysRequest response = new PaymentGatewaysRequest();
        try {
			// Check if the Storage Preference is active (either LOCAL or S3)
			boolean isS3Active = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.S3, true)
					.isPresent();
			boolean isLocalActive = uploadStoragePreferenceRepository
					.findByStorageTypeAndIsActive(StorageType.LOCAL, true)
					.isPresent();

			java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);

		String pattern = "MM/dd/yyyy HH:mm:ss";
		// Create an instance of SimpleDateFormat used for formatting
		// the string representation of date according to the chosen pattern
		DateFormat df = new SimpleDateFormat(pattern);
		String format = df.format(utilDate);
		Date nowDate = new Date();
		try {
			nowDate = timeStamp.parse(format);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		PaymentGateways paymentGateways = new PaymentGateways();
		paymentGateways.setPaymentGatewayUrl(gatewaysRequest.getPaymentGatewayUrl());
		paymentGateways.setCreatedOn(nowDate);
		paymentGateways.setModifiedOn(nowDate);
		paymentGateways.setPaymentGatwayName(gatewaysRequest.getPaymentGatwayName());
		if (gatewaysRequest.getPaymentGatwayLogo().contains("data:image")) {
			if (isS3Active)
			{
				String fileLogoUrl = fileUploadS3.uploadFileToS3(gatewaysRequest.getPaymentGatwayLogo(), bucketName);
				paymentGateways.setPaymentGatwayLogo(fileLogoUrl);
				paymentGateways.setStorage(StorageType.S3.name());
			} else if (isLocalActive) {
				String uploadFile = FileUpload.uploadFile(gatewaysRequest.getPaymentGatwayLogo(), fileUploadUrl);
				paymentGateways.setPaymentGatwayLogo(uploadFile);
				paymentGateways.setStorage(StorageType.LOCAL.name());
			}else {
				throw new InvalidFileFormatException("Invalid Storage Configuration");
			}
		} else {
			paymentGateways.setPaymentGatwayLogo("");
		}

		paymentGateways.setStatus(false);
		PaymentGateways save = this.paymentGatwaysRespository.save(paymentGateways);

		response.setId(save.getId());
		paymentGateways.setPaymentGatewayUrl(save.getPaymentGatewayUrl());
		response.setCreatedOn(save.getCreatedOn());
		response.setModifiedOn(save.getModifiedOn());
		response.setPaymentGatwayName(save.getPaymentGatwayName());
		response.setPaymentGatwayLogo(save.getPaymentGatwayLogo());
		response.setStatus(save.getStatus());
		
		} catch (Exception e) {
           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public PaymentGatewaysRequest updatePaymentGatway(PaymentGatewaysRequest gatewaysRequest) {
		PaymentGatewaysRequest response = new PaymentGatewaysRequest();
         try {
			 // Check if the Storage Preference is active (either LOCAL or S3)
			 boolean isS3Active = uploadStoragePreferenceRepository
					 .findByStorageTypeAndIsActive(StorageType.S3, true)
					 .isPresent();
			 boolean isLocalActive = uploadStoragePreferenceRepository
					 .findByStorageTypeAndIsActive(StorageType.LOCAL, true)
					 .isPresent();

		PaymentGateways paymentGateways = this.paymentGatwaysRespository.findById(gatewaysRequest.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Payment Gateway Not Foud !!"));

		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);

		String pattern = "MM/dd/yyyy HH:mm:ss";
		// Create an instance of SimpleDateFormat used for formatting
		// the string representation of date according to the chosen pattern
		DateFormat df = new SimpleDateFormat(pattern);
		String format = df.format(utilDate);
		Date nowDate = new Date();
		try {
			nowDate = timeStamp.parse(format);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		paymentGateways.setPaymentGatewayUrl(gatewaysRequest.getPaymentGatewayUrl());
		paymentGateways.setModifiedOn(nowDate);
		paymentGateways.setPaymentGatwayName(gatewaysRequest.getPaymentGatwayName());
		if (gatewaysRequest.getPaymentGatwayLogo().contains("data:image")) {
			if (isS3Active)
			{
				String fileLogoUrl = fileUploadS3.uploadFileToS3(gatewaysRequest.getPaymentGatwayLogo(), bucketName);
				paymentGateways.setPaymentGatwayLogo(fileLogoUrl);
				paymentGateways.setStorage(StorageType.S3.name());
			} else if (isLocalActive) {
				String uploadFile = FileUpload.uploadFile(gatewaysRequest.getPaymentGatwayLogo(), fileUploadUrl);
				paymentGateways.setPaymentGatwayLogo(uploadFile);
				paymentGateways.setStorage(StorageType.LOCAL.name());
			}else {
				throw new InvalidFileFormatException("Invalid Storage Configuration");
			}
		}
		paymentGateways.setStatus(gatewaysRequest.getStatus());
		PaymentGateways save = this.paymentGatwaysRespository.save(paymentGateways);

		response.setId(save.getId());
		response.setCreatedOn(save.getCreatedOn());
		response.setModifiedOn(save.getModifiedOn());
		paymentGateways.setPaymentGatewayUrl(save.getPaymentGatewayUrl());
		response.setPaymentGatwayName(save.getPaymentGatwayName());
		response.setPaymentGatwayLogo(save.getPaymentGatwayLogo());
		response.setStatus(save.getStatus());
		
 		} catch (Exception e) {
 	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
 		}
		return response;
	}

	@Override
	public List<PaymentGatewaysRequest> findAllPaymentGatewayList() {
		List<PaymentGatewaysRequest> responseList = new ArrayList<PaymentGatewaysRequest>();
		try {
		List<PaymentGateways> findAll = this.paymentGatwaysRespository.findAll(Sort.by(Sort.Direction.DESC, "id"));
		findAll.forEach(data -> {
			PaymentGatewaysRequest response = new PaymentGatewaysRequest();
			response.setId(data.getId());
			response.setCreatedOn(data.getCreatedOn());
			response.setModifiedOn(data.getModifiedOn());
			response.setPaymentGatewayUrl(data.getPaymentGatewayUrl());
			response.setPaymentGatwayName(data.getPaymentGatwayName());
			if(data.getStorage() != null && data.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3( data.getPaymentGatwayLogo());
				response.setPaymentGatwayLogo(fileLogoUrl);
			}else {
				response.setPaymentGatwayLogo(downloadResume + data.getPaymentGatwayLogo());
			}
			response.setStatus(data.getStatus());
			responseList.add(response);
		});
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return responseList;
	}

	@Override
	public PaymentGatewaysRequest findByIdPaymentGateway(Long id) {
		PaymentGatewaysRequest response = new PaymentGatewaysRequest();
		try {
		PaymentGateways gateways = this.paymentGatwaysRespository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Payment Gateway Not Foud !!"));
		response.setId(gateways.getId());
		response.setCreatedOn(gateways.getCreatedOn());
		response.setModifiedOn(gateways.getModifiedOn());
		response.setPaymentGatewayUrl(gateways.getPaymentGatewayUrl());
		response.setPaymentGatwayName(gateways.getPaymentGatwayName());
		if(gateways.getStorage() != null && gateways.getStorage().equalsIgnoreCase(StorageType.S3.name()))
		{
			String fileLogoUrl = fileUploadS3.downloadFileFromS3( gateways.getPaymentGatwayLogo());
			response.setPaymentGatwayLogo(fileLogoUrl);
		}else {
			response.setPaymentGatwayLogo(downloadResume + gateways.getPaymentGatwayLogo());
		}
		response.setStatus(gateways.getStatus());
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public void deletePaymentGateway(Long id) {
		try {
		PaymentGateways gateways = this.paymentGatwaysRespository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Payment Gateway Not Foud !!"));
		this.paymentGatwaysRespository.delete(gateways);
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public Map<String, String> paymentPacakage(Payment payment) {
		Map<String, String> response = new HashMap<String, String>();
        try {
		df.setRoundingMode(RoundingMode.DOWN);
		String format = df.format(payment.getAmount());

		String transctionId = "instantjob" + System.currentTimeMillis();
		User user = userRepository.findById(payment.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User Not Found !!"));

		Packages packages = packagesRepository.findById(payment.getPlaneId())
				.orElseThrow(() -> new ResourceNotFoundException("Package Not Found"));

		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);

		String pattern = "MM/dd/yyyy HH:mm:ss";
		// Create an instance of SimpleDateFormat used for formatting
		// the string representation of date according to the chosen pattern
		DateFormat dateFormat = new SimpleDateFormat(pattern);
		String currentDate = dateFormat.format(utilDate);
		Date nowDate = new Date();
		try {
			nowDate = timeStamp.parse(currentDate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		Transcation transcation = new Transcation();
		transcation.setModifiedOn(nowDate);
		transcation.setPlaneId(packages.getId());
		transcation.setTransactionId(transctionId);
		transcation.setType(user.getUserType());
		transcation.setUserId(user.getId());
		transcation.setCreatedOn(nowDate);
		Transcation save = this.transcationRepository.save(transcation);

		response.put("status", "1");
		response.put("url",
				paymentUrl+"/hello?amount=" + format + "&currency=INR&name=" + payment.getName()
						+ "&email_id=" + payment.getEmail() + "&contact_number=" + payment.getMobileNumber()
						+ "&transcation_id=" + transctionId + "&id=" + save.getId());
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}



	@Override
	public void updateStatusOfPaymentGateway(String response) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			com.tuespotsolutions.models.phonepe.PaymentResponse paymentResponse = objectMapper.readValue(response, com.tuespotsolutions.models.phonepe.PaymentResponse.class);
			Optional<Transcation> transaction = this.transcationRepository.findByTransactionId(paymentResponse.getData().getTransactionId());
			if (transaction.isPresent()) {
				transaction.get().setTransactionResponse(response);
				this.transcationRepository.save(transaction.get());
			}
		} catch (Exception e) {
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

	}


	@Override
	public List<PaymentGatewaysRequest> findEnabledPaymentGateways() {
		List<PaymentGatewaysRequest> responseList = new ArrayList<PaymentGatewaysRequest>();
		try {
		List<PaymentGateways> findByStatus = this.paymentGatwaysRespository.findByStatus(true);
		findByStatus.forEach(data -> {
			PaymentGatewaysRequest response = new PaymentGatewaysRequest();
			response.setId(data.getId());
			response.setCreatedOn(data.getCreatedOn());
			response.setModifiedOn(data.getModifiedOn());
			response.setPaymentGatewayUrl(data.getPaymentGatewayUrl());
			response.setPaymentGatwayName(data.getPaymentGatwayName());
			if(data.getStorage() != null && data.getStorage().equalsIgnoreCase(StorageType.S3.name()))
			{
				String fileLogoUrl = fileUploadS3.downloadFileFromS3( data.getPaymentGatwayLogo());
				response.setPaymentGatwayLogo(fileLogoUrl);
			}else {
				response.setPaymentGatwayLogo(downloadResume + data.getPaymentGatwayLogo());
			}
			response.setStatus(data.getStatus());
			responseList.add(response);
		});
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return responseList;
	}

	@Override
	public void updateStatusOfPayment(String response) {
		try {
		Gson gson = new Gson();
		String substring = response.substring(5);
		System.out.println("substring : " + substring);
//		 String json = gson.toJson(substring);
		System.out.println("json : " + substring);
		PaymentResponse paymentResponse = gson.fromJson(substring, PaymentResponse.class);

		Transcation transcation = this.transcationRepository
				.findByTransactionId(paymentResponse.getPayment_token().getMtx())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Transaction Not Found with transcationId : " + paymentResponse.getPayment_token().getMtx()));

		java.util.Date utilDate = new java.util.Date();
		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		timeStamp.setTimeZone(istTimeZone);

		String pattern = "MM/dd/yyyy HH:mm:ss";
		// Create an instance of SimpleDateFormat used for formatting
		// the string representation of date according to the chosen pattern
		DateFormat dateFormat = new SimpleDateFormat(pattern);
		String currentDate = dateFormat.format(utilDate);
		Date nowDate = new Date();
		try {
			nowDate = timeStamp.parse(currentDate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		transcation.setModifiedOn(nowDate);
		transcation.setCustomerEmail(paymentResponse.getCustomer().getEmail_id());
		transcation.setTokenTranscationId(paymentResponse.getPayment_token().getId());
		transcation.setCustomerMobileNumber(paymentResponse.getCustomer().getContact_number());
		transcation.setPlaneAmount(paymentResponse.getPayment_token().getAmount());
		transcation.setStatus(paymentResponse.getPayment_token().getStatus());
		transcation.setTransactionResponse(substring);
		Transcation save = this.transcationRepository.save(transcation);


		Packages packages = this.packagesRepository.findById(save.getPlaneId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Package is not exist with packageId : " + save.getPlaneId()));
		User user = this.userRepository.findById(save.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"User is not exist with userId : " + save.getUserId()));
		
		
		 AssignedPackages findByUserId = this.assignedPackagesRepository.findByUserId(user.getId());
		
		 if(findByUserId != null) {
			 	findByUserId.setAssignDate(currentDate);
				Calendar c = Calendar.getInstance();
				c.setTime(new Date()); // Using today's date
				c.add(Calendar.DATE, packages.getDays());
				String endDate = timeStamp.format(c.getTime());
				findByUserId.setEndDate(endDate);
				findByUserId.setAssignedDays(packages.getDays());
				findByUserId.setPendingDays(packages.getDays());
				findByUserId.setPackageId(packages.getId());
				findByUserId.setStatus(true);
				findByUserId.setUserId(user.getId());
				findByUserId.setUserType(user.getUserType());
			    this.assignedPackagesRepository.save(findByUserId);
				
		 }else {
			 
				AssignedPackages assignedPackages = new AssignedPackages();
				assignedPackages.setAssignDate(currentDate);

				Calendar c = Calendar.getInstance();
				c.setTime(new Date()); // Using today's date
				c.add(Calendar.DATE, packages.getDays());
				String endDate = timeStamp.format(c.getTime());

				assignedPackages.setEndDate(endDate);
				assignedPackages.setAssignedDays(packages.getDays());
				assignedPackages.setPendingDays(packages.getDays());
				assignedPackages.setPackageId(packages.getId());
				assignedPackages.setStatus(true);
				assignedPackages.setUserId(user.getId());
				assignedPackages.setUserType(user.getUserType());
				this.assignedPackagesRepository.save(assignedPackages);
		 }	
			} catch (Exception e) {
		           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
			}
		 }

	

	@Override
	public TransactionResponse findTransactionByPlanIdForCandidate(Long planId, Integer page, Integer size) {
		TransactionResponse  response = new TransactionResponse();
		try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Transcation> findByPlaneId = this.transcationRepository.findByPlaneIdAndType(planId,ConstantConfiguration.CANDIDATE, pageable);
		List<Transcation> content = findByPlaneId.getContent();
		List<Transactions> txtResponse = new ArrayList<Transactions>();
		content.forEach(data->{
			Transactions transactionResponse = new Transactions();
			transactionResponse.setId(data.getId());
			transactionResponse.setCreatedOn(data.getCreatedOn());
			transactionResponse.setCustomerEmail(data.getCustomerEmail());
			transactionResponse.setCustomerMobileNumber(data.getCustomerMobileNumber());
			transactionResponse.setModifiedOn(data.getModifiedOn());
			transactionResponse.setStatus(data.getStatus());
			transactionResponse.setTokenTranscationId(data.getTokenTranscationId());
			transactionResponse.setTransactionId(data.getTransactionId());
			txtResponse.add(transactionResponse);
		});
		
//		Collections.sort(txtResponse, new Comparator<Transactions>() {
//
//			@Override
//			public int compare(Transactions o1, Transactions o2) {
//
//				if (o1.getId() < o2.getId()) {
//					return 1;
//				} else if (o1.getId() == o2.getId()) {
//					return 0;
//				} else {
//					return -1;
//				}
//
//			}
//
//		});
		
		response.setTransactions(txtResponse);
		response.setLastPage(findByPlaneId.isLast());
		response.setPageNumber(findByPlaneId.getNumber());
		response.setPageSize(findByPlaneId.getSize());
		response.setTotalElement(findByPlaneId.getTotalElements());
		response.setTotalPages(findByPlaneId.getTotalPages());
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public TransactionResponse findTransactionByPlanIdForCompany(Long planId, Integer page, Integer size) {
		TransactionResponse  response = new TransactionResponse();
		try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Transcation> findByPlaneId = this.transcationRepository.findByPlaneIdAndType(planId,ConstantConfiguration.COMPANY, pageable);
		List<Transcation> content = findByPlaneId.getContent();
		List<Transactions> txtResponse = new ArrayList<Transactions>();
		content.forEach(data->{
			Transactions transactionResponse = new Transactions();
			transactionResponse.setId(data.getId());
			transactionResponse.setCreatedOn(data.getCreatedOn());
			transactionResponse.setCustomerEmail(data.getCustomerEmail());
			transactionResponse.setCustomerMobileNumber(data.getCustomerMobileNumber());
			transactionResponse.setModifiedOn(data.getModifiedOn());
			transactionResponse.setStatus(data.getStatus());
			transactionResponse.setTokenTranscationId(data.getTokenTranscationId());
			transactionResponse.setTransactionId(data.getTransactionId());
			txtResponse.add(transactionResponse);
		});
		
//		Collections.sort(txtResponse, new Comparator<Transactions>() {
//
//			@Override
//			public int compare(Transactions o1, Transactions o2) {
//
//				if (o1.getId() < o2.getId()) {
//					return 1;
//				} else if (o1.getId() == o2.getId()) {
//					return 0;
//				} else {
//					return -1;
//				}
//
//			}
//
//		});
		
		response.setTransactions(txtResponse);
		response.setLastPage(findByPlaneId.isLast());
		response.setPageNumber(findByPlaneId.getNumber());
		response.setPageSize(findByPlaneId.getSize());
		response.setTotalElement(findByPlaneId.getTotalElements());
		response.setTotalPages(findByPlaneId.getTotalPages());
		
		} catch (Exception e) {
	           MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}

		return response;
	}

	@Override
	public Map<String, String> genrateQrCode(Payment codeRequest) {
		Map<String, String> response = new HashMap<String, String>();
		response.put("status", "2");
		try {
			
			User user = this.userRepository.findById(codeRequest.getUserId()).orElseThrow(()-> new ResourceNotFoundException("User not found with id : "+codeRequest.getUserId()));
	        
	    	 String url ="upi://pay?cu=INR&pa=8146599011@ibl&pn=Ravinder%Kumar&am="+codeRequest.getAmount()+"&tr=OD123212212&ref=https://en3mm7dbcu5o8.x.pipedream.net/?aaa=ksks\"";
			byte[] image = new byte[0];
			// Generate and Return Qr Code in Byte Array
			image = QRCodeGenerator.getQRCodeImage(url, 200, 200);
			String qrcode = Base64.getEncoder().encodeToString(image);
	        	 
	        	 
        	    java.util.Date utilDate = new java.util.Date();
	     		TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
	     		SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	     		timeStamp.setTimeZone(istTimeZone);
	     		String format = timeStamp.format(utilDate.getTime());

	     		Packages packages = this.packagesRepository.findById(codeRequest.getPlaneId())
	     				.orElseThrow(() -> new ResourceNotFoundException(
	     						"Package is not exist with packageId : " + codeRequest.getPlaneId()));
	     		
	     		Optional<BuyPackageByQrCodeScanner> existPackage = this.buyPackageByQrCodeScannerRepository.findByUserIdAndUserType(user.getId(), user.getUserType());
	     		
	     		if(existPackage.isPresent()) {
	     			BuyPackageByQrCodeScanner buyPackageByQrCodeScanner = existPackage.get();
	     			buyPackageByQrCodeScanner.setAssignDate(format);
	     			Calendar c = Calendar.getInstance();
	     			c.setTime(new Date()); // Using today's date
	     			c.add(Calendar.DATE, packages.getDays());
	     			String endDate = timeStamp.format(c.getTime());
	     			buyPackageByQrCodeScanner.setEndDate(endDate);
	     			buyPackageByQrCodeScanner.setAssignedDays(packages.getDays());
	     			buyPackageByQrCodeScanner.setPendingDays(packages.getDays());
	     			buyPackageByQrCodeScanner.setPackageId(packages.getId());
	     			buyPackageByQrCodeScanner.setStatus(ConstantConfiguration.QR_PACKAGE_UNAPPROVE);
	     			buyPackageByQrCodeScanner.setUserId(user.getId());
	     			buyPackageByQrCodeScanner.setQrCode(qrcode);
	     			buyPackageByQrCodeScanner.setAmount(codeRequest.getAmount()+"");
	     			buyPackageByQrCodeScanner.setUserType(user.getUserType());
	        	    BuyPackageByQrCodeScanner save = this.buyPackageByQrCodeScannerRepository.save(buyPackageByQrCodeScanner);
	        	    
	        	    response.put("name", user.getApplicantName());
	        	    response.put("email", user.getEmail());
	        	    response.put("amount", save.getAmount());
	        	    response.put("qrCode", save.getQrCode());
	     		}else {
	     			BuyPackageByQrCodeScanner qrpakcageDetail = new BuyPackageByQrCodeScanner();
	     			qrpakcageDetail.setAssignDate(format);
	     			Calendar c = Calendar.getInstance();
	     			c.setTime(new Date()); // Using today's date
	     			c.add(Calendar.DATE, packages.getDays());
	     			String endDate = timeStamp.format(c.getTime());
	     			qrpakcageDetail.setEndDate(endDate);
	     			qrpakcageDetail.setAssignedDays(packages.getDays());
	     			qrpakcageDetail.setPendingDays(packages.getDays());
	     			qrpakcageDetail.setPackageId(packages.getId());
	     			qrpakcageDetail.setStatus(ConstantConfiguration.QR_PACKAGE_UNAPPROVE);
	     			qrpakcageDetail.setUserId(user.getId());
	     			qrpakcageDetail.setQrCode(qrcode);
	     			qrpakcageDetail.setAmount(codeRequest.getAmount()+"");
	     			qrpakcageDetail.setUserType(user.getUserType());
	        	    BuyPackageByQrCodeScanner saveData = this.buyPackageByQrCodeScannerRepository.save(qrpakcageDetail);
	     		
	        	    response.put("name", user.getApplicantName());
	        	    response.put("email", user.getEmail());
	        	    response.put("amount", saveData.getAmount());
	        	    response.put("qrCode", saveData.getQrCode());
	     		}
	     		
		} catch (Exception e) {
			response.put("message", e.getMessage());
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}

	@Override
	public QrCodePaymentListForApproval getQrCodePackageRequestlist(Integer page, Integer size) {
		QrCodePaymentListForApproval resp = new QrCodePaymentListForApproval();
		
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		    Page<BuyPackageByQrCodeScanner> list = this.buyPackageByQrCodeScannerRepository.findAll(pageable);
		    List<BuyPackageByQrCodeScanner> content = list.getContent();
		    List<QrCodeResponseList> response = new LinkedList<QrCodeResponseList>();
		    content.forEach(data->{
		    	
		    	Packages packageDetail = this.packagesRepository.findById(data.getPackageId()).orElseThrow(()-> new ResourceNotFoundException("Package Not Found with id : "+data.getPackageId()));
		    	User userDetail = this.userRepository.findById(data.getUserId()).orElseThrow(()-> new ResourceNotFoundException("User Not Found with id : "+data.getUserId()));
		    	
		    	QrCodeResponseList codeResponseList = new  QrCodeResponseList();
		    	codeResponseList.setAssignDate(data.getAssignDate());
		    	codeResponseList.setEmail(userDetail.getEmail());
		    	codeResponseList.setEndDate(data.getEndDate());
		    	codeResponseList.setId(data.getId());
		    	codeResponseList.setMobileNumber(userDetail.getMobileNumber() == null ? userDetail.getMobileNumber() : "N/A");
		    	codeResponseList.setName(userDetail.getApplicantName());
		    	codeResponseList.setPackageName(packageDetail.getName());
		    	codeResponseList.setStatus(data.getStatus());
		    	codeResponseList.setUserType(userDetail.getUserType());
		    	codeResponseList.setPackageAmount(packageDetail.getPrice()+"");
		    	codeResponseList.setTotalDays(packageDetail.getDays()+"");
		    	response.add(codeResponseList);
	    	});
		    
		    resp.setContent(response);
		    resp.setLastPage(list.isLast());
		    resp.setPageNumber(list.getNumber());
		    resp.setPageSize(list.getSize());
		    resp.setTotalElement(list.getTotalElements());
		    resp.setTotalPages(list.getTotalPages());
		} catch (Exception e) {
			e.printStackTrace();
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		
		return resp;
	}

	@Override
	public Map<String, String> approvePaymentOfPendingQrCodeBoughtPackage(Long pendingPackageId) {
		Map<String, String> resp = new HashMap<String, String>();
		try {
			BuyPackageByQrCodeScanner pendingPackage = this.buyPackageByQrCodeScannerRepository.findById(pendingPackageId).orElseThrow(()-> new ResourceNotFoundException("Qr Scanned Payment Package Not Found with id : "+pendingPackageId));
			List<AssignedPackages> findByUserIdAndUserType = this.assignedPackagesRepository.findByUserIdAndUserType(pendingPackage.getUserId(), pendingPackage.getUserType());
			if(!findByUserIdAndUserType.isEmpty()) {
				findByUserIdAndUserType.forEach(data->{
					java.util.Date utilDate = new java.util.Date();
					TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
					SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					timeStamp.setTimeZone(istTimeZone);
					String format = timeStamp.format(utilDate.getTime());
					
					data.setAssignDate(format);
					Calendar c = Calendar.getInstance();
					c.setTime(new Date()); // Using today's date
					if(data.getPendingDays() > 0) {
					int totalDays =	pendingPackage.getAssignedDays() + data.getPendingDays();
						c.add(Calendar.DATE, totalDays);
						String endDate = timeStamp.format(c.getTime());
						data.setEndDate(endDate);
						data.setAssignedDays(totalDays);
					}else {
						c.add(Calendar.DATE, pendingPackage.getAssignedDays());
						String endDate = timeStamp.format(c.getTime());
						data.setEndDate(endDate);
						data.setAssignedDays(pendingPackage.getAssignedDays());
					}
				
					
					data.setPendingDays(pendingPackage.getPendingDays());
					data.setStatus(true);
					data.setUserId(pendingPackage.getUserId());
					data.setUserType(pendingPackage.getUserType());
					data.setPackageId(pendingPackage.getPackageId());
					AssignedPackages save = this.assignedPackagesRepository.save(data);
					pendingPackage.setStatus(ConstantConfiguration.QR_PACKAGE_APPROVE);
					this.buyPackageByQrCodeScannerRepository.save(pendingPackage);
					});
				resp.put("message", "Package Approved SuccessFully !!");
			}else {
				AssignedPackages assignedPackages = new AssignedPackages();
				assignedPackages.setAssignDate(pendingPackage.getAssignDate());
				assignedPackages.setEndDate(pendingPackage.getEndDate());
				assignedPackages.setAssignedDays(pendingPackage.getAssignedDays());
				assignedPackages.setPendingDays(pendingPackage.getPendingDays());
				assignedPackages.setPackageId(pendingPackage.getPackageId());
				assignedPackages.setStatus(true);
				assignedPackages.setUserId(pendingPackage.getUserId());
				assignedPackages.setUserType(pendingPackage.getUserType());
				this.assignedPackagesRepository.save(assignedPackages);
				pendingPackage.setStatus(ConstantConfiguration.QR_PACKAGE_APPROVE);
				this.buyPackageByQrCodeScannerRepository.save(pendingPackage);
				resp.put("message", "Package Approved SuccessFully !!");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			resp.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return resp;
	}

	@Override
	public Map<String, String> sendApprovalStatusMessageToClient(Long packageId, Long userId) {
		Map<String, String> response  = new HashMap<String, String>();
		try {
			Packages pack = this.packagesRepository.findById(packageId).orElseThrow(()-> new ResourceNotFoundException("Package not found"));
			User user = this.userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User not found"));
			BuyPackageByQrCodeScanner packageData = this.buyPackageByQrCodeScannerRepository.findByPackageIdAndUserIdAndUserType(pack.getId(), user.getId(), user.getUserType()).orElseThrow(()-> new ResourceNotFoundException("Qr Request package is not found"));
			
			StringBuilder confirmationMessageToTeamsLogs = new StringBuilder("Payment Confirmation Alert");
			confirmationMessageToTeamsLogs.append("Username : ").append(user.getApplicantName());
			confirmationMessageToTeamsLogs.append("Package Name : ").append(pack.getName());
			confirmationMessageToTeamsLogs.append("Amount : ").append(pack.getPrice());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllertForPaymentConfirmation(confirmationMessageToTeamsLogs.toString());
			
			if(ConstantConfiguration.QR_PACKAGE_APPROVE.equalsIgnoreCase(packageData.getStatus())) {
				response.put("message", "APPROVED");
			}else if(ConstantConfiguration.QR_PACKAGE_UNAPPROVE.equalsIgnoreCase(packageData.getStatus())) {
				response.put("message", "UNAPPROVED");
			}
		} catch (Exception e) {
			response.put("message", e.getMessage());
			MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return response;
	}



}

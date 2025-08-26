package com.tuespotsolutions.service.impl;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.*;
import com.tuespotsolutions.models.*;
import com.tuespotsolutions.models.phonepe.PhonePeResponseModel;
import com.tuespotsolutions.repository.*;
import com.tuespotsolutions.service.PhonePeService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class PhonePeServiceImpl implements PhonePeService {

    private static final Logger logger = LoggerFactory.getLogger(PhonePeServiceImpl.class);

    @Autowired
    private TranscationRepository transcationRepository;

    @Value("${phonePe.payPageUrl}")
    public String url;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PhonePePaymentResponseRepository phonePePaymentResponseRepository;

    @Autowired
    private AssignedPackagesRepository assignedPackagesRepository;

    @Autowired
    private PackagesRepository packagesRepository;

    @Autowired
    private UserRepository userRepository;


    @Override
    public PhonePeResponse callProcessApi(PhonePeRequest phonePeRequest) {
        logger.info("Request Received for callProcessApiIMPLE  " + phonePeRequest.toString());
        String transactionId = UUID.randomUUID().toString().substring(0, 35);
        phonePeRequest.setMerchantTransactionId(transactionId);
        phonePeRequest.setAmount(phonePeRequest.getAmount());
        phonePeRequest.setEmail(phonePeRequest.getEmail());
        phonePeRequest.setName(phonePeRequest.getName());
        phonePeRequest.setPlaneId(phonePeRequest.getPlaneId());
        phonePeRequest.setUserId(phonePeRequest.getUserId());
        phonePeRequest.setMobileNumber(phonePeRequest.getMobileNumber());
        logger.info("calling the rest templates  with body and url  " + url + " -- " + phonePeRequest.toString());
        PhonePeResponse phonePeResponse = new PhonePeResponse();
        phonePeResponse.setPaymentUrl(restTemplate.postForObject(url, phonePeRequest, String.class));
        System.out.println(phonePeResponse.getPaymentUrl());
        return phonePeResponse;
    }


    public String getResponseFromPhonePe(PhonePeResponseModel model) {
        PhonePePaymentResponseEntity saveResponse = new PhonePePaymentResponseEntity();
        try {
            ObjectMapper setResponse = new ObjectMapper();
            saveResponse = setResponse.convertValue(model, PhonePePaymentResponseEntity.class);
            phonePePaymentResponseRepository.save(saveResponse);

            if(saveResponse.getState().equalsIgnoreCase("COMPLETED")){

                java.util.Date utilDate = new java.util.Date();
                TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
                SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                timeStamp.setTimeZone(istTimeZone);
                String format = timeStamp.format(utilDate.getTime());

                Packages packages = this.packagesRepository.findById(model.getPlaneId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Package is not exist with packageId : " + model.getPlaneId()));
                User user = this.userRepository.findById(model.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "User is not exist with userId : " + model.getUserId()));
                AssignedPackageResponse assignedPackageResponse = new AssignedPackageResponse();
                try {
                    AssignedPackages findByUserId = this.assignedPackagesRepository.findByUserId(user.getId());

                    if (findByUserId != null) {
                        findByUserId.setAssignDate(format);
                        Calendar c = Calendar.getInstance();
                        c.setTime(new Date()); // Using today's date
                        c.add(Calendar.DATE, packages.getDays() + findByUserId.getPendingDays());
                        String endDate = timeStamp.format(c.getTime());
                        findByUserId.setEndDate(endDate);
                        findByUserId.setAssignedDays(packages.getDays());
                        findByUserId.setPendingDays(packages.getDays() + findByUserId.getPendingDays());
                        findByUserId.setPackageId(packages.getId());
                        findByUserId.setStatus(true);
                        findByUserId.setUserId(user.getId());
                        findByUserId.setUserType(user.getUserType());
                        AssignedPackages save = this.assignedPackagesRepository.save(findByUserId);

                    } else {

                        AssignedPackages assignedPackages = new AssignedPackages();
                        assignedPackages.setAssignDate(format);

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
                        AssignedPackages save = this.assignedPackagesRepository.save(assignedPackages);

                    }
                } catch (Exception e) {
                    MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
                }

            }
        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return model.getMessage();
    }

    @Override
    public PaymentStatusResponseWithPagination getAllPaymentDetails(int page, int size) {
        PaymentStatusResponseWithPagination paymentStatusResponseWithPagination = new PaymentStatusResponseWithPagination();
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

            Page<PhonePePaymentResponseEntity> allPaymentDetails = phonePePaymentResponseRepository.findAll(pageable);
            List<PaymentStatusModel> paymentStatusModels = new ArrayList<>();
            allPaymentDetails.getContent().forEach(paymentResponse -> {
                try {
                    Optional<User> userOptional = userRepository.findById(paymentResponse.getUserId());
                    if (userOptional.isPresent()) {
                        User user = userOptional.get();

                        Optional<Packages> packageOptional = packagesRepository.findById(paymentResponse.getPlaneId());
                        if (packageOptional.isPresent()) {
                            Packages packageInfo = packageOptional.get();

                            // Create and populate PaymentStatusModel
                            PaymentStatusModel paymentStatus = new PaymentStatusModel();
                            paymentStatus.setMobileNumber(paymentResponse.getMobileNumber());
                            paymentStatus.setName(paymentResponse.getName());
                            paymentStatus.setUserId(paymentResponse.getUserId());
                            paymentStatus.setEmail(paymentResponse.getEmail());
                            paymentStatus.setPackageName(packageInfo.getName());
                            paymentStatus.setAmount(paymentResponse.getAmount());
                            paymentStatus.setStatus(paymentResponse.getState());
                            paymentStatus.setTransactionId(paymentResponse.getTransactionId());
                            paymentStatus.setDays(packageInfo.getDays());
                            paymentStatus.setCreatedAt(paymentResponse.getCreatedAt());
                            paymentStatus.setUserType(user.getUserType());

                            paymentStatusModels.add(paymentStatus);
                        } else {
                            logger.error("Package not found for planeId: " + paymentResponse.getPlaneId());
                        }
                    } else {
                        logger.error("User not found for userId: " + paymentResponse.getUserId());
                    }
                } catch (Exception e) {
                    MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
                }
            });
            paymentStatusResponseWithPagination.setContent(paymentStatusModels);
            paymentStatusResponseWithPagination.setLastPage(allPaymentDetails.isLast());
            paymentStatusResponseWithPagination.setPageNumber(allPaymentDetails.getNumber());
            paymentStatusResponseWithPagination.setPageSize(allPaymentDetails.getSize());
            paymentStatusResponseWithPagination.setTotalElement(allPaymentDetails.getTotalElements());
            paymentStatusResponseWithPagination.setTotalPages(allPaymentDetails.getTotalPages());

        } catch (Exception e) {
            MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
        }
        return paymentStatusResponseWithPagination;
    }


}

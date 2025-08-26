package com.tuespotsolutions.models.phonepe;

import jakarta.persistence.Lob;
import lombok.Data;

@Data
public class PhonePeResponseModel {

    private Long amount;
    private String transactionId;

    @Lob
    private String paymentUrl;
    @Lob
    private String requestString;
    @Lob
    private String xVerify;

    @Lob
    private String responseString;

    private String code;

    private String merchantTransactionId;
    private String state;


    private String createdAt;

    private String updatedAt;


    private String utr;
    private String cardNetwork;
    private String accountType;
    private String type;

    private Integer feesContextAmount;
    private String message;
    private String merchantId;
    private String responseCode;
    private Boolean success;
    private String providerReferenceId;
    private String merchantOrderId;
    private String email;
    private String mobileNumber;
    private String name;
    private Long userId;
    private Long planeId;
}

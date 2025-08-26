package com.tuespotsolutions.models;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class PaymentStatusModel {

    private String mobileNumber;

    private String name;

    private Long userId;

    private String email;

    private String packageName;

    private Long amount;

    private String status;

    private String transactionId;

    private Integer days;

    private String createdAt;

    private String userType;
}

package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class PhonePeRequest {

    private String merchantTransactionId;
    private Long amount;
    private String email;
    private String mobileNumber;
    private String name;
    private Long userId;
    private Long planeId;

}

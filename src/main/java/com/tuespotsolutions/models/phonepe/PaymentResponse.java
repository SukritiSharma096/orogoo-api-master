package com.tuespotsolutions.models.phonepe;

import lombok.Data;

@Data
public class PaymentResponse {
    private boolean success;
    private String code;
    private String message;
    private PaymentData data;

}
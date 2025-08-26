package com.tuespotsolutions.models.phonepe;

import lombok.Data;

@Data
public class PaymentData {
    private String merchantId;
    private String merchantTransactionId;
    private String transactionId;
    private int amount;
    private String state;
    private String responseCode;
    private PaymentInstrument paymentInstrument;
    private FeesContext feesContext;

}

package com.tuespotsolutions.models.phonepe;

import lombok.Data;

@Data
public class PaymentInstrument {
    private String type;
    private String utr;
    private String cardNetwork;
    private String accountType;

}
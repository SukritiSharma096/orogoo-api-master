package com.tuespotsolutions.models;

import jakarta.persistence.Lob;
import lombok.Data;

@Data
public class PhonePeResponse {
    @Lob
    private String paymentUrl;

}

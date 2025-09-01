package com.tuespotsolutions.models;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class PrivacyAndPolicyRequest {

    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String backgroundColor;
    private boolean status=true;
}

package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class TermsAndConditionsRequest {
    private String sectionName;
    private String Description;
    private boolean status=true;
}

package com.tuespotsolutions.models;

import lombok.Data;

import java.util.Date;

@Data
public class TermsAndConditionsResponse {
    private Long id;
    private String sectionName;
    private String description;
    private Date createdOn;
    private Date modifiedOn;
    private boolean status;
}

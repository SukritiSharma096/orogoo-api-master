package com.tuespotsolutions.models;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CompanyStatusResponse {
    private Long id;
    private boolean disableCompany;
    private boolean disableJobs;

}

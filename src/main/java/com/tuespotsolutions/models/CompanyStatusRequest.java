package com.tuespotsolutions.models;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CompanyStatusRequest {
    private Long companyId;
    private boolean disableCompany;
    private boolean disableJobs;

}

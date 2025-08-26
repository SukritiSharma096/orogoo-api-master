package com.tuespotsolutions.models;


import lombok.Data;

@Data
public class CandidateStatusRequest {

    private Long Id;
    private Boolean disableCandidate;
    private Boolean commentDisable;
}

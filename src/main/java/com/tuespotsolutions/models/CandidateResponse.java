package com.tuespotsolutions.models;

import lombok.Data;
import java.util.List;

@Data
public class CandidateResponse {

    private Long id;
    private String profileHeadline;
    private List<String> education;
    private String experience;
    private List<String> skills;

}


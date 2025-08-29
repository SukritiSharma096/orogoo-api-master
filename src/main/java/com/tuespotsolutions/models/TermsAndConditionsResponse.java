package com.tuespotsolutions.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class TermsAndConditionsResponse {
    private Long id;
    private String sectionName;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String backgroundColor;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime createdOn;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime modifiedOn;
    private boolean status;
}

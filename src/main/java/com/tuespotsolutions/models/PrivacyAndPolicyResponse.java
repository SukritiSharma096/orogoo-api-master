package com.tuespotsolutions.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PrivacyAndPolicyResponse {

    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String backgroundColor;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime createdOn;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime modifiedOn;
    private boolean status;
}

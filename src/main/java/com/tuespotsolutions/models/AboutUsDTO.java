package com.tuespotsolutions.models;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AboutUsDTO {
    private Long id;
    private String bgColor;
    @Column(columnDefinition = "TEXT")
    private String aboutSectionTitle;
    @Column(columnDefinition = "TEXT")
    private String aboutSectionContent;
    private Date createdOn;
    private Date modifiedOn;
}

package com.tuespotsolutions.models;

import com.tuespotsolutions.enums.StorageType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadStoragePreferenceDTO {

    @Column(name = "StorageType", nullable = false)
    private StorageType storageType;  // Enum for 'LOCAL' or 'S3'

    @Column(name = "isActive", nullable = false)
    private Boolean isActive;  // Indicates if the storage is active
}

package com.tuespotsolutions.repository;

import com.tuespotsolutions.entity.UploadStoragePreference;
import com.tuespotsolutions.enums.StorageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UploadStoragePreferenceRepository extends JpaRepository<UploadStoragePreference, Long> {

    Optional<UploadStoragePreference> findByStorageTypeAndIsActive(StorageType storageType, boolean isActive);
}

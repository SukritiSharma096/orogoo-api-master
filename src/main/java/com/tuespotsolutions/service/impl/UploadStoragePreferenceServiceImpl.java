package com.tuespotsolutions.service.impl;

import com.tuespotsolutions.entity.UploadStoragePreference;
import com.tuespotsolutions.models.UploadStoragePreferenceDTO;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.service.UploadStoragePreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UploadStoragePreferenceServiceImpl implements UploadStoragePreferenceService {

    @Autowired
    private UploadStoragePreferenceRepository storagePreferenceRepository;

    @Override
    public List<UploadStoragePreference> getAllStoragePreference() {
        return storagePreferenceRepository.findAll();
    }

    @Override
    @Transactional
    public void updateStoragePreference(Long id) {
        List<UploadStoragePreference> activePreferences = storagePreferenceRepository.findAll();

        for (UploadStoragePreference preference : activePreferences) {
            if (preference.getIsActive()) {
                preference.setIsActive(false);
                preference.setUpdatedAt(LocalDateTime.now());
            }
        }
        storagePreferenceRepository.saveAll(activePreferences);

        UploadStoragePreference preferenceToActivate = storagePreferenceRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("StoragePreference with ID " + id + " not found")
        );

        preferenceToActivate.setIsActive(true);
        preferenceToActivate.setUpdatedAt(LocalDateTime.now());

        storagePreferenceRepository.save(preferenceToActivate);
    }

    @Override
    public void deleteStoragePreference(Long id) {
        Optional<UploadStoragePreference> data = storagePreferenceRepository.findById(id);
        try {
            if (!data.get().getIsActive()) {
                storagePreferenceRepository.deleteById(id);
            } else {
                throw new RuntimeException("Active status can't be Deleted ");
            }
        }
            catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        }

    @Override
    public UploadStoragePreferenceDTO addStoragePreference(UploadStoragePreferenceDTO uploadStoragePreferenceDTO) {
        UploadStoragePreference uploadStoragePreference = mapToEntity(uploadStoragePreferenceDTO);
        UploadStoragePreference savedStoragePreference = storagePreferenceRepository.save(uploadStoragePreference);
        return new UploadStoragePreferenceDTO(savedStoragePreference.getStorageType(), savedStoragePreference.getIsActive()
        );
    }

    public UploadStoragePreference mapToEntity(UploadStoragePreferenceDTO uploadStoragePreferenceDTO) {
        UploadStoragePreference uploadStoragePreference = new UploadStoragePreference();

        uploadStoragePreference.setStorageType(uploadStoragePreferenceDTO.getStorageType());
        uploadStoragePreference.setIsActive(uploadStoragePreferenceDTO.getIsActive());
        uploadStoragePreference.setCreatedAt(LocalDateTime.now());
        uploadStoragePreference.setUpdatedAt(LocalDateTime.now());
        return uploadStoragePreference;
    }
}

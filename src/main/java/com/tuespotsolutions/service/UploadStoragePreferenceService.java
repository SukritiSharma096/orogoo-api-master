package com.tuespotsolutions.service;

import com.tuespotsolutions.entity.UploadStoragePreference;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.models.UploadStoragePreferenceDTO;
import org.apache.catalina.LifecycleState;

import java.util.List;

public interface UploadStoragePreferenceService {
  public List<UploadStoragePreference> getAllStoragePreference();
  public void updateStoragePreference(Long id);
  public void deleteStoragePreference(Long id);
  public UploadStoragePreferenceDTO addStoragePreference(UploadStoragePreferenceDTO uploadStoragePreferenceDTO);
}

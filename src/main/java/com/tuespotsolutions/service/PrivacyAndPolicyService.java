package com.tuespotsolutions.service;

import com.tuespotsolutions.models.PrivacyAndPolicyRequest;
import com.tuespotsolutions.models.PrivacyAndPolicyResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PrivacyAndPolicyService {

    PrivacyAndPolicyResponse createPrivacy(PrivacyAndPolicyRequest request);

    PrivacyAndPolicyResponse updatePrivacy(Long id, PrivacyAndPolicyRequest request);

    void deletePrivacy(Long id);

    List<PrivacyAndPolicyResponse> getAllPrivacy();
}

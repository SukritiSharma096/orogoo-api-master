package com.tuespotsolutions.service;

import com.tuespotsolutions.models.TermsAndConditionsRequest;
import com.tuespotsolutions.models.TermsAndConditionsResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TermsAndConditionsService {
    TermsAndConditionsResponse createTerms(TermsAndConditionsRequest request);

    TermsAndConditionsResponse updateTerms(Long id,TermsAndConditionsRequest request);

    void deleteTerms(Long id);

    List<TermsAndConditionsResponse> getAllTerms();



}

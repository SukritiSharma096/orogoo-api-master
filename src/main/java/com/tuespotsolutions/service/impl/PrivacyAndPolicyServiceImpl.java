package com.tuespotsolutions.service.impl;

import com.tuespotsolutions.entity.PrivacyAndPolicy;
import com.tuespotsolutions.models.PrivacyAndPolicyRequest;
import com.tuespotsolutions.models.PrivacyAndPolicyResponse;
import com.tuespotsolutions.repository.PrivacyAndPolicyRepo;
import com.tuespotsolutions.service.PrivacyAndPolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrivacyAndPolicyServiceImpl implements PrivacyAndPolicyService {

    @Autowired
    private PrivacyAndPolicyRepo privacyAndPolicyRepo;

    @Override
    public PrivacyAndPolicyResponse createPrivacy(PrivacyAndPolicyRequest request) {
        PrivacyAndPolicy privacy = new PrivacyAndPolicy();
        privacy.setTitle(request.getTitle());
        privacy.setDescription(request.getDescription());
        privacy.setBackgroundColor(request.getBackgroundColor());
        privacy.setStatus(request.isStatus());
        privacy.setCreatedOn(LocalDateTime.now());
        privacy.setModifiedDate(LocalDateTime.now());

        PrivacyAndPolicy saved = privacyAndPolicyRepo.save(privacy);
        return mapToResponse(saved);
    }

    @Override
    public PrivacyAndPolicyResponse updatePrivacy(Long id,PrivacyAndPolicyRequest request){
        PrivacyAndPolicy existing = privacyAndPolicyRepo.findById(id)
        .orElseThrow(()-> new RuntimeException("privacy not found with id"+id));

        if (request.getTitle() != null)
            existing.setTitle(request.getTitle());

        if(request.getDescription() != null)
            existing.setDescription(request.getDescription());

        if (request.getBackgroundColor() != null)
            existing.setBackgroundColor(request.getBackgroundColor());

        existing.setStatus((request.isStatus()));
//        existing.setCreatedOn(LocalDateTime.now());
        existing.setModifiedDate(LocalDateTime.now());

        PrivacyAndPolicy updated = privacyAndPolicyRepo.save(existing);
        return mapToResponse(updated);
    }

    @Override
    public void deletePrivacy(Long id){
        privacyAndPolicyRepo.deleteById(id);
    }

    @Override
    public List<PrivacyAndPolicyResponse> getAllPrivacy(){
        return privacyAndPolicyRepo.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PrivacyAndPolicyResponse mapToResponse(PrivacyAndPolicy p){
        PrivacyAndPolicyResponse r = new PrivacyAndPolicyResponse();
        r.setId(p.getId());
        r.setTitle(p.getTitle());
        r.setDescription(p.getDescription());
        r.setBackgroundColor(p.getBackgroundColor());
        r.setCreatedOn(p.getCreatedOn());
        r.setModifiedOn(p.getModifiedDate());
        r.setStatus(p.getStatus());
        return r ;
    }
}

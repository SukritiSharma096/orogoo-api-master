package com.tuespotsolutions.service.impl;

import com.tuespotsolutions.entity.TermsAndConditions;
import com.tuespotsolutions.models.TermsAndConditionsRequest;
import com.tuespotsolutions.models.TermsAndConditionsResponse;
import com.tuespotsolutions.repository.TermsAndConditionsRepo;
import com.tuespotsolutions.service.TermsAndConditionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
    public class TermsAndConditionsServiceImpl implements TermsAndConditionsService {

        @Autowired
        private TermsAndConditionsRepo termsAndConditionsRepo;


        @Override
        public TermsAndConditionsResponse createTerms(TermsAndConditionsRequest request) {
            TermsAndConditions terms = new TermsAndConditions();
            terms.setSectionName(request.getSectionName());
            terms.setDescription(request.getDescription());
            terms.setStatus(request.isStatus());
            terms.setCreatedOn(LocalDateTime.now());
            terms.setModifiedDate(LocalDateTime.now());

            TermsAndConditions saved = termsAndConditionsRepo.save(terms);
            return mapToResponse(saved);
        }



        @Override
        public TermsAndConditionsResponse updateTerms (Long id, TermsAndConditionsRequest request){
            TermsAndConditions existing = termsAndConditionsRepo.findById(id)
                    .orElseThrow(()->new RuntimeException("Terms not found with id"+id));

            if (request.getSectionName() != null)
                existing.setSectionName(request.getSectionName());
            if(request.getDescription() !=null)
                existing.setDescription(request.getDescription());
            if(request.getBackgroundColor() !=null)
                existing.setBackgroundColor(request.getBackgroundColor()) ;

            existing.setStatus(request.isStatus());
            existing.setModifiedDate(LocalDateTime.now());

            TermsAndConditions updated = termsAndConditionsRepo.save(existing);
            return mapToResponse(updated);

        }


        @Override
        public void deleteTerms(Long id){
            termsAndConditionsRepo.deleteById(id);
        }

        @Override
        public List<TermsAndConditionsResponse> getAllTerms(){
            return termsAndConditionsRepo.findAll()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }



        private TermsAndConditionsResponse mapToResponse(TermsAndConditions t){
            TermsAndConditionsResponse r = new TermsAndConditionsResponse();
            r.setId(t.getId());
            r.setSectionName(t.getSectionName());
            r.setDescription(t.getDescription());
            r.setCreatedOn(t.getCreatedOn());
            r.setModifiedOn(t.getModifiedDate());
            r.setStatus(t.getStatus());
            return r;
        }

    }

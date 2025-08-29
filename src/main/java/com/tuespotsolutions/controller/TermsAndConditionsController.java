package com.tuespotsolutions.controller;


import com.tuespotsolutions.models.TermsAndConditionsRequest;
import com.tuespotsolutions.models.TermsAndConditionsResponse;
import com.tuespotsolutions.service.TermsAndConditionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/termsAndConditions")

public class TermsAndConditionsController {

    @Autowired
    private TermsAndConditionsService termsAndConditionsService;


    @GetMapping("/all")
    public ResponseEntity<List<TermsAndConditionsResponse>> getAllTerms(){
        return  ResponseEntity.ok(termsAndConditionsService.getAllTerms());
    }


    @GetMapping("/public")
    public ResponseEntity<List<TermsAndConditionsResponse>> getAllTermsPublic(){
        return ResponseEntity.ok(termsAndConditionsService.getAllTerms());
    }


    @PostMapping("/post")
    public ResponseEntity<TermsAndConditionsResponse> createTerms(@RequestBody TermsAndConditionsRequest request){
        return  ResponseEntity.status(201).body(termsAndConditionsService.createTerms(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TermsAndConditionsResponse> updateTerms(@PathVariable Long id, @RequestBody TermsAndConditionsRequest request){
        return  ResponseEntity.ok(termsAndConditionsService.updateTerms(id, request));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerms(@PathVariable Long id){
        termsAndConditionsService.deleteTerms(id);
        return ResponseEntity.noContent().build();
    }

}

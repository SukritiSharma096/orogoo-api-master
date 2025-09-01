package com.tuespotsolutions.controller;

import com.tuespotsolutions.models.PrivacyAndPolicyRequest;
import com.tuespotsolutions.models.PrivacyAndPolicyResponse;
import com.tuespotsolutions.service.PrivacyAndPolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("api/privacyAndPolicy")
public class PrivacyAndPolicyController {

    @Autowired
    private PrivacyAndPolicyService privacyAndPolicyService;

    @GetMapping("all")
    public ResponseEntity<List<PrivacyAndPolicyResponse>> getAllPrivacy(){
        return ResponseEntity.ok(privacyAndPolicyService.getAllPrivacy());
    }

    @GetMapping("public")
    public ResponseEntity<List<PrivacyAndPolicyResponse>>getAllPrivacyPublic(){
        return ResponseEntity.ok(privacyAndPolicyService.getAllPrivacy());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PrivacyAndPolicyResponse> updatePrivacy(@PathVariable Long id, @RequestBody PrivacyAndPolicyRequest request){
        return ResponseEntity.ok(privacyAndPolicyService.updatePrivacy(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrivacy(@PathVariable Long id){
        privacyAndPolicyService.deletePrivacy(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/post")
    public ResponseEntity<PrivacyAndPolicyResponse> createPrivacy(@RequestBody PrivacyAndPolicyRequest request){
        return ResponseEntity.status(201).body(privacyAndPolicyService.createPrivacy(request));
    }
}

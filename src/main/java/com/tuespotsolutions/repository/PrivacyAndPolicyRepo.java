package com.tuespotsolutions.repository;

import com.tuespotsolutions.entity.PrivacyAndPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrivacyAndPolicyRepo extends JpaRepository<PrivacyAndPolicy, Long> {
}

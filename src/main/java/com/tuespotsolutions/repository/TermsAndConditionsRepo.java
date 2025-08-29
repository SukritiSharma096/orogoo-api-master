package com.tuespotsolutions.repository;

import com.tuespotsolutions.entity.TermsAndConditions;
import org.springframework.boot.autoconfigure.jackson.JacksonProperties;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TermsAndConditionsRepo extends JpaRepository<TermsAndConditions, Long> {
}

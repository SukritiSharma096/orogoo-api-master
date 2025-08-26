package com.tuespotsolutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.CompanyEmailTemplates;

@Repository
public interface CompanyEmailTemplateRepository extends JpaRepository<CompanyEmailTemplates, Long>{

}

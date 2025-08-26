package com.tuespotsolutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.ContactUs;

@Repository
public interface ContactUsRespository extends JpaRepository<ContactUs, Long>, JpaSpecificationExecutor<ContactUs> {

}

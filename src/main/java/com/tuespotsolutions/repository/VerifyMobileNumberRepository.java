package com.tuespotsolutions.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.VerifyMobileNumber;

@Repository
public interface VerifyMobileNumberRepository extends JpaRepository<VerifyMobileNumber, Long>{

	Optional<VerifyMobileNumber> findByOtpAndMobileNumber(String otp, String mobileNumber);
	
}

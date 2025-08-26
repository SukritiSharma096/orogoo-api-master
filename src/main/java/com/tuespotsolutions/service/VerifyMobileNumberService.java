package com.tuespotsolutions.service;

import java.util.Map;

public interface VerifyMobileNumberService {
	
	public Map<String, String> sendOtpToMobileNumber(String mobileNumber);
	public Map<String, String> verifyOtp(String otp, String mobileNumber);

}

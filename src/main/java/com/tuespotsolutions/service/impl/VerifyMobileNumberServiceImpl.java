package com.tuespotsolutions.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.InvalidMobileNumberException;
import com.tuespotsolutions.customexception.WrongOtpException;
import com.tuespotsolutions.entity.VerifyMobileNumber;
import com.tuespotsolutions.repository.VerifyMobileNumberRepository;
import com.tuespotsolutions.service.VerifyMobileNumberService;
import com.tuespotsolutions.util.OtpSender;

@Service
public class VerifyMobileNumberServiceImpl implements VerifyMobileNumberService {

	@Autowired
	private VerifyMobileNumberRepository verifyMobileNumberRepository;

	@Override
	public Map<String, String> sendOtpToMobileNumber(String mobileNumber) {
		
		if(!isValidMobileNumber(mobileNumber)) {
			throw new InvalidMobileNumberException("Invalid Mobile Number "+mobileNumber);
		}

		int otp = new Random().nextInt(900000) + 100000;
		VerifyMobileNumber otpData = VerifyMobileNumber.builder().otp(otp + "").status(true).mobileNumber(mobileNumber).build();
		VerifyMobileNumber save = this.verifyMobileNumberRepository.save(otpData);
		String sendOtpSms = OtpSender.sendOtpSms(mobileNumber, "Orogoo", save.getOtp());
		System.err.println(sendOtpSms);
		Map<String, String> resp = new HashMap<String, String>();
		resp.put("message","You received otp on your mobile number : "+mobileNumber);
		return resp;
	}

	private boolean isValidMobileNumber(String mobileNumber) {
        // Regular expression to match exactly 10 digits
        String regex = "^[0-9]{10}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(mobileNumber);
        return matcher.matches();
    }

	@Override
	public Map<String, String> verifyOtp(String otp, String mobileNumber) {
		VerifyMobileNumber otpData = this.verifyMobileNumberRepository.findByOtpAndMobileNumber(otp, mobileNumber).orElseThrow(()-> new WrongOtpException("Wrong Otp"));
		this.verifyMobileNumberRepository.delete(otpData);
		Map<String, String> resp = new HashMap<String, String>();
		resp.put("message","Your mobile number is verified");
		return resp;
	}
}

package com.tuespotsolutions.service;

import java.util.Map;

import com.tuespotsolutions.models.ForgotPasswordReciveEmailModel;
import com.tuespotsolutions.models.OtpConfirmedRequest;
import com.tuespotsolutions.models.ResetPasswordModel;

public interface ForgotPasswordService {
	
	public Map<String, String> forgotPasswordReviceEmail(ForgotPasswordReciveEmailModel forgotPasswordReciveEmailModel);
	
	public Map<String, String> receiveOtp(OtpConfirmedRequest confirmedRequest);
	
	public Map<String, String> resetPassword(ResetPasswordModel resetPassword);
}

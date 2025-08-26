package com.tuespotsolutions.util;

public class ConstantConfiguration {
	
	//============ company and candidate user type =============//
	
	public static final String CANDIDATE = "CANDIDATE";
	public static final String COMPANY   = "COMPANY";
	public static final String ADMIN = "ADMIN";
	
	//==========./ company and candidate user type ./===========//
	
	
	//============ User Roles for Login =============//
	
	public static final String ROLE_COMPANY   = "ROLE_COMPANY";
	public static final String ROLE_CANDIDATE = "ROLE_CANDIDATE";
	public static final String ROLE_ADMIN = "ROLE_ADMIN";
	
	//============ ./ User Roles for Login ./ =============//
	
	
	
	// =================== company inbox status =====================//
	public static final String NOTIFICATION_RECIVED = "NOTIFICATION_RECIVED";
	public static final String NOTIFICATION_SEEN = "NOTIFICATION_SEEN";
	public static final String NOTIFICATION_UNSEEN = "NOTIFICATION_UNSEEN";
	public static final String NOTIFICATION_SHORTLISTED = "NOTIFICATION_SHORTLISTED";
	public static final String NOTIFICATION_TRASH = "NOTIFICATION_TRASH";
	public static final String NOTIFICATION_COMPLETED = "NOTIFICATION_COMPLETED";
	public static final String NOTIFICATION_APPROVED = "NOTIFICATION_APPROVED";
	public static final String NOTIFICATION_REJECTED = "NOTIFICATION_REJECTED";

	// =================== ./ company inbox status ./ ===============/
	
	
	// email subject constants //
	
	
	//============= Qr code packages status ===============
	
	public static final String QR_PACKAGE_APPROVE = "QR_PACKAGE_APPROVE";
	public static final String QR_PACKAGE_UNAPPROVE = "QR_PACKAGE_UNAPPROVE";
	
	//============= Qr code packages status ./ ============

	public static final String IS_OROGOO = "isOrogoo";


	public enum EmailTemplateEnum {
		OTP_EMAIL,
		PACKAGE_EXPIRE,
		CANDIDATE_JOB_APPLY_MAIL,
		CANDIDATE_INTERVIEW_INVITE_EMAIL,
		CANDIDATE_INTERVIEW_UNSCHEDULE_EMAIL,
		CANDIDATE_INTERVIEW_REMINDER_EMAIL,
		PACKAGE_DETAIL,
		REGISTRATION_EMAIL,
		DAILY_JOB_APPLY_MAIL,
		DAILY_JOB_APPLICATION_EMAIL,
	}

}

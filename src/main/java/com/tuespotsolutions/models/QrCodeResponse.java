package com.tuespotsolutions.models;

public class QrCodeResponse {

	private Long senderId;
	private String name;
	private String vpa;
	private String amount;
	private String email;
	private String type;
	private String qrCode;
	public QrCodeResponse() {
		super();
		// TODO Auto-generated constructor stub
	}
	public QrCodeResponse(Long senderId, String name, String vpa, String amount, String email, String type,
			String qrCode) {
		super();
		this.senderId = senderId;
		this.name = name;
		this.vpa = vpa;
		this.amount = amount;
		this.email = email;
		this.type = type;
		this.qrCode = qrCode;
	}
	public Long getSenderId() {
		return senderId;
	}
	public void setSenderId(Long senderId) {
		this.senderId = senderId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getVpa() {
		return vpa;
	}
	public void setVpa(String vpa) {
		this.vpa = vpa;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getQrCode() {
		return qrCode;
	}
	public void setQrCode(String qrCode) {
		this.qrCode = qrCode;
	}
	@Override
	public String toString() {
		return "QrCodeResponse [senderId=" + senderId + ", name=" + name + ", vpa=" + vpa + ", amount=" + amount
				+ ", email=" + email + ", type=" + type + ", qrCode=" + qrCode + "]";
	}
	
	
	
}

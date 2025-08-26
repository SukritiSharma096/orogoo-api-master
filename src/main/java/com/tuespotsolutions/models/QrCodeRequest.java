package com.tuespotsolutions.models;

public class QrCodeRequest {

	private String amount;
	private String email;
	private String name;
	private String senderId;
	private String type;
	private String vpa;
	
	public QrCodeRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public QrCodeRequest(String amount, String email, String name, String senderId, String type, String vpa) {
		super();
		this.amount = amount;
		this.email = email;
		this.name = name;
		this.senderId = senderId;
		this.type = type;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getVpa() {
		return vpa;
	}

	public void setVpa(String vpa) {
		this.vpa = vpa;
	}

	@Override
	public String toString() {
		return "QrCodeRequest [amount=" + amount + ", email=" + email + ", name=" + name + ", senderId=" + senderId
				+ ", type=" + type + ", vpa=" + vpa + "]";
	}

	
}

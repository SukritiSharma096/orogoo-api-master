package com.tuespotsolutions.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {
	
	private Long id;
	private String name;
	private String email;
	private String mobileNumber;
	private String whatsAppNumber;
	private String actualEmail;
	private String actualCCEamil;
	private String actualBCCEmail;
	private String logo;
	private String imageName;
	private String address;
	private Integer city;
	private Integer district;
	private Integer state;
	private Long pinCode;
	private String panCard;
	private String bussinessLocation;
	private String gstNo;
}

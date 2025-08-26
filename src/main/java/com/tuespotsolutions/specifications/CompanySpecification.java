package com.tuespotsolutions.specifications;


import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import com.tuespotsolutions.entity.Company;

@Component
public class CompanySpecification {
	

	public static Specification<Company> containsName(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("name"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsUsername(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("username"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsMobileNumber(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("mobileNumber"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsEmail(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("email"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsAddress(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("address"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsPinCode(Long keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			  String keywordString = "%" + keyword + "%";
	            return crieteriaBuilder.like(crieteriaBuilder.concat("", root.get("pinCode")), keywordString);
		});
	}
	
	public static Specification<Company> containsPanCard(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("panCard"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsBussinessLocation(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("bussinessLocation"), "%"+keyword+"%");
		});
	}
	
	public static Specification<Company> containsGstNo(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("gstNo"), "%"+keyword+"%");
		});
	}
	public static Specification<Company> hasFlag(String flag) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("flag"), flag);
	}
	public static Specification<Company> notFlag(String flag) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("flag"), flag);
	}

}

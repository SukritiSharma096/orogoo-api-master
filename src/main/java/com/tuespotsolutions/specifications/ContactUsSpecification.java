package com.tuespotsolutions.specifications;


import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.ContactUs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class ContactUsSpecification {


    public static Specification<ContactUs> containsfirstName(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("firstName"), "%"+keyword+"%");
        });
    }

    public static Specification<ContactUs> containslastName(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("lastName"), "%"+keyword+"%");
        });
    }


    public static Specification<ContactUs> containsEmail(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("email"), "%"+keyword+"%");
        });
    }
    public static Specification<ContactUs> organizationName(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("organizationName"), "%"+keyword+"%");
        });
    }


    public static Specification<ContactUs> containsMobileNumber(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("mobileNumber"), "%"+keyword+"%");
        });
    }
}

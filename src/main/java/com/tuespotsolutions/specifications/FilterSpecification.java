package com.tuespotsolutions.specifications;


import com.tuespotsolutions.entity.Company;
import org.springframework.stereotype.Component;
import com.tuespotsolutions.entity.Filters;
import org.springframework.data.jpa.domain.Specification;


public class FilterSpecification {


    public static Specification<Filters> containsFilterName(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("filterName"), "%"+keyword+"%");
        });
    }

    public static Specification<Filters> containsFilterType(String keyword){
        return ((root, crieteriaQuery,crieteriaBuilder)->{
            return crieteriaBuilder.like(root.get("filterType"), "%"+keyword+"%");
        });
    }

}

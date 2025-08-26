package com.tuespotsolutions.specifications;

import com.tuespotsolutions.entity.FilterValues;
import com.tuespotsolutions.entity.Filters;
import org.springframework.data.jpa.domain.Specification;

public class FilterValueSpecification {

    public static Specification<FilterValues> containsFilter(String keyword) {
        return (root, query, builder) -> {
            return builder.like(root.get("filter").get("filterName"), "%" + keyword + "%");
        };
    }
    public static Specification<FilterValues> containsFilterValue(String keyword) {
        return (root, query, builder) -> {
            return builder.like(root.get("filterValue"), "%" + keyword + "%");
        };
    }

}

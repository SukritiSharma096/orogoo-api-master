package com.tuespotsolutions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.FilterValues;
import com.tuespotsolutions.entity.Filters;

@Repository
public interface FilterValueRepository extends JpaRepository<FilterValues, Long>, JpaSpecificationExecutor<FilterValues> {

	List<FilterValues> findByFilter(Filters filters);
	
	List<FilterValues> findByFilterValueContaining(String filterValue);



}

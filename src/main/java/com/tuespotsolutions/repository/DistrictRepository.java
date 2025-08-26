package com.tuespotsolutions.repository;


import java.util.List;

import com.tuespotsolutions.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.District;

@Repository
public interface DistrictRepository extends JpaRepository<District, Integer>, JpaSpecificationExecutor<District> {
	
	List<District> findByStateId(Integer stateId);
	
}

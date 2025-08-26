package com.tuespotsolutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.InterviewSlot;

@Repository
public interface InterviewSlotRepository extends JpaRepository<InterviewSlot, Long>{

	public boolean existsById(Long id);
	
}

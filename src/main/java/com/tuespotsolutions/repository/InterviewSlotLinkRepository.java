package com.tuespotsolutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tuespotsolutions.entity.InterviewSlotLink;

public interface InterviewSlotLinkRepository extends JpaRepository<InterviewSlotLink, Long> {
 
	public boolean existsById(Long id);
	
}

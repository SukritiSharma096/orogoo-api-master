package com.tuespotsolutions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.InboxTimelineStatus;

@Repository
public interface InboxTimelineStatusRespository extends JpaRepository<InboxTimelineStatus, Long>{

	public List<InboxTimelineStatus> findByRole(String role);
	
}

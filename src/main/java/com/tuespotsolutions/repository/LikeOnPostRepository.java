package com.tuespotsolutions.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.LikeOnPost;

@Repository
public interface LikeOnPostRepository  extends JpaRepository<LikeOnPost, Long>{

	 Optional<LikeOnPost> findByJobIdAndCompanyIdAndCandiateId(Long jobId, Long companyId, Long candiateId);
	 Long countByJobId(Long jobId);
}

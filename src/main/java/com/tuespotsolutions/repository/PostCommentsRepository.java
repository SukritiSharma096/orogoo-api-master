package com.tuespotsolutions.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.PostComments;

@Repository
public interface PostCommentsRepository extends JpaRepository<PostComments, Long> {

	@Query("SELECT c FROM PostComments c WHERE c.jobId = :jobId ORDER BY c.createdOn DESC")
	public List<PostComments> findTop10ByJobIdOrderByCreatedOnDesc(@Param("jobId") Long jobId, Pageable pageable);

	public Long countByJobId(Long jobId);

	public List<PostComments> findByCandidateId(Long candidateId);
}

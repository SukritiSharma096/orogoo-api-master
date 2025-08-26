package com.tuespotsolutions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.CandidateExperience;

@Repository
public interface CandidateExperienceRepository extends JpaRepository<CandidateExperience, Long> {

	public List<CandidateExperience> findByCandidate(Candidate candidate);

	@Query(value = "SELECT * FROM candidate_experience ce WHERE ce.candidate_id =:candidate AND ce.current = true", nativeQuery = true)
	public List<CandidateExperience> findByCandidateandCurrent(@Param(value = "candidate") Long candidate);
	
}

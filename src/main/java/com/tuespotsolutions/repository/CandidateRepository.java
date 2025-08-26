package com.tuespotsolutions.repository;

import java.util.List;
import java.util.Optional;

import com.tuespotsolutions.models.searchPeopleFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.Candidate;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long>, JpaSpecificationExecutor<Candidate> {
	
	  public Page<Candidate> findById(Pageable pageable, Long candidate);
	  public Page<Candidate> findByIdIn(List<Long> candidate, Pageable pageable);
	  
      Boolean existsByName(String candidateName);
      Boolean existsByUsername(String username);
	  Boolean existsByEmail(String email);
	  Boolean existsByMobileNumber(String mobileNumber);
	  Optional<Candidate> findByEmail(String email);
	  
	  Optional<Candidate> findByMobileNumber(String mobileNumber);
	  Optional<Candidate> findByUsername(String username);
	  Optional<Candidate> findByName(String username);

	  List<Candidate> findByCity(Integer city);


	@Query(value = "SELECT DISTINCT c.experience " +
			"FROM orogoov1.candidate c " +
			"JOIN orogoov1.candidateskills s ON c.id = s.candidate_id " +
			"JOIN orogoov1.candidate_education e ON c.id = e.candidate_id " +
			"WHERE (s.skill LIKE %:keyword% OR c.profile_headline LIKE %:keyword%) " +
			"AND (c.experience IS NOT NULL AND c.experience != 'na' AND c.experience != '')",
			nativeQuery = true)
	List<String> findCandidatesByExperience(@Param("keyword") String keyword);


	@Query(value = "SELECT DISTINCT e.course " +
			"FROM orogoov1.candidate c " +
			"JOIN orogoov1.candidateskills s ON c.id = s.candidate_id " +
			"JOIN orogoov1.candidate_education e ON c.id = e.candidate_id " +
			"WHERE (s.skill LIKE %:keyword% OR c.profile_headline LIKE %:keyword%) " +
			"AND (e.course IS NOT NULL AND e.course != 'na' AND e.course != '')",
			nativeQuery = true)
	List<String> findCandidatesByCourse(@Param("keyword") String keyword);


	@Query(value = "SELECT DISTINCT e.university " +
			"FROM orogoov1.candidate c " +
			"JOIN orogoov1.candidateskills s ON c.id = s.candidate_id " +
			"JOIN orogoov1.candidate_education e ON c.id = e.candidate_id " +
			"WHERE (s.skill LIKE %:keyword% OR c.profile_headline LIKE %:keyword%) " +
			"AND (e.university IS NOT NULL AND e.university != 'na' AND e.university != '')",
			nativeQuery = true)
	List<String> findCandidatesByUniversity(@Param("keyword") String keyword);


	@Query(value = "SELECT DISTINCT ci.name " +
			"FROM orogoov1.candidate c " +
			"JOIN orogoov1.candidateskills s ON c.id = s.candidate_id " +
			"JOIN orogoov1.candidate_education e ON c.id = e.candidate_id " +
			"JOIN orogoov1.city ci ON c.city = ci.id " +
			"WHERE (c.profile_headline LIKE %:keyword% OR s.skill LIKE %:keyword%) " +
			"AND (c.address IS NOT NULL AND c.address != '' " +
			"     AND c.city IS NOT NULL AND c.city != '' " +
			"     AND c.district IS NOT NULL AND c.district != '')",
			nativeQuery = true)
	List<String> findCandidatesByLocation(@Param("keyword") String keyword);

	@Query(value = "SELECT * FROM candidate c WHERE (c.name IS NOT NULL AND c.name != '') AND (c.profile_headline IS NOT NULL AND c.profile_headline != '') AND c.status = true ORDER BY c.id DESC LIMIT 10", nativeQuery = true)
	public List<Candidate> getTop10();


	long countByStatus(boolean status);
	  
	  
	
}

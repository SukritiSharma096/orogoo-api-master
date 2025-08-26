package com.tuespotsolutions.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.entity.JobApplied;

@Repository
public interface JobAppliedRepository extends JpaRepository<JobApplied, Long> {

	List<JobApplied> findByCandidates(Candidate candidate);

	Optional<JobApplied> findByJobAndCandidatesAndCompanyId(Job job, Candidate candidate, Long companyId);

	List<JobApplied> findByCompanyId(Long companyId);

	Page<JobApplied> findByCompanyId(Long companyId, Pageable pageable);

	List<JobApplied> findByJob(Job job);

	Optional<JobApplied> findByJobAndCandidatesAndCompanyIdAndCurrentStatus(Job job, Candidate candidate,
			long companyId, String currentStatus);

	long countByCompanyId(long companyId);

	@Query(value = "select count(*) from jobapplied where company_id=:companyId and candidates_id=:candidateId and job_id=:jobId and current_status=:currentStatus", nativeQuery = true)
	long findbyjobCandidateAndCompanyId(@Param("companyId") Long companyId, @Param("candidateId") Long candidateId,
			@Param("jobId") Long jobId, @Param("currentStatus") String currentStatus);

	Optional<JobApplied> findByCompanyIdAndCandidatesAndJob(Long companyId, Candidate candidate, Job job);

//	@Query(value = "SELECT company_id, job_id, candidates_id, status, current_status, modified_on, created_on, COUNT(job_id) AS applied_count FROM jobapplied GROUP BY job_id, company_id, candidates_id, status, current_status, modified_on, created_on ORDER BY created_on DESC;", nativeQuery = true)
//	Page<Object[]> findLatestJobApplications(Pageable pageable);
//	
//	@Query(value = "SELECT company_id, job_id, candidates_id, status, current_status, modified_on, created_on, COUNT(job_id) AS applied_count FROM jobapplied where company_id  = :companyId GROUP BY job_id, company_id, candidates_id, status, current_status, modified_on, created_on ORDER BY created_on DESC;", nativeQuery = true)
//	Page<Object[]> findLatestJobApplicationsByCompany(Long companyId, Pageable pageable);

	@Query(value = "SELECT job_id, created_on " + "FROM jobapplied " + "GROUP BY job_id "
			+ "ORDER BY created_on DESC", nativeQuery = true)
	Page<Object[]> findLatestJobApplications(Pageable pageable);

	@Query(value = "SELECT job_id, created_on " + "FROM jobapplied " + "WHERE company_id = :companyId "
			+ "GROUP BY job_id " + "ORDER BY created_on DESC", nativeQuery = true)
	Page<Object[]> findLatestJobApplicationsByCompany(@Param("companyId") Long companyId, Pageable pageable);

	@Query("SELECT ja FROM JobApplied ja " +
			"JOIN ja.job j " +
			"JOIN j.company c " +
			"WHERE (:keyword IS NULL OR :keyword = 'N/A' OR " +
			"(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))) " +
			"AND (:companyId IS NULL OR j.company.id = :companyId) " +
			"ORDER BY ja.createdOn DESC")
	Page<JobApplied> searchJobs(@Param("keyword") String keyword,
								@Param("companyId") Long companyId,
								Pageable pageable);



	@Query("SELECT ja FROM JobApplied ja " +
			"JOIN ja.job j " +
			"JOIN j.company c " +
			"WHERE (:keyword IS NULL OR :keyword = 'N/A' OR " +
			"(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))) " +
			"AND (:companyId IS NULL OR j.company.id = :companyId) " +
			"ORDER BY ja.createdOn DESC")
	List<JobApplied> searchJobs(@Param("keyword") String keyword,
								@Param("companyId") Long companyId);



	  @Query("SELECT ja FROM JobApplied ja " +
	           "WHERE DATE(ja.createdOn) = CURRENT_DATE " +
	           "ORDER BY ja.createdOn DESC")
	    List<JobApplied> findTodaysAppliedJobs();
	  
	
	// Method to fetch latest job applications grouped by jobId
	List<JobApplied> findAllByOrderByCreatedOnDesc(Pageable pageable);

	// Example method naming convention to find count by jobId
	Long countByJobId(Long jobId);

	@Query(value = "SELECT DISTINCT j.company_id, j.id FROM jobapplied j ORDER BY j.id DESC", nativeQuery = true)
	List<Object[]> findDistinctCompanyIdsOrderedByIdDesc();


	@Query("SELECT ja FROM JobApplied ja " +
			"JOIN ja.job j " +
			"JOIN j.company c " +
			"WHERE (:startDate IS NULL OR date(ja.createdOn) >= :startDate) " +
			"AND (:endDate IS NULL OR date(ja.createdOn) <= :endDate) " +
			"ORDER BY ja.createdOn DESC")
	Page<JobApplied> searchJobsWithDateRange(@Param("startDate") LocalDate startDate,
											 @Param("endDate") LocalDate endDate,
											 Pageable pageable);
}

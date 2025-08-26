package com.tuespotsolutions.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.Company;
import com.tuespotsolutions.entity.Job;
import com.tuespotsolutions.specifications.JobSpecification;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

	public Page<Job> findByCompany(Pageable pageable, Company company);

	@Query("Select j.location from Job j")
	public List<String> findLocation();

	@Query(value = "SELECT * FROM job where status=true  order by rand() limit 6", nativeQuery = true)
	public List<Job> getRandomJobs();

//	@Query("Select j.jobType from Job j")
//	public List<String> findWorkMode();

	@Query("Select j.department from Job j")
	public List<String> findDepartment();

//	@Query("Select j.type from Job j")
//	public List<String> findType();

	public List<Job> findByLocation(String location);

	public List<Job> findByJobType(String jobType);

	public List<Job> findByDepartment(String department);

	// public List<Job> findByType(String type);

	long countByCompanyAndStatus(Company company, Boolean status);

	public List<Job> findByCompany(Company company);

	public long countByIdAndTitleContaining(Long cityId, String title);

	public long countByStatus(Boolean status);

//	@Query(value = "Select j from Job j where j.cityId=:cityId and j.title LIKE  '%'||:title||'%' and j.status=true")
//	public List<Job> getJobByCityAndTitle(@Param("cityId") Integer cityId, @Param("title") String title);

//	public Long countByCityId(Long cityId);

	public Long countByBotName(String botName);

	@Query(value = "select count(*) from job  where DATE(create_on) = CURDATE() and bot_name LIKE  %:botName% and status=true", nativeQuery = true)
	public Integer getTodayJobCountByBotName(@Param("botName") String botName);

	@Query(value = "select count(*) from job  where create_on between date_sub(now(),INTERVAL 1 DAY) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public Integer getLastDayJobCount(@Param("title") String title);

	@Query(value = "select count(*) from job  where create_on between date_sub(now(),INTERVAL 1 WEEK) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public Integer getLastWeekJobCount(@Param("title") String title);

	@Query(value = "select count(*) from job  where create_on between date_sub(now(),INTERVAL 1 MONTH) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public Integer getLastMonthJobCount(@Param("title") String title);

	@Query(value = "select count(*) from job  where create_on between date_sub(now(),INTERVAL 1 YEAR) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public Integer getLastYearJobCount(@Param("title") String title);

	@Query(value = "select * from job  where create_on between date_sub(now(),INTERVAL 1 DAY) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public List<Job> findJobByPostedOnLastDay(@Param("title") String title);

	@Query(value = "select * from job  where create_on between date_sub(now(),INTERVAL 1 WEEK) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public List<Job> findJobByPostedOnLastWeek(@Param("title") String title);

	@Query(value = "select * from job  where create_on between date_sub(now(),INTERVAL 1 MONTH) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public List<Job> findJobByPostedOnLastMonth(@Param("title") String title);

	@Query(value = "select * from job  where create_on between date_sub(now(),INTERVAL 1 YEAR) and now() and title LIKE  %:title% and status=true", nativeQuery = true)
	public List<Job> findJobByPostedOnLastYear(@Param("title") String title);

	@Query(value = "select count(*) from jobfiltervalue where filter_value_id=:filterID", nativeQuery = true)
	public Long findByJobsfilterID(@Param("filterID") Long filterID);

//	@Query(value = "select * from job jb left join jobfilter jbf on jb.id = jbf.job_id where title like %:jobTitle% and jbf.filter =:filter_id and jbf.filter_value_id =:filter_value_id", nativeQuery = true)
//	public Page<Job> getJobIdByFilterIdAndFilterValueId(@Param("jobTitle") String jobTitle,
//			@Param("filter_id") long filter_id, @Param("filter_value_id") long filter_value_id, Pageable pageable);

	@Query("Select j from Job j left join JobFilter jf on j.id = jf.job.id where title like %:jobTitle%"
			+ "	and jf.filter.id =:filter_id" + "	and jf.filterValue.id =:filter_value_id")
	Page<Job> getJobIdByFilterIdAndFilterValueId(@Param("jobTitle") String jobTitle, @Param("filter_id") long filter_id,
			@Param("filter_value_id") long filter_value_id, Pageable pageable);

//    public interface getJobIdWithFilterIdAndFilterValueId{
//    	public Long getJobId();
//    }

	public List<Job> findByBotJobId(String botJobId);

	Page<Job> findByBotJobId(String botJobId, Pageable pageable);

	@Query(value = "select * from job where :columnName :operator :value", nativeQuery = true)
	public List<Job> findByFilters(@Param("columnName") String columnName, @Param("operator") String operator,
			@Param("value") String value);

	public Optional<Job> findByIdAndCompany(Long id, Company company);

	@Query("SELECT j, "
			+ "CASE WHEN (SELECT COUNT(*) FROM Job j2 WHERE j2.botJobId = j.botJobId AND j2.id != j.id) > 0 THEN 'Duplicate' ELSE 'Not Duplicate' END AS duplicate, "
			+ "(SELECT COUNT(*) FROM Job j3 WHERE j3.botJobId = j.botJobId AND j3.id != j.id) AS duplicateCountPerJob "
			+ "FROM Job j " + "WHERE (:botName = 'All' OR j.botName = :botName) "
			+ "AND ((:isToday = true AND DATE(j.createOn) = CURRENT_DATE) OR :isToday = false) " + "ORDER BY j.id DESC")
	Page<Object[]> findJobsWithoutKeyword(Pageable pageable, @Param("botName") String botName,
			@Param("isToday") boolean isToday);

	@Query("SELECT j, "
			+ "CASE WHEN (SELECT COUNT(*) FROM Job j2 WHERE j2.botJobId = j.botJobId AND j2.id != j.id) > 0 THEN 'Duplicate' ELSE 'Not Duplicate' END AS duplicate, "
			+ "(SELECT COUNT(*) FROM Job j3 WHERE j3.botJobId = j.botJobId AND j3.id != j.id) AS duplicateCountPerJob "
			+ "FROM Job j "
			+ "WHERE (:keyword IS NULL OR j.title LIKE %:keyword% OR j.botName LIKE %:keyword% OR j.company.name LIKE %:keyword%) "
			+ "AND (:botName = 'All' OR j.botName = :botName) "
			+ "AND ((:isToday = true AND DATE(j.createOn) = CURRENT_DATE) OR :isToday = false) " + "ORDER BY j.id DESC")
	Page<Object[]> findJobsWithKeyword(Pageable pageable, @Param("keyword") String keyword,
			@Param("botName") String botName, @Param("isToday") boolean isToday);

	@Query("SELECT COALESCE(j.botJobId, 'google'), COUNT(*) - 1, MAX(j.id) " + "FROM Job j "
			+ "GROUP BY COALESCE(j.botJobId, 'google') " + "HAVING COUNT(*) > 1 " + "ORDER BY MAX(j.id) DESC")
	List<Object[]> findDuplicateJobsCount();

	@Query(value = "SELECT * FROM job WHERE id IN (SELECT MIN(id) FROM job GROUP BY title)", nativeQuery = true)
	public List<Job> findDistictTitle();

	
	
	
	

	// Method to get distinct locations for a given title and location conditionally
	@Query(value = "SELECT DISTINCT(location) FROM job WHERE (:title IS NULL OR title LIKE %:title%) AND (:location IS NULL OR location LIKE %:location%)", nativeQuery = true)
	List<String> findDistinctLocationsByTitleAndLocation(@Param("title") String title,
			@Param("location") String location);

	// Method to get distinct titles for a given title and location conditionally
	@Query(value = "SELECT DISTINCT(title) FROM job WHERE (:title IS NULL OR title LIKE %:title%) AND (:location IS NULL OR location LIKE %:location%)", nativeQuery = true)
	List<String> findDistinctTitlesByTitleAndLocation(@Param("title") String title, @Param("location") String location);

	// Method to get distinct experience levels for a given title and location
	// conditionally
	@Query(value = "SELECT DISTINCT(experience) FROM job WHERE (:title IS NULL OR title LIKE %:title%) AND (:location IS NULL OR location LIKE %:location%)", nativeQuery = true)
	List<String> findDistinctExperiencesByTitleAndLocation(@Param("title") String title,
			@Param("location") String location);

	@Query(value = "SELECT DISTINCT j.* " +
			"FROM job j " +
			"JOIN candidateskills cs ON j.skills LIKE CONCAT('%', cs.skill, '%') " +
			"JOIN candidate c ON c.id = cs.candidate_id " +
			"WHERE c.id = :candidateId " +
			"AND DATE(j.create_on) = CURDATE()", nativeQuery = true)
	public List<Job> findJobsByCandidateSkills(@Param("candidateId") Long candidateId);

}

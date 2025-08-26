package com.tuespotsolutions.repository;

import java.util.List;
import java.util.Optional;

import jakarta.websocket.server.PathParam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.CandidateInboxNotification;

@Repository
public interface CandidateInboxNotificationRepository extends JpaRepository<CandidateInboxNotification, Long> {

	public List<CandidateInboxNotification> findByCandidateId(Long candidateId);

	public Page<CandidateInboxNotification> findByCandidateId(Long candidateId, Pageable pageable);

	public Optional<CandidateInboxNotification> findByCandidateIdAndCompanyIdAndJobId(Long candidateId, Long companyId,
			Long jobId);
	public List<CandidateInboxNotification> findByCandidateIdAndCompanyIdAndJobIdAndStatus(Long candidateId,
			Long companyId, Long jobId, String status);

	public Optional<CandidateInboxNotification> findByCandidateIdAndCompanyId(Long candidateId, Long companyId);

	public Optional<CandidateInboxNotification> findByCompanyNotificationId(Long companyNotificationId);

	@Query(value = "select * from candidateinboxnotification where candidate_id=:candidateId and status='NOTIFICATION_RECIVED' order by id DESC", nativeQuery = true)
	public List<CandidateInboxNotification> getLatestInboxNotification(@PathParam("candidateId") Long candidateId);
	@Query(value = "SELECT c FROM CandidateInboxNotification c " +
			"JOIN Job j ON c.jobId = j.id " +
			"JOIN Company co ON c.companyId = co.id " +
			"WHERE c.candidateId = :candidateId " +
			"AND c.status = 'NOTIFICATION_RECIVED' " +
			"AND (LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
			"OR LOWER(co.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
			"ORDER BY c.id DESC")
	Page<CandidateInboxNotification> getLatestInboxNotificationWithKeyword(@Param("candidateId") Long candidateId,
																		   @Param("keyword") String keyword, Pageable pageable);
	@Query(value = "SELECT c FROM CandidateInboxNotification c " +
			"JOIN Job j ON c.jobId = j.id " +
			"JOIN Company co ON c.companyId = co.id " +
			"WHERE c.candidateId = :candidateId " +
			"AND c.status = 'NOTIFICATION_RECIVED' " +
			"ORDER BY c.id DESC")
	Page<CandidateInboxNotification> getLatestInboxNotificationWithoutKeyword(@Param("candidateId") Long candidateId,
																			  Pageable pageable);

	@Query(value = "select count(*) from candidateinboxnotification where candidate_id=:candidateId and status='NOTIFICATION_RECIVED'", nativeQuery = true)
	public Integer getAllProposalNotificationCountByCandidateId(@PathParam("candidateId") Long candidateId);

	@Query(value = "select count(*) from candidateinboxnotification where candidate_id=:candidateId and status='NOTIFICATION_SHORTLISTED'", nativeQuery = true)
	public Integer getShortListedNotificationCountByCandidateId(@PathParam("candidateId") Long candidateId);

	@Query(value = "select count(*) from candidateinboxnotification where candidate_id=:candidateId and status='NOTIFICATION_TRASH'", nativeQuery = true)
	public Integer getTrashedListedNotificationCountByCandidateId(@PathParam("candidateId") Long candidateId);

	public CandidateInboxNotification findByStatus(String status);

	long countByCompanyId(Long companyId);

	public Page<CandidateInboxNotification> findByCandidateId(Pageable pageable, Long candidateId);

	@Query(value = "select * from candidateinboxnotification where company_id=:candidateId and status=:statusSeen", nativeQuery = true)
	public Page<CandidateInboxNotification> getByCompanyIdAndStatusSeen(Pageable pageable,
			@Param("candidateId") Long candidateId, @Param("statusSeen") String statusSeen);

	@Query(value = "select candidate_id from candidateinboxnotification where candidate_id=:candidateId", nativeQuery = true)
	public List<Integer> getCandidateById(@PathParam("candidateId") Long candidateId);

}

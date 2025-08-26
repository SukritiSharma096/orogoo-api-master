package com.tuespotsolutions.repository;

import java.util.List;
import java.util.Optional;

import jakarta.websocket.server.PathParam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.CompanyInboxNotification;

@Repository
public interface CompanyInboxNotificationRepository extends JpaRepository<CompanyInboxNotification, Long>{

    public	List<CompanyInboxNotification> findByCompanyId(Long companyId);
    
    public	Page<CompanyInboxNotification> findByCompanyId(Long companyId, Pageable pageable);
	
//    @Query(value = "select * from companyinboxnotification  where candidate_id= :companyId order by id DESC LIMIT 10" , nativeQuery = true)
//    public List<CompanyInboxNotification> getLatestNotification(@PathParam("companyId") long companyId);
    
    @Query(value = "select * from companyinboxnotification where company_id= :companyId and status='NOTIFICATION_RECIVED' order by id DESC", nativeQuery = true)
    public Page<CompanyInboxNotification> getLatestNotification(@PathParam("companyId") long companyId, Pageable pageable);
    
    public CompanyInboxNotification findByStatus(String status);

	public Page<CompanyInboxNotification> findByCompanyId(Pageable pageable, long companyId);
	
	@Query(value="select count(*) from companyinboxnotification where candidate_id=:candidateId and status='NOTIFICATION_RECIVED' ",nativeQuery = true)
	public Integer getTotalAppliedJobs(@PathParam("candidateId") Long candidateId);
	
	public List<CompanyInboxNotification> findByCandidateId(long candidateId);
	public List<CompanyInboxNotification> findByCandidateIdAndJobIdAndCompanyIdAndStatus(long candidateId, long jobId, long companyId,String status);
	public Optional<CompanyInboxNotification> findByCandidateNotificationId(Long companyNotifationId);
	public Page<CompanyInboxNotification> findByCompanyIdAndStatus(Pageable pageable, long companyId, String status);
	public Optional<CompanyInboxNotification> findByCandidateIdAndJobIdAndCompanyId(long candidateId, long jobId, long companyId);
}



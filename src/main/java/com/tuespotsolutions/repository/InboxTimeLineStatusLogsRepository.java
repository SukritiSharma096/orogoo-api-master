package com.tuespotsolutions.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.InboxTimeLineStatusLogs;

@Repository
public interface InboxTimeLineStatusLogsRepository extends JpaRepository<InboxTimeLineStatusLogs, Long> {

	List<InboxTimeLineStatusLogs> findByNotificationIdAndCompanyIdAndCandidateIdAndJobId(Long notiticationId,
			Long companyId, Long candidateId, Long jobId);
	
	List<InboxTimeLineStatusLogs> findByCompanyIdAndCandidateIdAndJobId(Long companyId, Long candidateId, Long jobId, Sort sort);

	List<InboxTimeLineStatusLogs> findByCompanyIdAndCandidateIdAndJobId(Long companyId, Long candidateId, Long jobId);
}

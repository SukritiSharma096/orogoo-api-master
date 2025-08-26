package com.tuespotsolutions.service;

import java.util.List;
import java.util.Map;

import com.tuespotsolutions.models.CompanyInboxNotificationDetails;
import com.tuespotsolutions.models.CandidateAcceptedNotitications;
import com.tuespotsolutions.models.CandidateInboxResponseWithPagination;
import com.tuespotsolutions.models.CandidateRejectedNotifitations;
import com.tuespotsolutions.models.CompanyInboxNotificationAcceptedByCandidate;
import com.tuespotsolutions.models.CompanyInboxNotificationAll;
import com.tuespotsolutions.models.CompanyInboxNotificationAllWithPagination;
import com.tuespotsolutions.models.CompanyInboxPagination;
import com.tuespotsolutions.models.CompanyNotificationRejectedByCandidate;
import com.tuespotsolutions.models.CompletedInterviewList;
import com.tuespotsolutions.models.InboxTimelineStatusResponse;
import com.tuespotsolutions.models.NotificationCompletedByCompany;

public interface CompanyInboxNotificationService {
	
	public CompanyInboxNotificationAllWithPagination getNotificationList(long companyId, Integer page, Integer size);
	
	public CompanyInboxNotificationAllWithPagination getLatestNotification(long companyId, Integer pageNumber, Integer pageSize);
	
	public  CompanyInboxNotificationDetails getNotificationDetails(long notificationId);
	
	public void setSeenStatusOnNotifiation(long notificationId);
	
	public List<CompanyInboxNotificationAll> shortListCompanyInbox(List<Long> notificationId);
	public CompanyInboxNotificationAllWithPagination getShortListCompanyInbox(long companyId, Integer page, Integer size);
	public List<CompanyInboxNotificationAll> trashListCompanyInbox(List<Long> notificationId);
	public CompanyInboxNotificationAllWithPagination getTrashListCompanyInbox(long companyId, Integer page, Integer size);
	public CompanyInboxPagination getAllComapanyNotifications(long companyId,  Integer page, Integer size);
	
	//Accepted by candidate notifications
	public CandidateAcceptedNotitications getNotificationsAcceptedByCandidate(long companyId,  Integer page, Integer size);
	
	//Rejected by candidate notifications
	public CandidateRejectedNotifitations getNotifiationRejectedByCandiate(long companyId,  Integer page, Integer size);
	
	//Completed by candidate notifications
	public CompletedInterviewList getNotifiationCompletedByCandiate(long companyId,  Integer page, Integer size);
	
	//completed notitifations by company
	public Map<String, String> markInterviewNotitfationCompleted(long notifationId);
	public CompanyInboxNotificationAcceptedByCandidate getNotificationByAcceptedByCandidate(long companyId,Integer page, Integer size);
	public CompanyNotificationRejectedByCandidate getNotificationByRejectedByCandidate(long companyId,Integer page, Integer size);
	public Map<String, String> markNotifitationCompletedByCompany(long notificationId);
	public NotificationCompletedByCompany getCompletedNotificationByCompany(long companyId,Integer page, Integer size);
	public List<InboxTimelineStatusResponse> getInboxStatusList();
	
	
	//===================== New Api's with timeline logs ========================================
	
	
	public CompanyInboxNotificationAllWithPagination getNotificationListWithCurrentStatus(long companyId, Integer page, Integer size);
	public Map<String, String> approveNotitication(Long notificationId);
	public Map<String, String> rejectNotitication(Long notificationId);
	public Map<String, String> completedNotitication(Long notificationId);
	public  CompanyInboxNotificationDetails getNotificationDetailsWithTimeLineLogs(long notificationId);
}

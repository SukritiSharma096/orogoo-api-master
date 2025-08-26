package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.ManageInterviwerDetailModel;
import com.tuespotsolutions.models.ManageInterviwerDetailResponse;

public interface ManageInterviwerDetailService {

	public ManageInterviwerDetailResponse saveInterviewerDetail(ManageInterviwerDetailModel interviwerDetailModel);

	public ManageInterviwerDetailResponse updateInterviewerDetail(ManageInterviwerDetailModel interviwerDetailModel);

	public void deleteInterviewerDetail(long id);

	public List<ManageInterviwerDetailResponse> getAll();

	public ManageInterviwerDetailResponse getById(long id);

}

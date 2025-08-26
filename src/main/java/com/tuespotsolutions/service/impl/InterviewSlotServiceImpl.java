package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.entity.InterviewSlotLink;
import com.tuespotsolutions.models.InterviewSlotResponse;
import com.tuespotsolutions.repository.InterviewSlotLinkRepository;
import com.tuespotsolutions.service.InterviewSlotService;

@Service
public class InterviewSlotServiceImpl implements InterviewSlotService {

	@Autowired
	InterviewSlotLinkRepository interviewSlotLinkRepository;

	@Override
	public List<InterviewSlotResponse> getInterviewSlots() {
		
		return entityToResponse(interviewSlotLinkRepository.findAll());
	}

	private List<InterviewSlotResponse> entityToResponse(List<InterviewSlotLink> interviewSlot) {
		List<InterviewSlotResponse> response = new ArrayList<InterviewSlotResponse>();
		interviewSlot.forEach(slot -> {
			InterviewSlotResponse resp = new InterviewSlotResponse();
			resp.setId(slot.getSlot().getId());
			resp.setSlot(slot.getSlot().getSlot());
			resp.setSlot_link(slot.getSlot_link());
			resp.setSlot_link_id(slot.getId());
			response.add(resp);
		});
		return response;
	}

}

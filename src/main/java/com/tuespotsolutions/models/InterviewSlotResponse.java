package com.tuespotsolutions.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewSlotResponse {
	
	private Long id;
	private String slot;
	private Long slot_link_id;
	private String slot_link;

}

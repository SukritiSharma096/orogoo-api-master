package com.tuespotsolutions.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Builder
public class BotDashboardJobCount {

	private Integer linkedInTodayJobCount;
	private Long linkedInTotalJobCount;
	
	private Integer indeedTodayJobCount;
	private Long indeedTotalJobCount;
	
	
	private Integer googleTodayJobCount;
	private Long googleTotalJobCount;
	
	private Integer naukriTodayJobCount;
	private Long naukriTotalJobCount;
	
}

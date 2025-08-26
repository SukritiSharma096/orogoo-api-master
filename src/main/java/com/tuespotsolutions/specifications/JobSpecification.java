package com.tuespotsolutions.specifications;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import com.tuespotsolutions.entity.Job;

import java.util.List;

@Component
public class JobSpecification {
	
	
	public static Specification<Job> containsTitle(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("title"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsDepartment(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("department"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsExperience(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("experience"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsType(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("location"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsJobType(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("jobType"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsJobLocation(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("location"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsJobSkills(String jobTitle){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("skills"), "%"+jobTitle+"%");
		});
	}
	
	public static Specification<Job> containsLocation(String jobLocation){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("location"),  "%"+jobLocation+"%");
		});
	}
	
	public static Specification<Job>  isStatus(boolean isStatus){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.equal(root.get("status"), isStatus);
		});
	}


	public static Specification<Job> containsTitles(List<String> jobTitles) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (jobTitles == null || jobTitles.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("title").in(jobTitles);
		};
	}

	public static Specification<Job> containsExperiences(List<String> experiences) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (experiences == null || experiences.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("experience").in(experiences);
		};
	}

	public static Specification<Job> containsJobLocations(List<String> locations) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (locations == null || locations.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("location").in(locations);
		};
	}

	public static Specification<Job> filterJobs(boolean isStatus, List<String> jobTitles, List<String> experiences, List<String> locations) {
		Specification<Job> spec = Specification.where(isStatus(isStatus));

		if (jobTitles != null && !jobTitles.isEmpty()) {
			spec = spec.and(containsTitles(jobTitles));
		}

		if (experiences != null && !experiences.isEmpty()) {
			spec = spec.and(containsExperiences(experiences));
		}

		if (locations != null && !locations.isEmpty()) {
			spec = spec.and(containsJobLocations(locations));
		}

		return spec;
	}
}

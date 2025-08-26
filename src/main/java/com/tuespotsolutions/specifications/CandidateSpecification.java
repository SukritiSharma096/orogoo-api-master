package com.tuespotsolutions.specifications;

import com.tuespotsolutions.entity.City;
import com.tuespotsolutions.entity.District;
import com.tuespotsolutions.entity.State;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import com.tuespotsolutions.entity.Candidate;

import java.util.List;

@Component
public class CandidateSpecification {


	public static Specification<Candidate> containsName(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("name"), "%"+keyword+"%");
		});
	}

	public static Specification<Candidate> containsUsername(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("username"), "%"+keyword+"%");
		});
	}


	public static Specification<Candidate> containsEmail(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("email"), "%"+keyword+"%");
		});
	}

	public static Specification<Candidate> containsMobileNumber(String keyword){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.like(root.get("mobileNumber"), "%"+keyword+"%");
		});
	}



	public static Specification<Candidate>  isStatus(boolean isStatus){
		return ((root, crieteriaQuery,crieteriaBuilder)->{
			return crieteriaBuilder.equal(root.get("status"), isStatus);
		});
	}

	public static Specification<City> containscity(List<String> locations) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (locations == null || locations.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("name").in(locations);
		};
	}

	public static Specification<District> containsdistrict(List<String> locations) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (locations == null || locations.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("districtTitle").in(locations);
		};
	}
	public static Specification<State> contiansState(List<String> locations) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (locations == null || locations.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("stateTitle").in(locations);
		};
	}

	public static Specification<Candidate> containsLocations(List<Integer> locations) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (locations == null || locations.isEmpty()) {
				return criteriaBuilder.conjunction(); // Returns a "true" predicate
			}

			return root.get("city").in(locations);
		};
	}


	public static Specification<Candidate> containsExperiences(List<String> experiences) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (experiences == null || experiences.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			return root.get("experience").in(experiences);
		};
	}

	public static Specification<Candidate> containsCourses(List<String> courses) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (courses == null || courses.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			var educationJoin = root.join("candidateEducation");
			return educationJoin.get("course").in(courses);
		};
	}



	public static Specification<Candidate> containsUniversities(List<String> universities) {
		return (root, criteriaQuery, criteriaBuilder) -> {
			if (universities == null || universities.isEmpty()) {
				return criteriaBuilder.conjunction();
			}
			var educationJoin = root.join("candidateEducation");
			return educationJoin.get("university").in(universities);
		};
	}

	public static Specification<Candidate> filterCandidates(boolean isStatus , List<String>courses, List<String>experiences, List<Integer> locations, List<String> universities) {
		Specification<Candidate> spec = Specification.where(isStatus(isStatus));

		if (courses != null && !courses.isEmpty()) {
			spec = spec.and(containsCourses(courses));
		}

		if (experiences != null && !experiences.isEmpty()) {
			spec = spec.and(containsExperiences(experiences));
		}
//
		if (locations != null && !locations.isEmpty()) {
			spec = spec.and(containsLocations(locations));
		}

		if (universities != null && !universities.isEmpty()) {
			spec = spec.and(containsUniversities(universities));
		}

		return spec;
	}
	
}

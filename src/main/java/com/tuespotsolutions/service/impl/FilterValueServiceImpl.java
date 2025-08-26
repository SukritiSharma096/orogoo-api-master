package com.tuespotsolutions.service.impl;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.tuespotsolutions.specifications.FilterSpecification;

import com.tuespotsolutions.specifications.FilterValueSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.FilterValues;
import com.tuespotsolutions.entity.Filters;
import com.tuespotsolutions.models.FilterResponseForFilterValue;
import com.tuespotsolutions.models.FilterValueResponse;
import com.tuespotsolutions.models.FilterValueResponseWithPagination;
import com.tuespotsolutions.models.FilterValuesRequest;
import com.tuespotsolutions.repository.FilterRepository;
import com.tuespotsolutions.repository.FilterValueRepository;
import com.tuespotsolutions.service.FilterValueService;
import com.tuespotsolutions.util.MicrosoftTeamMessageIntegration;

@Service
public class FilterValueServiceImpl implements FilterValueService {

	@Autowired
	private FilterValueRepository filterValueRepository;

	@Autowired
	private FilterRepository filterRepository;

	@Override
	public List<FilterValueResponse> addFilterValue(List<FilterValuesRequest> filterValuesRequest) {
		List<FilterValueResponse> filterValueResponses = new ArrayList<FilterValueResponse>();
		try {
		List<FilterValues> filterValues = new ArrayList<FilterValues>();
		filterValuesRequest.forEach(data->{
			FilterValues filterValue = new FilterValues();
			filterValue.setFilterValue(data.getFilterValue());
			Filters filters = this.filterRepository.findById(data.getFilterId())
					.orElseThrow(() -> new ResourceNotFoundException("Filter Not Found"));
			filterValue.setFilter(filters);
			filterValues.add(filterValue);
		});
		List<FilterValues> saveAll = this.filterValueRepository.saveAll(filterValues);
		saveAll.forEach(data->{
			FilterValueResponse filterValueResponse = new FilterValueResponse();
			filterValueResponse.setFilterValue(data.getFilterValue());
			filterValueResponse.setId(data.getId());
			filterValueResponses.add(filterValueResponse);
		});
		
		} catch (Exception e) {
       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return filterValueResponses;
	}

	@Override
	public FilterValueResponse updateFilterValue(FilterValuesRequest filterValuesRequest) {
		FilterValueResponse filterValueResponse = new FilterValueResponse();
        try {
		FilterValues filterValues = new FilterValues();
		filterValues.setId(filterValuesRequest.getId());
		filterValues.setFilterValue(filterValuesRequest.getFilterValue());
		Filters filters = this.filterRepository.findById(filterValuesRequest.getFilterId())
				.orElseThrow(() -> new ResourceNotFoundException("Filter Not Found"));
		filterValues.setFilter(filters);
		FilterValues save = this.filterValueRepository.save(filterValues);

		filterValueResponse.setFilterValue(save.getFilterValue());
		filterValueResponse.setId(save.getId());
		
		} catch (Exception e) {
		       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return filterValueResponse;
	}


	@Override
	public FilterValueResponseWithPagination getFilterList(String keyword, int page, int size) {
		FilterValueResponseWithPagination filterValueResponseWithPagination = new FilterValueResponseWithPagination();
		try {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));


			 Page<FilterValues> findAll;

			if ("N/A".equalsIgnoreCase(keyword)) {
				findAll = this.filterValueRepository.findAll(pageable);
			}
			else
			{

				System.out.println(keyword + " string only");


				Specification<FilterValues> filterValueSpecification = Specification.where(FilterValueSpecification.containsFilterValue(keyword)
						.or(FilterValueSpecification.containsFilter(keyword)));


				findAll = this.filterValueRepository.findAll(filterValueSpecification, pageable);

			}

			List<FilterValueResponse> filterValueResponses = new ArrayList<FilterValueResponse>();
		findAll.getContent().forEach(data -> {
			FilterValueResponse filterValueResponse = new FilterValueResponse();
			filterValueResponse.setFilterValue(data.getFilterValue());
			filterValueResponse.setId(data.getId());
			Filters filters = this.filterRepository.findById(data.getFilter().getId())
					.orElseThrow(() -> new ResourceNotFoundException("Filter Not Found"));
			FilterResponseForFilterValue filterResponse = new FilterResponseForFilterValue();
			filterResponse.setId(filters.getId());
			filterResponse.setFilteName(filters.getFilterName());
			filterValueResponse.setFilterResponse(filterResponse);
			filterValueResponses.add(filterValueResponse);
		});

		filterValueResponseWithPagination.setContent(filterValueResponses);
		filterValueResponseWithPagination.setLastPage(findAll.isLast());
		filterValueResponseWithPagination.setPageNumber(findAll.getNumber());
		filterValueResponseWithPagination.setPageSize(findAll.getSize());
		filterValueResponseWithPagination.setTotalElement(findAll.getTotalElements());
		filterValueResponseWithPagination.setTotalPages(findAll.getTotalPages());
		} catch (Exception e) {
		       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return filterValueResponseWithPagination;
	}

	@Override
	public FilterValueResponse getFilterById(Long id) {
		FilterValueResponse filterValueResponse = new FilterValueResponse();
		try {
		FilterValues filterValues = this.filterValueRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Filter Value Not Found"));
		filterValueResponse.setFilterValue(filterValues.getFilterValue());
		filterValueResponse.setId(filterValues.getId());
		Filters filters = this.filterRepository.findById(filterValues.getFilter().getId())
				.orElseThrow(() -> new ResourceNotFoundException("Filter Not Found"));
		FilterResponseForFilterValue filterResponse = new FilterResponseForFilterValue();
		filterResponse.setId(filters.getId());
		filterResponse.setFilteName(filters.getFilterName());
		filterValueResponse.setFilterResponse(filterResponse);
		
		} catch (Exception e) {
		       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
		return filterValueResponse;
	}

	@Override
	public void deleteFilterValue(Long id) {
		try {
		FilterValues filterValues = this.filterValueRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Filter Value Not Found"));
		this.filterValueRepository.delete(filterValues);
		
		} catch (Exception e) {
		       MicrosoftTeamMessageIntegration.sendMicrosoftTeamsMessageAllert(e);
		}
	}

	@Override
	public List<com.tuespotsolutions.models.FilterValues> getFilterValueByFilterValueName(String filterValueName) {
		List<FilterValues> filterValues = this.filterValueRepository.findByFilterValueContaining(filterValueName);
		List<com.tuespotsolutions.models.FilterValues> response = new ArrayList<com.tuespotsolutions.models.FilterValues>();
		if(!filterValues.isEmpty()) {
			filterValues.forEach(data->{
				com.tuespotsolutions.models.FilterValues filterValue = new com.tuespotsolutions.models.FilterValues();
				filterValue.setFilterValue(data.getFilterValue());
				filterValue.setId(data.getId());
				response.add(filterValue);
			});
		}else {
			throw new ResourceNotFoundException("Filter Value not found with filterValue : "+filterValueName);
		}
		return response;
	}

}

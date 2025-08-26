package com.tuespotsolutions.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.entity.LikeOnPost;
import com.tuespotsolutions.models.LikesOnPostRequest;
import com.tuespotsolutions.repository.LikeOnPostRepository;
import com.tuespotsolutions.service.LikesOnPostService;
import com.tuespotsolutions.util.DateUtils;

@Service
public class LikesOnPostServiceImpl implements LikesOnPostService {

	@Autowired
	private LikeOnPostRepository likeOnPostRepository;

	@Override
	public Map<String, Boolean> like(LikesOnPostRequest like) {
		Optional<LikeOnPost> liked = likeOnPostRepository.findByJobIdAndCompanyIdAndCandiateId(like.getJobId(),
				like.getCompanyId(), like.getCandidateId());
		Map<String, Boolean> response = new HashMap<String, Boolean>();
		if (liked.isPresent()) {
			this.likeOnPostRepository.deleteById(liked.get().getId());
			response.put("status", false);
		} else {
			LikeOnPost build = LikeOnPost.builder().id(like.getId()).companyId(like.getCompanyId())
					.jobId(like.getJobId()).candiateId(like.getCandidateId())
					.createdOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate())
					.modifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate()).build();
			this.likeOnPostRepository.save(build);
			response.put("status", true);
		}
		return response;
	}

}

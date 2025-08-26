package com.tuespotsolutions.service;

import java.util.List;

import com.tuespotsolutions.models.PostCommentResponse;
import com.tuespotsolutions.models.PostCommentsRequest;

public interface PostCommentsService {

	public PostCommentResponse savePostComment(PostCommentsRequest postCommentsRequest);
	
	public List<PostCommentResponse> getMoreComments(Long jobId, int pageNumber, int pageSize);
	
}

package com.tuespotsolutions.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.tuespotsolutions.customexception.InvalidFileFormatException;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.PostComments;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.enums.StorageType;
import com.tuespotsolutions.models.PostCommentResponse;
import com.tuespotsolutions.models.PostCommentsRequest;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.PostCommentsRepository;
import com.tuespotsolutions.repository.UploadStoragePreferenceRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.service.PostCommentsService;
import com.tuespotsolutions.util.DateUtils;
import com.tuespotsolutions.util.FileUploadS3;

@Service
public class PostCommentsServiceImpl implements PostCommentsService {

	@Autowired
	private PostCommentsRepository postCommentsRepository;

	@Autowired
	CandidateRepository candidateRepository;

	@Autowired
	UserRepository userRepository;

	@Autowired
	UploadStoragePreferenceRepository uploadStoragePreferenceRepository;

	@Autowired
	FileUploadS3 fileUploadS3;

	@Value("${application.bucket.name}")
	private String bucketName;

	@Value("${file.get.url}")
	private String candidateImageUrl;

	@Override
	public PostCommentResponse savePostComment(PostCommentsRequest message) {
		return entityToResponsePayLoad(this.postCommentsRepository.save(payloadToEntity(message)));
	}

	private PostCommentResponse entityToResponsePayLoad(PostComments save) {
		Optional<User> user = this.userRepository.findById(save.getCandidateId());
		Optional<Candidate> candiateDetail = this.candidateRepository.findById(user.get().getTypeId());
		Candidate candidate = candiateDetail.get();
		PostCommentResponse commentResponse = new PostCommentResponse();
		commentResponse.setId(save.getId());
		commentResponse.setCandiateId(user.get().getId());
		commentResponse.setCandidateName(candidate.getName());
		if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
		{
			String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
			commentResponse.setImage(fileImageUrl);
		}else {
			commentResponse.setImage(candidateImageUrl + candidate.getImage());
		}
		commentResponse.setMessage(save.getMessage());
		commentResponse.setCreatedAt(save.getCreatedOn());
		commentResponse.setModifiedAt(save.getModifiedOn());
		commentResponse.setStatus(save.isStatus());
		return commentResponse;
	}

	private PostComments payloadToEntity(PostCommentsRequest message) {
		PostComments postComments = PostComments.builder()
				.jobId(message.getJobId())
				.companyId(message.getCompanyId())
				.candidateId(message.getCandidateId())
				.message(message.getMessage())
				.createdOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate())
				.modifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate())
				.build();

		postComments.setStatus(true);  // Set status to true after building

		return postComments;
	}

	@Override
	public List<PostCommentResponse> getMoreComments(Long jobId, int pageNumber, int pageSize) {
		Pageable pageable = PageRequest.of(pageNumber, pageSize);
		List<PostComments> commentsList = this.postCommentsRepository.findTop10ByJobIdOrderByCreatedOnDesc(jobId,
				pageable);
		List<PostCommentResponse> response = new LinkedList<PostCommentResponse>();
		for (PostComments comment : commentsList) {
			Optional<User> user = this.userRepository.findById(comment.getCandidateId());
			if (user.isPresent()) {
				Optional<Candidate> candiateDetail = this.candidateRepository.findById(user.get().getTypeId());
				if (candiateDetail.isPresent() && comment.isStatus()) {
					Candidate candidate = candiateDetail.get();
					PostCommentResponse commentResponse = new PostCommentResponse();
					commentResponse.setId(comment.getId());
					commentResponse.setCandiateId(user.get().getId());
					commentResponse.setCandidateName(candidate.getName());
					if(candidate.getStorage() != null && candidate.getStorage().equalsIgnoreCase(StorageType.S3.name()))
					{
						String fileImageUrl = fileUploadS3.downloadFileFromS3( candidate.getImage());
						commentResponse.setImage(fileImageUrl);
					}else {
						commentResponse.setImage(candidateImageUrl + candidate.getImage());
					}
					commentResponse.setMessage(comment.getMessage());
					commentResponse.setCreatedAt(comment.getCreatedOn());
					commentResponse.setModifiedAt(comment.getModifiedOn());
					commentResponse.setStatus(comment.isStatus());

					response.add(commentResponse);
				}
			}
		}

		return response;
	}

}

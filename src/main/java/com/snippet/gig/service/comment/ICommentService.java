package com.snippet.gig.service.comment;

import com.snippet.gig.entity.Comment;
import com.snippet.gig.entity.User;
import com.snippet.gig.exception.ResourceNotFoundException;
import com.snippet.gig.requestDto.CreateCommentRequest;

import java.util.List;

public interface ICommentService {
    Comment createComment(CreateCommentRequest request, String username) throws ResourceNotFoundException;

    void deleteComment(Long commentId, String username) throws ResourceNotFoundException;

    List<Comment> getTaskComments(Long taskId) throws ResourceNotFoundException;

    List<Comment> getUserComments(String username) throws ResourceNotFoundException;

    List<User> getMentionedUsers(Long commentId);

//    TODO(Implement Comment Service)
    // basic crud operations
    // Other Read Operations
    // Other Update Operations
    // Other Delete Operations
}

package com.snippet.gig.service.comment;

import com.snippet.gig.entity.Comment;
import com.snippet.gig.entity.Role;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import com.snippet.gig.exception.BadRequestException;
import com.snippet.gig.exception.ResourceNotFoundException;
import com.snippet.gig.repository.CommentRepository;
import com.snippet.gig.repository.TaskRepository;
import com.snippet.gig.repository.UserRepository;
import com.snippet.gig.request.CreateCommentRequest;
import com.snippet.gig.request.SendEmailRequest;
import com.snippet.gig.service.email.IEmailService;
import com.snippet.gig.service.telegram.ITelegramService;
import com.snippet.gig.utils.AfterCommit;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CommentService implements ICommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final IEmailService emailService;
    private final ITelegramService telegramService;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository, TaskRepository taskRepository, IEmailService emailService, ITelegramService telegramService) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.emailService = emailService;
        this.telegramService = telegramService;
    }

    @Override
    public Comment createComment(CreateCommentRequest request, String username) throws ResourceNotFoundException {
        Comment comment = new Comment();
        comment.setContent(request.getContent());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        comment.setUser(user);
        user.getComments().add(comment);

        comment.setTimeStamp(LocalDate.now());

        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + request.getTaskId()));
        comment.setTask(task);


        commentRepository.save(comment);

        if (request.getMentionedUsers() != null) {
            for (String mentionedUsername : request.getMentionedUsers()) {
                if (mentionedUsername.equals(user.getUsername()))
                    throw new BadRequestException("Cannot mention yourself in a comment");

                User mentionedUser = userRepository.findByUsername(mentionedUsername)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + mentionedUsername));
                comment.getMentionedUsers().add(mentionedUser);
                mentionedUser.getMentionedComments().add(comment);

                userRepository.save(mentionedUser);

                String sendingMsg = "Hello " + mentionedUser.getUsername() + ",\n\n" +
                        "You were mentioned in a comment by " + user.getUsername() + " on task: " + task.getTitle() + ".\n\n" +
                        "Comment: " + comment.getContent() + "\n\n" +
                        "Best regards,\n" +
                        "The Gig Team";
                SendEmailRequest mailRequest = new SendEmailRequest();
                mailRequest.setTo(mentionedUser.getEmail());
                mailRequest.setSubject("You were mentioned in a comment");
                mailRequest.setBody(sendingMsg);
                emailService.sendEmail(mailRequest);

                // telegram bot notification can be added here if needed
                if (mentionedUser.getTelegramChatId() != null) {
                    String msg = sendingMsg;
                    Long chatId = mentionedUser.getTelegramChatId();
                    AfterCommit.run(() -> telegramService.sendMessage(chatId, msg));
                }
            }
        }

        commentRepository.save(comment);

        if (request.getParentCommentId() != null) {
            Comment parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found with id: " + request.getParentCommentId()));
            comment.setParentComment(parentComment);
            parentComment.getReplies().add(comment);

            commentRepository.save(parentComment);
        } else {
            task.getComments().add(comment);
        }

        userRepository.save(user);
        taskRepository.save(task);

        return comment;
    }

    @Override
    public void deleteComment(Long commentId, String username) throws ResourceNotFoundException {
        commentRepository.findById(commentId).ifPresentOrElse(comment -> {
            userRepository.findByUsername(username).ifPresentOrElse(user -> {
                boolean privileged = user.getRoles().stream()
                        .map(Role::getName)
                        .anyMatch(n -> n.equals("ADMIN") || n.equals("MANAGER"));

                if (privileged || comment.getUser().getUsername().equals(username)) {
                    commentRepository.deleteCommentAndRelationships(commentId);
                } else {
                    throw new AccessDeniedException("You are not authorized to delete this comment");
                }
            }, () -> {
                throw new ResourceNotFoundException("User not found with username: " + username);
            });
        }, () -> {
            throw new ResourceNotFoundException("Comment not found with id: " + commentId);
        });
    }

    @Override
    public List<Comment> getTaskComments(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        if (task.getComments().isEmpty())
            throw new ResourceNotFoundException("No comments found for this task");

        return task.getComments();
    }

    @Override
    public List<Comment> getUserComments(String username) throws ResourceNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User with username: " + username + " not found"));

        List<Comment> comments = user.getComments();

        if (comments.isEmpty()) {
            throw new ResourceNotFoundException("No comments found for user: " + username);
        }

        return comments;
    }

    @Override
    public List<User> getMentionedUsers(Long commentId) {
        Comment comment = commentRepository.findById(commentId).orElseThrow(
                () -> new ResourceNotFoundException("Comment not found with id: " + commentId)
        );

        if (comment.getMentionedUsers().isEmpty()) {
            throw new ResourceNotFoundException("No mentioned users found for comment with id: " + commentId);
        }

        return comment.getMentionedUsers();
    }
}

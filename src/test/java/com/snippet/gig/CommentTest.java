package com.snippet.gig;

import com.snippet.gig.entity.Comment;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommentTest extends AbstractIntegrationTest {

    private User author;
    private User stranger;
    private User manager;
    private Task task;

    @BeforeEach
    void setUpData() {
        author = saveUser("USER");
        stranger = saveUser("USER");
        manager = saveUser("MANAGER");
        task = saveTask(null);
    }

    private Map<String, Object> commentBody(String content) {
        Map<String, Object> body = new HashMap<>();
        body.put("content", content);
        body.put("taskId", task.getId());
        return body;
    }

    private ResultActions createComment(User caller, Map<String, Object> body) throws Exception {
        return mvc.perform(post("/api/v1/comments/private/create-comment")
                .header(AUTH, bearer(caller))
                .contentType(JSON)
                .content(json(body)));
    }

    private ResultActions deleteComment(User caller, Long commentId) throws Exception {
        return mvc.perform(delete("/api/v1/comments/private/delete-comment")
                .param("commentId", String.valueOf(commentId))
                .header(AUTH, bearer(caller)));
    }

    private Optional<Comment> findByContent(String content) {
        return commentRepository.findAll().stream()
                .filter(c -> content.equals(c.getContent()))
                .findFirst();
    }

    @Test
    void commentOwnerComesFromTokenNotFromBody() throws Exception {
        String content = unique("hello");
        Map<String, Object> body = commentBody(content);
        body.put("username", stranger.getUsername()); // koi aur ke naam se comment karne ki koshish

        createComment(author, body).andExpect(status().is2xxSuccessful());

        Comment saved = findByContent(content).orElseThrow();
        assertThat(saved.getUser().getUsername()).isEqualTo(author.getUsername());
    }

    @Test
    void blankContentIsRejected() throws Exception {
        createComment(author, commentBody("   ")).andExpect(status().isBadRequest());
    }

    @Test
    void tooLongContentIsRejected() throws Exception {
        createComment(author, commentBody("x".repeat(2001))).andExpect(status().isBadRequest());
    }

    @Test
    void strangerCannotDeleteSomeoneElsesComment() throws Exception {
        String content = unique("mine");
        createComment(author, commentBody(content)).andExpect(status().is2xxSuccessful());
        Long id = findByContent(content).orElseThrow().getId();

        deleteComment(stranger, id).andExpect(status().is4xxClientError());

        assertThat(findByContent(content)).isPresent();
    }

    @Test
    void ownerCanDeleteOwnComment() throws Exception {
        String content = unique("mine");
        createComment(author, commentBody(content)).andExpect(status().is2xxSuccessful());
        Long id = findByContent(content).orElseThrow().getId();

        deleteComment(author, id).andExpect(status().is2xxSuccessful());

        assertThat(findByContent(content)).isEmpty();
    }

    @Test
    void managerCanDeleteAnyComment() throws Exception {
        String content = unique("mine");
        createComment(author, commentBody(content)).andExpect(status().is2xxSuccessful());
        Long id = findByContent(content).orElseThrow().getId();

        deleteComment(manager, id).andExpect(status().is2xxSuccessful());

        assertThat(findByContent(content)).isEmpty();
    }

    @Test
    void failedMentionRollsBackCommentAndSendsNoMail() throws Exception {
        String content = unique("rollback");
        Map<String, Object> body = commentBody(content);
        body.put("mentionedUsers", List.of(stranger.getUsername(), "nobody" + unique("x")));

        createComment(author, body).andExpect(status().isNotFound());

        assertThat(findByContent(content)).isEmpty();
        verify(mailSender, after(500).never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void validMentionSendsMailAfterCommit() throws Exception {
        Map<String, Object> body = commentBody(unique("mention"));
        body.put("mentionedUsers", List.of(stranger.getUsername()));

        createComment(author, body).andExpect(status().is2xxSuccessful());

        verify(mailSender, timeout(3000)).send(argThat((SimpleMailMessage m) ->
                m.getTo() != null && Arrays.asList(m.getTo()).contains(stranger.getEmail())));
    }
}

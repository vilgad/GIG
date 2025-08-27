package com.snippet.gig.repository;

import com.snippet.gig.entity.Comment;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Modifying
    @Transactional
    @Query(value = """
            DELETE FROM users_comments WHERE comments_id = :commentId;
            DELETE FROM task_comments WHERE comments_id = :commentId;
            DELETE FROM comment_mentioned_users WHERE mentioned_comments_id = :commentId;
            DELETE FROM comment WHERE parent_id = :commentId;
            DELETE FROM comment WHERE id = :commentId
            """, nativeQuery = true)
    void deleteCommentAndRelationships(@Param("commentId") Long commentId);;
}

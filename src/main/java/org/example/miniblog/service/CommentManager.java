package org.example.miniblog.service;

import org.example.miniblog.dao.entities.Comment;

import java.util.List;

public interface CommentManager {
    Comment addComment(Comment comment);
    List<Comment> getCommentsByPost(Long postId);
    void deleteComment(Long id);
}
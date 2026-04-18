package org.example.miniblog.service;

import org.example.miniblog.dao.entities.Post;

import java.util.List;

public interface PostManager {
    Post createPost(Post post);
    Post getPostById(Long id);
    List<Post> getAllPosts();
    List<Post> getPostsByAuthor(Long authorId);
    Post updatePost(Long id, Post post);
    void deletePost(Long id);
}
package org.example.miniblog.web;

import org.example.miniblog.dao.entities.Post;
import org.example.miniblog.dao.entities.Comment;
import org.example.miniblog.dao.entities.Reaction;
import org.example.miniblog.dao.entities.ReactionType;
import org.example.miniblog.service.CommentManager;
import org.example.miniblog.service.PostManager;
import org.example.miniblog.service.ReactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class RestPostController {

    @Autowired
    private PostManager postManager;

    @Autowired
    private CommentManager commentManager;

    @Autowired
    private ReactionManager reactionManager;

    @PostMapping
    public Post createPost(@RequestBody Post post) {
        return postManager.createPost(post);
    }

    @GetMapping
    public List<Post> getAllPosts() {
        return postManager.getAllPosts();
    }

    @GetMapping("/{id}")
    public Post getPost(@PathVariable Long id) {
        return postManager.getPostById(id);
    }

    @PutMapping("/{id}")
    public Post updatePost(@PathVariable Long id, @RequestBody Post post) {
        return postManager.updatePost(id, post);
    }

    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable Long id) {
        postManager.deletePost(id);
    }

    // Comments via REST
    @GetMapping("/{postId}/comments")
    public List<Comment> getComments(@PathVariable Long postId) {
        return commentManager.getCommentsByPost(postId);
    }

    @PostMapping("/{postId}/comments")
    public Comment addComment(@PathVariable Long postId, @RequestBody Comment comment) {
        Post post = postManager.getPostById(postId);
        comment.setPost(post);
        return commentManager.addComment(comment);
    }

    // Reactions via REST
    @PostMapping("/{postId}/react")
    public Reaction react(@PathVariable Long postId,
                          @RequestParam Long userId,
                          @RequestParam String type) {
        return reactionManager.reactToPost(userId, postId, ReactionType.valueOf(type));
    }

    @DeleteMapping("/{postId}/react")
    public void removeReaction(@PathVariable Long postId, @RequestParam Long userId) {
        reactionManager.removeReaction(userId, postId);
    }
}
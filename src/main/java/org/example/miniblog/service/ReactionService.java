package org.example.miniblog.service;

import org.example.miniblog.dao.entities.Post;
import org.example.miniblog.dao.entities.Reaction;
import org.example.miniblog.dao.entities.ReactionType;
import org.example.miniblog.dao.entities.User;
import org.example.miniblog.dao.repositories.PostRepository;
import org.example.miniblog.dao.repositories.ReactionRepository;
import org.example.miniblog.dao.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ReactionService implements ReactionManager {

    @Autowired
    private ReactionRepository reactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Override
    @Transactional
    public Reaction reactToPost(Long userId, Long postId, ReactionType type) {
        // If user already reacted, update the reaction type
        Optional<Reaction> existing = reactionRepository.findByUserIdAndPostId(userId, postId);
        if (existing.isPresent()) {
            Reaction r = existing.get();
            r.setType(type);
            return reactionRepository.save(r);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Reaction reaction = Reaction.builder()
                .user(user)
                .post(post)
                .type(type)
                .build();
        return reactionRepository.save(reaction);
    }

    @Override
    @Transactional
    public void removeReaction(Long userId, Long postId) {
        reactionRepository.findByUserIdAndPostId(userId, postId)
                .ifPresent(reactionRepository::delete);
    }

    @Override
    public Optional<Reaction> getUserReaction(Long userId, Long postId) {
        return reactionRepository.findByUserIdAndPostId(userId, postId);
    }

    @Override
    public long countReactions(Long postId) {
        return reactionRepository.countByPostId(postId);
    }
}
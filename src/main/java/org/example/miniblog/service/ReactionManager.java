package org.example.miniblog.service;

import org.example.miniblog.dao.entities.Reaction;
import org.example.miniblog.dao.entities.ReactionType;

import java.util.Optional;

public interface ReactionManager {
    Reaction reactToPost(Long userId, Long postId, ReactionType type);
    void removeReaction(Long userId, Long postId);
    Optional<Reaction> getUserReaction(Long userId, Long postId);
    long countReactions(Long postId);
}
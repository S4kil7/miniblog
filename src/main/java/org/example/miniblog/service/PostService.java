package org.example.miniblog.service;

import org.example.miniblog.dao.entities.Post;
import org.example.miniblog.dao.entities.Tag;
import org.example.miniblog.dao.entities.VideoPost;
import org.example.miniblog.dao.repositories.PostRepository;
import org.example.miniblog.dao.repositories.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PostService implements PostManager {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private TagRepository tagRepository;

    @Override
    public Post createPost(Post post) {
        return postRepository.save(post);
    }

    @Override
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found: " + id));
    }

    @Override
    public List<Post> getAllPosts() {
        return postRepository.findAllOrderByCreatedAtDesc();
    }

    @Override
    public List<Post> getPostsByAuthor(Long authorId) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }

    @Override
    @Transactional
    public Post updatePost(Long id, Post post) {
        Post existing = getPostById(id);
        existing.setTitle(post.getTitle());
        existing.setContent(post.getContent());
        return postRepository.save(existing);
    }

    @Override
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    @Transactional
    public Post createPostWithTags(Post post, List<String> tagNames) {
        List<Tag> tags = resolveTags(tagNames);
        post.setTags(tags);
        return postRepository.save(post);
    }

    @Transactional
    public VideoPost createVideoPost(String title, String content, String videoUrl,
                                     org.example.miniblog.dao.entities.User author,
                                     List<String> tagNames) {
        // Convertir l'URL YouTube normale en URL embed pour l'iframe
        String embedUrl = toEmbedUrl(videoUrl);

        VideoPost videoPost = new VideoPost();
        videoPost.setTitle(title);
        videoPost.setContent(content);
        videoPost.setVideoUrl(embedUrl);
        videoPost.setAuthor(author);
        videoPost.setTags(resolveTags(tagNames));
        return (VideoPost) postRepository.save(videoPost);
    }

    // Méthode utilitaire : résoudre/créer les tags
    private List<Tag> resolveTags(List<String> tagNames) {
        List<Tag> tags = new ArrayList<>();
        for (String name : tagNames) {
            if (name == null || name.isBlank()) continue;
            Tag tag = tagRepository.findByName(name.trim().toLowerCase())
                    .orElseGet(() -> tagRepository.save(
                            Tag.builder().name(name.trim().toLowerCase()).build()));
            tags.add(tag);
        }
        return tags;
    }

    // Méthode utilitaire : convertir URL YouTube → URL embed
    private String toEmbedUrl(String url) {
        if (url == null) return "";
        // https://www.youtube.com/watch?v=ID  →  https://www.youtube.com/embed/ID
        if (url.contains("watch?v=")) {
            String videoId = url.substring(url.indexOf("watch?v=") + 8);
            if (videoId.contains("&")) videoId = videoId.substring(0, videoId.indexOf("&"));
            return "https://www.youtube.com/embed/" + videoId;
        }
        // https://youtu.be/ID  →  https://www.youtube.com/embed/ID
        if (url.contains("youtu.be/")) {
            String videoId = url.substring(url.indexOf("youtu.be/") + 9);
            return "https://www.youtube.com/embed/" + videoId;
        }
        return url; // déjà en format embed ou autre URL
    }
}

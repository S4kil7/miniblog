package org.example.miniblog.web;

import jakarta.servlet.http.HttpSession;
import org.example.miniblog.dao.entities.*;
import org.example.miniblog.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostManager postManager;

    @Autowired
    private PostService postService;

    @Autowired
    private UserManager userManager;

    @Autowired
    private CommentManager commentManager;

    @Autowired
    private ReactionManager reactionManager;

    // ─── FEED (all posts) ────────────────────────────────────
    @GetMapping
    public String feed(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        List<Post> allPosts = postManager.getAllPosts();

        // Map postId → réaction du user connecté (pour afficher la réaction active dans feed)
        Map<Long, ReactionType> myReactions = new HashMap<>();
        for (Post p : allPosts) {
            reactionManager.getUserReaction(userId, p.getId())
                    .ifPresent(r -> myReactions.put(p.getId(), r.getType()));
        }

        model.addAttribute("posts", allPosts);
        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("userId", userId);
        model.addAttribute("reactionTypes", ReactionType.values());
        model.addAttribute("myReactions", myReactions);
        return "posts/feed";
    }

    // ─── PROFILE (mes posts) ─────────────────────────────────
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        model.addAttribute("myPosts", postManager.getPostsByAuthor(userId));
        model.addAttribute("username", session.getAttribute("username"));
        return "posts/profile";
    }

    // ─── VIEW single post + comments ─────────────────────────
    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        Post post = postManager.getPostById(id);
        List<Comment> comments = commentManager.getCommentsByPost(id);
        Optional<Reaction> myReaction = reactionManager.getUserReaction(userId, id);
        long reactionCount = reactionManager.countReactions(id);

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("myReaction", myReaction.orElse(null));
        model.addAttribute("reactionCount", reactionCount);
        model.addAttribute("reactionTypes", ReactionType.values());
        model.addAttribute("newComment", new Comment());
        model.addAttribute("userId", userId);
        model.addAttribute("username", session.getAttribute("username"));
        // Passer le type réel du post pour Thymeleaf
        model.addAttribute("isVideoPost", post instanceof VideoPost);
        model.addAttribute("videoUrl", post instanceof VideoPost ? ((VideoPost) post).getVideoUrl() : null);
        return "posts/view";
    }

    // ─── ADD ARTICLE form ────────────────────────────────────
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        model.addAttribute("username", session.getAttribute("username"));
        return "posts/add";
    }

    @PostMapping("/add")
    public String createPost(@RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(required = false, defaultValue = "") String tags,
                             HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        User author = userManager.getUserById(userId);

        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);

        List<String> tagList = Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .toList();

        postService.createPostWithTags(post, tagList);
        return "redirect:/posts";
    }

    // ─── ADD VIDEO POST ──────────────────────────────────────
    @GetMapping("/add-video")
    public String showAddVideoForm(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        model.addAttribute("username", session.getAttribute("username"));
        return "posts/add-video";
    }

    @PostMapping("/add-video")
    public String createVideoPost(@RequestParam String title,
                                  @RequestParam(required = false, defaultValue = "") String content,
                                  @RequestParam String videoUrl,
                                  @RequestParam(required = false, defaultValue = "") String tags,
                                  HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        User author = userManager.getUserById(userId);

        List<String> tagList = Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .toList();

        postService.createVideoPost(title, content, videoUrl, author, tagList);
        return "redirect:/posts";
    }

    // ─── EDIT POST ───────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        Post post = postManager.getPostById(id);

        if (!post.getAuthor().getId().equals(userId)) return "redirect:/posts";

        model.addAttribute("post", post);
        model.addAttribute("username", session.getAttribute("username"));
        return "posts/edit";
    }

    @PostMapping("/edit/{id}")
    public String updatePost(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String content,
                             HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        Post existing = postManager.getPostById(id);
        if (!existing.getAuthor().getId().equals(userId)) return "redirect:/posts";

        existing.setTitle(title);
        existing.setContent(content);
        postManager.updatePost(id, existing);
        return "redirect:/posts/" + id;
    }

    // ─── DELETE POST ─────────────────────────────────────────
    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        Post post = postManager.getPostById(id);
        if (!post.getAuthor().getId().equals(userId)) return "redirect:/posts";

        postManager.deletePost(id);
        return "redirect:/posts";
    }

    // ─── ADD COMMENT ─────────────────────────────────────────
    @PostMapping("/{postId}/comment")
    public String addComment(@PathVariable Long postId,
                             @RequestParam String content,
                             HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        User author = userManager.getUserById(userId);
        Post post = postManager.getPostById(postId);

        Comment comment = Comment.builder()
                .content(content)
                .post(post)
                .author(author)
                .build();
        commentManager.addComment(comment);
        return "redirect:/posts/" + postId;
    }

    // ─── DELETE COMMENT ──────────────────────────────────────
    @GetMapping("/{postId}/comment/delete/{commentId}")
    public String deleteComment(@PathVariable Long postId,
                                @PathVariable Long commentId,
                                HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        commentManager.deleteComment(commentId);
        return "redirect:/posts/" + postId;
    }

    // ─── REACT TO POST (depuis feed → retour feed) ───────────
    @PostMapping("/{postId}/react")
    public String react(@PathVariable Long postId,
                        @RequestParam String type,
                        @RequestParam(required = false, defaultValue = "post") String from,
                        HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Long userId = (Long) session.getAttribute("userId");
        reactionManager.reactToPost(userId, postId, ReactionType.valueOf(type));

        // "from=feed" → retour au feed, sinon retour au post
        return "feed".equals(from) ? "redirect:/posts" : "redirect:/posts/" + postId;
    }

    // ─── REMOVE REACTION ─────────────────────────────────────
    @GetMapping("/{postId}/react/remove")
    public String removeReaction(@PathVariable Long postId,
                                 @RequestParam(required = false, defaultValue = "post") String from,
                                 HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        reactionManager.removeReaction(userId, postId);
        return "feed".equals(from) ? "redirect:/posts" : "redirect:/posts/" + postId;
    }
}

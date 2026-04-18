package org.example.miniblog.web;

import jakarta.servlet.http.HttpSession;
import org.example.miniblog.dao.entities.User;
import org.example.miniblog.service.UserManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserManager userManager;

    // ─── LOGIN ───────────────────────────────────────────────
    @GetMapping("/login")
    public String showLogin(HttpSession session) {
        if (session.getAttribute("userId") != null) return "redirect:/posts";
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        Optional<User> user = userManager.login(username, password);
        if (user.isPresent()) {
            session.setAttribute("userId", user.get().getId());
            session.setAttribute("username", user.get().getUsername());
            return "redirect:/posts";
        }
        model.addAttribute("error", "Identifiants incorrects. Réessayez.");
        return "auth/login";
    }

    // ─── REGISTER ────────────────────────────────────────────
    @GetMapping("/register")
    public String showRegister(HttpSession session) {
        if (session.getAttribute("userId") != null) return "redirect:/posts";
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String email,
                             HttpSession session,
                             Model model) {
        if (userManager.usernameExists(username)) {
            model.addAttribute("error", "Ce nom d'utilisateur est déjà pris.");
            return "auth/register";
        }
        User newUser = User.builder()
                .username(username)
                .password(password)
                .email(email)
                .build();
        User saved = userManager.register(newUser);
        session.setAttribute("userId", saved.getId());
        session.setAttribute("username", saved.getUsername());
        return "redirect:/posts";
    }

    // ─── LOGOUT ──────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ─── ROOT redirect ────────────────────────────────────────
    @GetMapping("/")
    public String root(HttpSession session) {
        if (session.getAttribute("userId") != null) return "redirect:/posts";
        return "redirect:/login";
    }
}
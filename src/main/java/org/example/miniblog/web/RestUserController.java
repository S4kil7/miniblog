package org.example.miniblog.web;

import org.example.miniblog.dao.entities.User;
import org.example.miniblog.service.UserManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class RestUserController {

    @Autowired
    private UserManager userManager;

    @PostMapping
    public User createUser(@RequestBody User user) {
        return userManager.register(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userManager.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userManager.getUserById(id);
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userManager.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userManager.deleteUser(id);
    }
}
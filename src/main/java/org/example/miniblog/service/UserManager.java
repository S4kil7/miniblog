package org.example.miniblog.service;

import org.example.miniblog.dao.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserManager {
    User register(User user);
    Optional<User> login(String username, String password);
    User getUserById(Long id);
    List<User> getAllUsers();
    User updateUser(Long id, User user);
    void deleteUser(Long id);
    boolean usernameExists(String username);
}
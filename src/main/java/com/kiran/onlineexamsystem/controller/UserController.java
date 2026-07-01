package com.kiran.onlineexamsystem.controller;

import com.kiran.onlineexamsystem.entity.User;
import com.kiran.onlineexamsystem.exception.InvalidCredentialsException;
import com.kiran.onlineexamsystem.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create User
    @PostMapping
    public User saveUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    // Get All Users (ADMIN only - already enforced in SecurityConfig)
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Get User by ID - only self or ADMIN
    @GetMapping("/{id}")
    public Optional<User> getUserById(@PathVariable Long id) {

        Optional<User> user = userService.getUserById(id);

        if (user.isPresent()) {
            checkOwnershipOrAdmin(user.get().getEmail());
        }

        return user;
    }

    // Update User - only self or ADMIN
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id,
                           @RequestBody User user) {

        User existingUser = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        checkOwnershipOrAdmin(existingUser.getEmail());

        return userService.updateUser(id, user);
    }

    // Delete User (ADMIN only - already enforced in SecurityConfig)
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "User deleted successfully!";
    }

    // Helper method: checks if the logged-in user matches the target user, or is an ADMIN
    private void checkOwnershipOrAdmin(String targetEmail) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String loggedInEmail = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isSelf = loggedInEmail.equals(targetEmail);

        if (!isAdmin && !isSelf) {
            throw new InvalidCredentialsException("You are not allowed to access this resource");
        }
    }
}
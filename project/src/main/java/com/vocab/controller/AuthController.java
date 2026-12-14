package com.vocab.controller;

import com.vocab.dto.AuthRequest;
import com.vocab.dto.AuthResponse;
import com.vocab.entity.User;
import com.vocab.security.JwtService;
import com.vocab.security.LoginRateLimiter;
import com.vocab.security.SecurityUtil;
import com.vocab.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;

    public AuthController(UserService userService, JwtService jwtService, LoginRateLimiter rateLimiter) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest req) {
        User user = userService.register(req.getName(), req.getPassword());
        return new AuthResponse(jwtService.generate(user.getId(), user.getName()), user.getId(), user.getName());
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest req) {
        rateLimiter.assertAllowed(req.getName());
        try {
            User user = userService.authenticate(req.getName(), req.getPassword());
            rateLimiter.onSuccess(req.getName());
            return new AuthResponse(jwtService.generate(user.getId(), user.getName()), user.getId(), user.getName());
        } catch (ResponseStatusException e) {
            if (e.getStatus() == HttpStatus.UNAUTHORIZED) {
                rateLimiter.onFailure(req.getName());
            }
            throw e;
        }
    }

    @GetMapping("/me")
    public AuthResponse me() {
        User user = userService.findById(SecurityUtil.currentUserId());
        return new AuthResponse(null, user.getId(), user.getName());
    }
}

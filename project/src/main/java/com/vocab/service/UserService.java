package com.vocab.service;

import com.vocab.entity.User;
import com.vocab.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String rawName, String rawPassword) {
        throw new UnsupportedOperationException("TDD Red: UserService.register not implemented");
    }

    public User authenticate(String rawName, String rawPassword) {
        throw new UnsupportedOperationException("TDD Red: UserService.authenticate not implemented");
    }

    public User findById(Long id) {
        throw new UnsupportedOperationException("TDD Red: UserService.findById not implemented");
    }

    public User updateSettings(Long id, Integer newLimit, Integer reviewLimit) {
        throw new UnsupportedOperationException("TDD Red: UserService.updateSettings not implemented");
    }
}

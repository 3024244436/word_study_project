package com.vocab.service;

import com.vocab.entity.User;
import com.vocab.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userMapper, passwordEncoder);
    }

    @Test
    void register_rejectsBlankUsername_andWeakPassword() {
        ResponseStatusException blankUser = assertThrows(ResponseStatusException.class,
                () -> userService.register("   ", "abc123"));
        assertEquals(HttpStatus.BAD_REQUEST, blankUser.getStatus());

        ResponseStatusException weakPw = assertThrows(ResponseStatusException.class,
                () -> userService.register("alice", "12345"));
        assertEquals(HttpStatus.BAD_REQUEST, weakPw.getStatus());

        ResponseStatusException lettersOnly = assertThrows(ResponseStatusException.class,
                () -> userService.register("alice", "abcdef"));
        assertEquals(HttpStatus.BAD_REQUEST, lettersOnly.getStatus());
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(userMapper.selectCount(any())).thenReturn(1L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.register("alice", "pass123"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void register_hashesPasswordAndSavesUser() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        User created = userService.register(" alice ", "pass123");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertEquals("alice", saved.getName());
        assertNotEquals("pass123", saved.getPassword());
        assertTrue(passwordEncoder.matches("pass123", saved.getPassword()));
        assertEquals("alice", created.getName());
    }

    @Test
    void authenticate_returnsUserOnMatch_andThrows401OnMismatch() {
        User u = new User();
        u.setId(1L);
        u.setName("alice");
        u.setPassword(passwordEncoder.encode("pass123"));
        when(userMapper.selectOne(any())).thenReturn(u);

        User ok = userService.authenticate("alice", "pass123");
        assertEquals(1L, ok.getId());

        ResponseStatusException bad = assertThrows(ResponseStatusException.class,
                () -> userService.authenticate("alice", "wrong999"));
        assertEquals(HttpStatus.UNAUTHORIZED, bad.getStatus());
    }

    @Test
    void updateSettings_clampsLimitsToValidRange() {
        User u = new User();
        u.setId(1L);
        u.setDailyNewLimit(20);
        u.setDailyReviewLimit(200);
        when(userMapper.selectById(1L)).thenReturn(u);

        User updated = userService.updateSettings(1L, 999, -10);

        assertEquals(500, updated.getDailyNewLimit());
        assertEquals(0, updated.getDailyReviewLimit());
        verify(userMapper).updateById(u);
    }
}

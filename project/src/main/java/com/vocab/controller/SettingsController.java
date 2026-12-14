package com.vocab.controller;

import com.vocab.dto.SettingsDto;
import com.vocab.entity.User;
import com.vocab.security.SecurityUtil;
import com.vocab.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final UserService userService;

    public SettingsController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public SettingsDto get() {
        User u = userService.findById(SecurityUtil.currentUserId());
        return toDto(u);
    }

    @PutMapping
    public SettingsDto update(@RequestBody SettingsDto body) {
        User u = userService.updateSettings(SecurityUtil.currentUserId(), body.getDailyNewLimit(), body.getDailyReviewLimit());
        return toDto(u);
    }

    private SettingsDto toDto(User u) {
        SettingsDto d = new SettingsDto();
        d.setDailyNewLimit(u.getDailyNewLimit() == null ? 20 : u.getDailyNewLimit());
        d.setDailyReviewLimit(u.getDailyReviewLimit() == null ? 200 : u.getDailyReviewLimit());
        return d;
    }
}

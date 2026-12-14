package com.vocab.controller;

import com.vocab.dto.QuizQuestion;
import com.vocab.entity.Word;
import com.vocab.security.SecurityUtil;
import com.vocab.service.ReviewService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/due")
    public List<Word> due(@RequestParam(required = false) Long wordbookId,
                          @RequestParam(required = false) Integer limit) {
        return service.due(SecurityUtil.currentUserId(), wordbookId, limit);
    }

    @GetMapping("/quiz")
    public List<QuizQuestion> quiz(@RequestParam(required = false) Long wordbookId,
                                   @RequestParam(required = false, defaultValue = "false") boolean wrong,
                                   @RequestParam(required = false, defaultValue = "false") boolean extra,
                                   @RequestParam(required = false) Integer limit) {
        return service.quiz(SecurityUtil.currentUserId(), wordbookId, wrong, extra, limit);
    }

    @PostMapping("/{id}")
    public Word review(@PathVariable Long id, @RequestParam String grade) {
        return service.review(id, grade, SecurityUtil.currentUserId());
    }

    @PostMapping("/{id}/master")
    public Word master(@PathVariable Long id) {
        return service.setMastered(id, true, SecurityUtil.currentUserId());
    }

    @DeleteMapping("/{id}/master")
    public Word unmaster(@PathVariable Long id) {
        return service.setMastered(id, false, SecurityUtil.currentUserId());
    }
}

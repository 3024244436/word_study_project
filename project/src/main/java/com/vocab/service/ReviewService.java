package com.vocab.service;

import com.vocab.dto.QuizQuestion;
import com.vocab.entity.Word;
import com.vocab.mapper.UserMapper;
import com.vocab.mapper.WordMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final WordMapper wordMapper;
    private final WordService wordService;
    private final UserMapper userMapper;
    private final StatsService statsService;

    public ReviewService(WordMapper wordMapper, WordService wordService,
                         UserMapper userMapper, StatsService statsService) {
        this.wordMapper = wordMapper;
        this.wordService = wordService;
        this.userMapper = userMapper;
        this.statsService = statsService;
    }

    public List<Word> due(Long userId, Long wordbookId, Integer limit) {
        throw new UnsupportedOperationException("TDD Red: ReviewService.due not implemented");
    }

    public List<QuizQuestion> quiz(Long userId, Long wordbookId, boolean wrongOnly, boolean extra, Integer limit) {
        throw new UnsupportedOperationException("TDD Red: ReviewService.quiz not implemented");
    }

    public Word review(Long id, String grade, Long userId) {
        throw new UnsupportedOperationException("TDD Red: ReviewService.review not implemented");
    }

    public Word setMastered(Long id, boolean mastered, Long userId) {
        throw new UnsupportedOperationException("TDD Red: ReviewService.setMastered not implemented");
    }
}

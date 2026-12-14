package com.vocab.service;

import com.vocab.entity.ReviewLog;
import com.vocab.mapper.ReviewLogMapper;
import com.vocab.mapper.UserMapper;
import com.vocab.mapper.WordMapper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StatsService {

    private final ReviewLogMapper logMapper;
    private final WordMapper wordMapper;
    private final UserMapper userMapper;

    public StatsService(ReviewLogMapper logMapper, WordMapper wordMapper, UserMapper userMapper) {
        this.logMapper = logMapper;
        this.wordMapper = wordMapper;
        this.userMapper = userMapper;
    }

    public ReviewLog todayLog(Long userId) {
        throw new UnsupportedOperationException("TDD Red: StatsService.todayLog not implemented");
    }

    public void record(Long userId, boolean wasNew, boolean correct) {
        throw new UnsupportedOperationException("TDD Red: StatsService.record not implemented");
    }

    public Map<String, Object> stats(Long userId) {
        throw new UnsupportedOperationException("TDD Red: StatsService.stats not implemented");
    }
}

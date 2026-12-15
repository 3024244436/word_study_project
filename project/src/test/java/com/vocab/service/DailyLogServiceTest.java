package com.vocab.service;

import com.vocab.entity.ReviewLog;
import com.vocab.mapper.ReviewLogMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DailyLogServiceTest {

    @Mock
    private ReviewLogMapper logMapper;

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsService(logMapper);
    }

    @Test
    void record_createsOrIncrementsTodayLogForDailyLimits() {
        when(logMapper.selectOne(any())).thenReturn(null);
        statsService.record(1L, true, true);
        verify(logMapper).insert(any(ReviewLog.class));

        ReviewLog existing = new ReviewLog();
        existing.setUserId(1L);
        existing.setLogDate(LocalDate.now());
        existing.setReviewed(5);
        existing.setCorrect(4);
        existing.setNewCount(2);
        when(logMapper.selectOne(any())).thenReturn(existing);

        statsService.record(1L, false, false);
        assertEquals(6, existing.getReviewed());
        assertEquals(4, existing.getCorrect());
        assertEquals(2, existing.getNewCount());
        verify(logMapper).updateById(existing);
    }
}

package com.vocab.service;

import com.vocab.entity.ReviewLog;
import com.vocab.entity.User;
import com.vocab.mapper.ReviewLogMapper;
import com.vocab.mapper.UserMapper;
import com.vocab.mapper.WordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private ReviewLogMapper logMapper;
    @Mock
    private WordMapper wordMapper;
    @Mock
    private UserMapper userMapper;

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsService(logMapper, wordMapper, userMapper);
    }

    @Test
    void record_createsOrIncrementsTodayLog() {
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

    @Test
    @SuppressWarnings("unchecked")
    void stats_computesStreak_84DayHeatmap_andRemainingPlan() {
        LocalDate today = LocalDate.now();
        ReviewLog yesterdayLog = new ReviewLog();
        yesterdayLog.setLogDate(today.minusDays(1));
        yesterdayLog.setReviewed(10);
        yesterdayLog.setCorrect(9);
        yesterdayLog.setNewCount(5);

        ReviewLog todayLog = new ReviewLog();
        todayLog.setLogDate(today);
        todayLog.setReviewed(12);
        todayLog.setCorrect(10);
        todayLog.setNewCount(8);

        when(logMapper.selectList(any())).thenReturn(Arrays.asList(yesterdayLog, todayLog));

        User u = new User();
        u.setId(1L);
        u.setDailyNewLimit(20);
        u.setDailyReviewLimit(200);
        when(userMapper.selectById(1L)).thenReturn(u);

        when(wordMapper.selectCount(any()))
                .thenReturn(15L)  // newAvail
                .thenReturn(10L)  // reviewAvail
                .thenReturn(5L)   // tomorrowDue
                .thenReturn(100L) // total
                .thenReturn(50L)  // learned
                .thenReturn(25L)  // due
                .thenReturn(3L)   // mistakes
                .thenReturn(10L); // mastered

        Map<String, Object> out = statsService.stats(1L);

        assertEquals(2, out.get("streak"));
        assertEquals(12, out.get("todayReviewed"));
        assertEquals(12, out.get("newRemaining"));
        assertEquals(10, out.get("reviewRemaining"));
        assertEquals(22, out.get("todayRemaining"));
        List<Map<String, Object>> heatmap = (List<Map<String, Object>>) out.get("heatmap");
        assertEquals(84, heatmap.size());
    }
}

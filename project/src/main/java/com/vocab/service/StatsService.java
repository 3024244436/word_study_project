package com.vocab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vocab.entity.ReviewLog;
import com.vocab.mapper.ReviewLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/** Maintains per-day review_log rows to enforce daily new/review limits (US-10). */
@Service
public class StatsService {

    private final ReviewLogMapper logMapper;

    public StatsService(ReviewLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public ReviewLog todayLog(Long userId) {
        return logMapper.selectOne(new LambdaQueryWrapper<ReviewLog>()
                .eq(ReviewLog::getUserId, userId)
                .eq(ReviewLog::getLogDate, LocalDate.now())
                .last("LIMIT 1"));
    }

    public void record(Long userId, boolean wasNew, boolean correct) {
        ReviewLog log = todayLog(userId);
        if (log == null) {
            log = new ReviewLog();
            log.setUserId(userId);
            log.setLogDate(LocalDate.now());
            log.setReviewed(1);
            log.setCorrect(correct ? 1 : 0);
            log.setNewCount(wasNew ? 1 : 0);
            logMapper.insert(log);
        } else {
            log.setReviewed(log.getReviewed() + 1);
            log.setCorrect(log.getCorrect() + (correct ? 1 : 0));
            log.setNewCount(log.getNewCount() + (wasNew ? 1 : 0));
            logMapper.updateById(log);
        }
    }
}

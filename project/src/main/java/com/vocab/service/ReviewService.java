package com.vocab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vocab.dto.QuizQuestion;
import com.vocab.entity.ReviewLog;
import com.vocab.entity.User;
import com.vocab.entity.Word;
import com.vocab.mapper.UserMapper;
import com.vocab.mapper.WordMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

@Service
public class ReviewService {

    private static final int[] LADDER = {1, 2, 4, 7, 15, 30, 60, 120};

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
        LambdaQueryWrapper<Word> query = new LambdaQueryWrapper<Word>()
                .eq(Word::getUserId, userId)
                .eq(Word::getMastered, 0)
                .le(Word::getDueDate, LocalDate.now())
                .orderByAsc(Word::getDueDate)
                .orderByAsc(Word::getId);
        if (wordbookId != null) {
            query.eq(Word::getWordbookId, wordbookId);
        }
        if (limit != null && limit > 0) {
            query.last("LIMIT " + limit);
        }
        return wordMapper.selectList(query);
    }

    public List<QuizQuestion> quiz(Long userId, Long wordbookId, boolean wrongOnly, boolean extra, Integer limit) {
        int sessionCap = (limit == null || limit <= 0) ? 20 : Math.min(limit, 50);
        List<Word> targets;
        if (wrongOnly) {
            LambdaQueryWrapper<Word> query = baseQuery(userId, wordbookId)
                    .eq(Word::getWrong, 1)
                    .orderByAsc(Word::getDueDate)
                    .orderByAsc(Word::getId)
                    .last("LIMIT " + sessionCap);
            targets = wordMapper.selectList(query);
        } else {
            targets = fetchWithinDailyLimits(userId, wordbookId, sessionCap, extra);
        }
        if (targets.isEmpty()) {
            return Collections.emptyList();
        }

        List<Word> pool = wordMapper.selectList(new LambdaQueryWrapper<Word>()
                .eq(Word::getUserId, userId)
                .isNotNull(Word::getMeaning)
                .ne(Word::getMeaning, "")
                .last("LIMIT 800"));
        List<QuizQuestion> questions = new ArrayList<>();
        for (Word word : targets) {
            String correctMeaning = shortMeaning(word.getMeaning());
            List<String> meanings = new ArrayList<>(4);
            List<String> terms = new ArrayList<>(4);
            meanings.add(correctMeaning);
            terms.add(word.getTerm());
            List<Word> candidates = new ArrayList<>(pool);
            Collections.shuffle(candidates);
            for (Word candidate : candidates) {
                addDistractor(terms, meanings, candidate.getTerm(), shortMeaning(candidate.getMeaning()));
                if (terms.size() == 4) break;
            }
            if (terms.size() < 4) {
                List<String[]> reserve = new ArrayList<>(RESERVE);
                Collections.shuffle(reserve);
                for (String[] pair : reserve) {
                    addDistractor(terms, meanings, pair[0], pair[1]);
                    if (terms.size() == 4) break;
                }
            }
            Collections.shuffle(terms);
            Collections.shuffle(meanings);
            questions.add(new QuizQuestion(
                    word.getId(),
                    word.getTerm(),
                    word.getPhonetic(),
                    correctMeaning,
                    meanings,
                    terms,
                    word.getExample(),
                    word.getLastReviewedAt() == null));
        }
        return questions;
    }

    public Word review(Long id, String grade, Long userId) {
        Word word = wordService.requireOwned(id, userId);
        int quality = parseQuality(grade);
        boolean wasNew = word.getLastReviewedAt() == null;

        int reps = word.getReps() == null ? 0 : word.getReps();
        int intervalDays;
        if (quality < 3) {
            reps = 0;
            intervalDays = 0;
        } else {
            reps += (quality >= 5) ? 2 : 1;
            int idx = Math.min(reps - 1, LADDER.length - 1);
            intervalDays = LADDER[Math.max(0, idx)];
        }

        word.setReps(reps);
        word.setIntervalDays(intervalDays);
        word.setDueDate(LocalDate.now().plusDays(intervalDays));
        word.setLastReviewedAt(LocalDateTime.now());
        if (quality < 3) {
            word.setWrong(1);
            word.setWrongCount((word.getWrongCount() == null ? 0 : word.getWrongCount()) + 1);
        } else {
            word.setWrong(0);
        }
        if (quality >= 3 && reps >= LADDER.length) {
            word.setMastered(1);
        }

        wordMapper.updateById(word);
        try {
            statsService.record(userId, wasNew, quality >= 3);
        } catch (Exception ignored) {
            // Daily log write is best-effort and must not fail grading.
        }
        return word;
    }

    public Word setMastered(Long id, boolean mastered, Long userId) {
        Word word = wordService.requireOwned(id, userId);
        if (mastered) {
            word.setMastered(1);
            word.setWrong(0);
        } else {
            word.setMastered(0);
            word.setReps(0);
            word.setIntervalDays(0);
            word.setDueDate(LocalDate.now());
        }
        wordMapper.updateById(word);
        return word;
    }

    private LambdaQueryWrapper<Word> baseQuery(Long userId, Long wordbookId) {
        LambdaQueryWrapper<Word> query = new LambdaQueryWrapper<Word>()
                .eq(Word::getUserId, userId)
                .eq(Word::getMastered, 0)
                .isNotNull(Word::getMeaning)
                .ne(Word::getMeaning, "");
        if (wordbookId != null) {
            query.eq(Word::getWordbookId, wordbookId);
        }
        return query;
    }

    private List<Word> fetchWithinDailyLimits(Long userId, Long wordbookId, int sessionCap, boolean ignoreCaps) {
        User user = userMapper.selectById(userId);
        int newLimit = (user == null || user.getDailyNewLimit() == null) ? 20 : user.getDailyNewLimit();
        int reviewLimit = (user == null || user.getDailyReviewLimit() == null) ? 200 : user.getDailyReviewLimit();

        ReviewLog todayLog = statsService.todayLog(userId);
        int doneNew = todayLog == null || todayLog.getNewCount() == null ? 0 : todayLog.getNewCount();
        int doneReviewed = todayLog == null || todayLog.getReviewed() == null ? 0 : todayLog.getReviewed();
        int doneReviewOnly = Math.max(0, doneReviewed - doneNew);

        int allowNew = ignoreCaps ? sessionCap : Math.max(0, newLimit - doneNew);
        int allowReview = ignoreCaps ? sessionCap : Math.max(0, reviewLimit - doneReviewOnly);

        List<Word> targets = new ArrayList<>();
        LocalDate today = LocalDate.now();
        if (allowReview > 0) {
            targets.addAll(wordMapper.selectList(baseQuery(userId, wordbookId)
                    .isNotNull(Word::getLastReviewedAt)
                    .le(Word::getDueDate, today)
                    .orderByAsc(Word::getDueDate)
                    .orderByAsc(Word::getId)
                    .last("LIMIT " + Math.min(allowReview, sessionCap))));
        }
        if (allowNew > 0 && targets.size() < sessionCap) {
            targets.addAll(wordMapper.selectList(baseQuery(userId, wordbookId)
                    .isNull(Word::getLastReviewedAt)
                    .le(Word::getDueDate, today)
                    .orderByAsc(Word::getId)
                    .last("LIMIT " + Math.min(allowNew, sessionCap - targets.size()))));
        }
        return targets;
    }

    // Independent of ECDICT installation and other users' vocabulary.
    private static final List<String[]> RESERVE = Arrays.asList(
            new String[]{"lantern", "灯笼"}, new String[]{"island", "岛屿"},
            new String[]{"bridge", "桥梁"}, new String[]{"pencil", "铅笔"},
            new String[]{"forest", "森林"}, new String[]{"planet", "行星"},
            new String[]{"mirror", "镜子"}, new String[]{"ticket", "票"},
            new String[]{"pillow", "枕头"}, new String[]{"castle", "城堡"},
            new String[]{"river", "河流"}, new String[]{"window", "窗户"});

    // Keep both directions unambiguous even after shortening definitions.
    private void addDistractor(List<String> terms, List<String> meanings, String term, String meaning) {
        if (term == null || term.trim().isEmpty() || meaning.isEmpty()) return;
        for (int i = 0; i < terms.size(); i++) {
            if (term.trim().equalsIgnoreCase(terms.get(i).trim())
                    || meaning.equalsIgnoreCase(meanings.get(i))) return;
        }
        terms.add(term.trim());
        meanings.add(meaning);
    }

    private String shortMeaning(String raw) {
        if (raw == null) return "";
        String[] parts = raw.split("[\\n;；]");
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            if (count > 0) sb.append("；");
            sb.append(trimmed);
            if (++count >= 2) break;
        }
        return sb.length() == 0 ? raw.trim() : sb.toString();
    }

    private int parseQuality(String grade) {
        if (grade == null) {
            throw badGrade();
        }
        switch (grade.toLowerCase()) {
            case "again": return 2;
            case "hard": return 3;
            case "good": return 4;
            case "easy": return 5;
            default: throw badGrade();
        }
    }

    private ResponseStatusException badGrade() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "grade must be again|hard|good|easy");
    }
}

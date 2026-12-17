package com.vocab.service;

import com.vocab.dto.QuizQuestion;
import com.vocab.entity.ReviewLog;
import com.vocab.entity.User;
import com.vocab.entity.Word;
import com.vocab.mapper.UserMapper;
import com.vocab.mapper.WordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private WordMapper wordMapper;
    @Mock
    private WordService wordService;
    @Mock
    private UserMapper userMapper;
    @Mock
    private StatsService statsService;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(wordMapper, wordService, userMapper, statsService);
    }

    @Test
    void review_advancesLadderOnHardAndGood_andJumpsTwoStepsOnEasy() {
        Word w = new Word();
        w.setId(1L);
        w.setReps(0);
        w.setWrong(1);
        w.setWrongCount(2);
        w.setMastered(0);
        when(wordService.requireOwned(1L, 10L)).thenReturn(w);

        Word afterGood = reviewService.review(1L, "good", 10L);
        assertEquals(1, afterGood.getReps());
        assertEquals(1, afterGood.getIntervalDays());
        assertEquals(LocalDate.now().plusDays(1), afterGood.getDueDate());
        assertEquals(0, afterGood.getWrong());
        assertEquals(0, afterGood.getMastered());

        Word afterEasy = reviewService.review(1L, "easy", 10L);
        assertEquals(3, afterEasy.getReps());
        assertEquals(4, afterEasy.getIntervalDays());
        assertEquals(LocalDate.now().plusDays(4), afterEasy.getDueDate());
        verify(statsService, times(2)).record(eq(10L), anyBoolean(), eq(true));
    }

    @Test
    void review_resetsLadderAndMarksWrongOnAgain() {
        Word w = new Word();
        w.setId(2L);
        w.setReps(4);
        w.setIntervalDays(15);
        w.setWrong(0);
        w.setWrongCount(1);
        w.setMastered(0);
        w.setLastReviewedAt(LocalDateTime.now().minusDays(3));
        when(wordService.requireOwned(2L, 10L)).thenReturn(w);

        Word res = reviewService.review(2L, "again", 10L);

        assertEquals(0, res.getReps());
        assertEquals(0, res.getIntervalDays());
        assertEquals(LocalDate.now(), res.getDueDate());
        assertEquals(1, res.getWrong());
        assertEquals(2, res.getWrongCount());
        verify(statsService).record(10L, false, false);
    }

    @Test
    void review_graduatesWordAsMasteredAtTopOfLadder() {
        Word w = new Word();
        w.setId(3L);
        w.setReps(7);
        w.setWrong(0);
        w.setMastered(0);
        w.setLastReviewedAt(LocalDateTime.now().minusDays(60));
        when(wordService.requireOwned(3L, 10L)).thenReturn(w);

        Word res = reviewService.review(3L, "good", 10L);

        assertEquals(8, res.getReps());
        assertEquals(120, res.getIntervalDays());
        assertEquals(1, res.getMastered());
    }

    @Test
    void review_rejectsInvalidGradeWith400() {
        when(wordService.requireOwned(1L, 10L)).thenReturn(new Word());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reviewService.review(1L, "invalid", 10L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void setMastered_togglesMasteredAndResetsOnUnmaster() {
        Word w = new Word();
        w.setId(4L);
        w.setWrong(1);
        w.setReps(5);
        w.setIntervalDays(30);
        w.setMastered(0);
        when(wordService.requireOwned(4L, 10L)).thenReturn(w);

        Word mastered = reviewService.setMastered(4L, true, 10L);
        assertEquals(1, mastered.getMastered());
        assertEquals(0, mastered.getWrong());

        Word restored = reviewService.setMastered(4L, false, 10L);
        assertEquals(0, restored.getMastered());
        assertEquals(0, restored.getReps());
        assertEquals(0, restored.getIntervalDays());
        assertEquals(LocalDate.now(), restored.getDueDate());
    }

    @Test
    void quiz_buildsExactlyThreeDistractors_marksFresh_andRespectsDailyCaps() {
        User u = new User();
        u.setId(10L);
        u.setDailyNewLimit(1);
        u.setDailyReviewLimit(1);
        when(userMapper.selectById(10L)).thenReturn(u);

        ReviewLog log = new ReviewLog();
        log.setReviewed(0);
        log.setNewCount(0);
        when(statsService.todayLog(10L)).thenReturn(log);

        Word revWord = new Word();
        revWord.setId(100L);
        revWord.setTerm("inspect");
        revWord.setMeaning("检查；视察；审查");
        revWord.setLastReviewedAt(LocalDateTime.now().minusDays(1));

        Word newWord = new Word();
        newWord.setId(101L);
        newWord.setTerm("prospect");
        newWord.setMeaning("前景");
        newWord.setLastReviewedAt(null);

        Word d1 = new Word(); d1.setTerm("reject"); d1.setMeaning("拒绝");
        Word d2 = new Word(); d2.setTerm("export"); d2.setMeaning("出口");
        Word d3 = new Word(); d3.setTerm("predict"); d3.setMeaning("预言");

        when(wordMapper.selectList(any()))
                .thenReturn(Collections.singletonList(revWord))
                .thenReturn(Collections.singletonList(newWord))
                .thenReturn(Arrays.asList(revWord, newWord, d1, d2, d3));

        List<QuizQuestion> questions = reviewService.quiz(10L, null, false, false, 20);

        assertEquals(2, questions.size());
        assertFalse(questions.get(0).isFresh());
        assertTrue(questions.get(1).isFresh());
        assertEquals(4, questions.get(0).getOptions().size());
        assertTrue(questions.get(0).getOptions().contains("检查；视察"));
        assertTrue(questions.get(0).getTermOptions().contains("inspect"));
    }

    @Test
    void quiz_fillsMissingChoicesAndRejectsAmbiguousPairs() {
        Word target = new Word();
        target.setTerm("Lantern");
        target.setMeaning("灯笼；照明；其他");
        Word sameTerm = new Word();
        sameTerm.setTerm("lantern");
        sameTerm.setMeaning("提灯");
        Word sameLabel = new Word();
        sameLabel.setTerm("light");
        sameLabel.setMeaning("灯笼；照明；不同");
        Word other = new Word();
        other.setTerm("orbit");
        other.setMeaning("轨道");
        when(wordMapper.selectList(any())).thenReturn(Collections.singletonList(target))
                .thenReturn(Arrays.asList(target, sameTerm, sameLabel, other));
        QuizQuestion q = reviewService.quiz(10L, null, true, false, 20).get(0);
        assertEquals(4, q.getOptions().size());
        assertEquals(4, q.getTermOptions().size());
        assertEquals(4, q.getOptions().stream().distinct().count());
        assertEquals(4, q.getTermOptions().stream().distinct().count());
        assertTrue(q.getOptions().containsAll(Arrays.asList("灯笼；照明", "轨道")));
        assertTrue(q.getTermOptions().containsAll(Arrays.asList("Lantern", "orbit")));
        assertFalse(q.getOptions().contains("提灯"));
        assertFalse(q.getTermOptions().contains("light"));
    }

    @Test
    void quiz_wrongModeIgnoresDailyCaps() {
        Word wrongWord = new Word();
        wrongWord.setId(200L);
        wrongWord.setTerm("contradict");
        wrongWord.setMeaning("反驳");
        wrongWord.setWrong(1);

        when(wordMapper.selectList(any()))
                .thenReturn(Collections.singletonList(wrongWord))
                .thenReturn(Collections.singletonList(wrongWord));

        List<QuizQuestion> questions = reviewService.quiz(10L, null, true, false, 20);

        assertEquals(1, questions.size());
        verifyNoInteractions(userMapper);
        verifyNoInteractions(statsService);
    }
}

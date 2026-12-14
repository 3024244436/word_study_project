package com.vocab.service;

import com.vocab.entity.Word;
import com.vocab.entity.Wordbook;
import com.vocab.mapper.WordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WordServiceTest {

    @Mock
    private WordMapper wordMapper;
    @Mock
    private WordbookService wordbookService;
    @Mock
    private DictService dictService;

    private WordService wordService;

    @BeforeEach
    void setUp() {
        wordService = new WordService(wordMapper, wordbookService, dictService);
    }

    @Test
    void create_initializesFreshSrsState_andRejectsEmptyTerm() {
        Word invalid = new Word();
        invalid.setWordbookId(1L);
        invalid.setTerm("  ");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> wordService.create(invalid, 1L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());

        when(wordbookService.requireOwned(1L, 1L)).thenReturn(new Wordbook());
        Word input = new Word();
        input.setWordbookId(1L);
        input.setTerm(" inspect ");
        input.setMeaning("检查");

        Word created = wordService.create(input, 1L);
        assertEquals("inspect", created.getTerm());
        assertEquals(0, created.getReps());
        assertEquals(0, created.getIntervalDays());
        assertEquals(2.5, created.getEase());
        assertEquals(0, created.getWrong());
        assertEquals(0, created.getWrongCount());
        assertEquals(0, created.getMastered());
        assertEquals(LocalDate.now(), created.getDueDate());
        verify(wordMapper).insert(any(Word.class));
    }

    @Test
    void createBatch_skipsBlankTerms_andReturnsInsertedCount() {
        when(wordbookService.requireOwned(2L, 1L)).thenReturn(new Wordbook());
        Word valid = new Word();
        valid.setTerm("prospect");
        Word blank = new Word();
        blank.setTerm("   ");

        int added = wordService.createBatch(2L, Arrays.asList(valid, blank), 1L);

        assertEquals(1, added);
        verify(wordMapper, times(1)).insert(any(Word.class));
    }

    @Test
    void backfillExamples_respectsCursorAndCap() {
        when(wordbookService.requireOwned(1L, 1L)).thenReturn(new Wordbook());
        Word w = new Word();
        w.setId(10L);
        w.setTerm("inspect");
        when(wordMapper.selectList(any())).thenReturn(Collections.singletonList(w));
        when(dictService.fetchExample("inspect")).thenReturn("Inspect the room.\n检查房间。");

        Map<String, Object> result = wordService.backfillExamples(1L, 0L, 15, 1L);

        assertEquals(1, result.get("filled"));
        assertEquals(1, result.get("scanned"));
        assertEquals(10L, result.get("lastId"));
        assertEquals(true, result.get("done"));
        verify(wordMapper).updateById(w);
    }
}

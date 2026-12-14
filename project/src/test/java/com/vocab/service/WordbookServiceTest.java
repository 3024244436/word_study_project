package com.vocab.service;

import com.vocab.dto.WordbookDto;
import com.vocab.entity.DictEntry;
import com.vocab.entity.Wordbook;
import com.vocab.mapper.WordMapper;
import com.vocab.mapper.WordbookMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WordbookServiceTest {

    @Mock
    private WordbookMapper wordbookMapper;
    @Mock
    private WordMapper wordMapper;
    @Mock
    private DictService dictService;

    private WordbookService wordbookService;

    @BeforeEach
    void setUp() {
        wordbookService = new WordbookService(wordbookMapper, wordMapper, dictService);
    }

    @Test
    void create_rejectsBlankName_appliesDefaultColor_andClampsDailyTarget() {
        Wordbook invalid = new Wordbook();
        invalid.setName("   ");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> wordbookService.create(invalid, 1L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());

        Wordbook input = new Wordbook();
        input.setName("CET-4");
        input.setDailyTarget(800);
        WordbookDto dto = wordbookService.create(input, 1L);

        assertEquals("CET-4", dto.getName());
        assertEquals("#6d86ff", dto.getColor());
        assertEquals(500, dto.getDailyTarget());
        verify(wordbookMapper).insert(any(Wordbook.class));
    }

    @Test
    void createPreset_importsFromDict_andRejectsEmptyTag() {
        when(dictService.byTag("cet4", 10)).thenReturn(Collections.emptyList());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> wordbookService.createPreset("cet4", "CET4", 10, null, 20, 1L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());

        DictEntry entry = new DictEntry();
        entry.setWord("abandon");
        entry.setPhonetic("ə'bændən");
        entry.setTranslation("v. 放弃");
        when(dictService.byTag("cet4", 10)).thenReturn(Collections.singletonList(entry));

        WordbookDto dto = wordbookService.createPreset("cet4", null, 10, "#112233", 25, 1L);
        assertEquals("CET4", dto.getName());
        assertEquals(1L, dto.getTotal());
        assertEquals(1L, dto.getDue());
        verify(wordMapper, times(1)).insert(any());
    }

    @Test
    void requireOwned_throws404WhenNotOwned() {
        Wordbook otherBook = new Wordbook();
        otherBook.setId(9L);
        otherBook.setUserId(2L);
        when(wordbookMapper.selectById(9L)).thenReturn(otherBook);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> wordbookService.requireOwned(9L, 1L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void delete_removesWordsBeforeBook() {
        Wordbook owned = new Wordbook();
        owned.setId(5L);
        owned.setUserId(1L);
        when(wordbookMapper.selectById(5L)).thenReturn(owned);

        wordbookService.delete(5L, 1L);

        verify(wordMapper).delete(any());
        verify(wordbookMapper).deleteById(5L);
    }
}

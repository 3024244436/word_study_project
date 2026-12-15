package com.vocab.service;

import com.vocab.dto.WordbookDto;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WordbookServiceTest {

    @Mock
    private WordbookMapper wordbookMapper;
    @Mock
    private WordMapper wordMapper;

    private WordbookService wordbookService;

    @BeforeEach
    void setUp() {
        wordbookService = new WordbookService(wordbookMapper, wordMapper);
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
    void findAll_aggregatesCountsForOwnedBooks() {
        Wordbook book = new Wordbook();
        book.setId(3L);
        book.setUserId(1L);
        book.setName("Core");
        when(wordbookMapper.selectList(any())).thenReturn(Collections.singletonList(book));
        when(wordMapper.selectCount(any())).thenReturn(10L, 4L, 6L, 2L);

        List<WordbookDto> books = wordbookService.findAll(1L);

        assertEquals(1, books.size());
        assertEquals(10L, books.get(0).getTotal());
        assertEquals(4L, books.get(0).getDue());
        assertEquals(6L, books.get(0).getLearned());
        assertEquals(2L, books.get(0).getMastered());
    }

    @Test
    void update_modifiesFieldsAndReturnsUpdatedCounts() {
        Wordbook existing = new Wordbook();
        existing.setId(5L);
        existing.setUserId(1L);
        existing.setName("Old");
        existing.setColor("#111111");
        existing.setDailyTarget(10);
        when(wordbookMapper.selectById(5L)).thenReturn(existing);
        when(wordMapper.selectCount(any())).thenReturn(5L, 2L, 3L, 1L);

        Wordbook patch = new Wordbook();
        patch.setName("New Name");
        patch.setDailyTarget(30);
        WordbookDto updated = wordbookService.update(5L, patch, 1L);

        assertEquals("New Name", updated.getName());
        assertEquals(30, updated.getDailyTarget());
        assertEquals(5L, updated.getTotal());
        verify(wordbookMapper).updateById(existing);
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

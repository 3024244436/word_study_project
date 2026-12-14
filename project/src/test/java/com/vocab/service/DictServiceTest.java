package com.vocab.service;

import com.vocab.entity.DictEntry;
import com.vocab.mapper.DictMapper;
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
class DictServiceTest {

    @Mock
    private DictMapper dictMapper;

    private DictService dictService;

    @BeforeEach
    void setUp() {
        dictService = new DictService(dictMapper);
    }

    @Test
    void lookup_returnsNullForBlank_andQueriesTrimmedWord() {
        assertNull(dictService.lookup("   "));
        verifyNoInteractions(dictMapper);

        DictEntry entry = new DictEntry();
        entry.setWord("inspect");
        when(dictMapper.selectOne(any())).thenReturn(entry);

        DictEntry found = dictService.lookup(" inspect ");
        assertNotNull(found);
        assertEquals("inspect", found.getWord());
    }

    @Test
    void byTag_rejectsUnknownTag_andReturnsEntriesForValidTag() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> dictService.byTag("unknown", 20));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());

        when(dictMapper.selectList(any())).thenReturn(Collections.singletonList(new DictEntry()));
        assertEquals(1, dictService.byTag("CET4", 10).size());
    }
}

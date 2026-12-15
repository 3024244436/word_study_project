package com.vocab.service;

import com.vocab.entity.DictEntry;
import com.vocab.mapper.DictMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void fetchExample_returnsNullForBlankInput() {
        assertNull(dictService.fetchExample("   "));
        assertNull(dictService.fetchExample(null));
    }
}

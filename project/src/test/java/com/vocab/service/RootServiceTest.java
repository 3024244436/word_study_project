package com.vocab.service;

import com.vocab.dto.RootDetailDto;
import com.vocab.dto.RootDto;
import com.vocab.entity.Root;
import com.vocab.entity.RootWord;
import com.vocab.mapper.AffixMapper;
import com.vocab.mapper.RootMapper;
import com.vocab.mapper.RootWordMapper;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RootServiceTest {

    @Mock
    private RootMapper rootMapper;
    @Mock
    private RootWordMapper rootWordMapper;
    @Mock
    private AffixMapper affixMapper;

    private RootService rootService;

    @BeforeEach
    void setUp() {
        rootService = new RootService(rootMapper, rootWordMapper, affixMapper);
    }

    @Test
    void findAll_returnsWordCountPerRoot() {
        Root r = new Root();
        r.setId(1L);
        r.setCode("spec·spect");
        r.setMeaning("看");
        when(rootMapper.selectList(any())).thenReturn(Collections.singletonList(r));
        when(rootWordMapper.selectCount(any())).thenReturn(6L);

        List<RootDto> roots = rootService.findAll();

        assertEquals(1, roots.size());
        assertEquals(6L, roots.get(0).getWordCount());
    }

    @Test
    void findOne_andFindAffix_throw404WhenMissing() {
        when(rootMapper.selectById(99L)).thenReturn(null);
        ResponseStatusException rootEx = assertThrows(ResponseStatusException.class,
                () -> rootService.findOne(99L));
        assertEquals(HttpStatus.NOT_FOUND, rootEx.getStatus());

        when(affixMapper.selectById(99L)).thenReturn(null);
        ResponseStatusException affixEx = assertThrows(ResponseStatusException.class,
                () -> rootService.findAffix(99L));
        assertEquals(HttpStatus.NOT_FOUND, affixEx.getStatus());

        Root r = new Root();
        r.setId(1L);
        r.setCode("port");
        r.setOrigin("拉丁 portare");
        RootWord rw = new RootWord();
        rw.setTerm("import");
        when(rootMapper.selectById(1L)).thenReturn(r);
        when(rootWordMapper.selectList(any())).thenReturn(Collections.singletonList(rw));

        RootDetailDto detail = rootService.findOne(1L);
        assertEquals("port", detail.getCode());
        assertEquals(1, detail.getWords().size());
    }
}

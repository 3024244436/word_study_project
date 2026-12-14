package com.vocab.service;

import com.vocab.entity.DictEntry;
import com.vocab.mapper.DictMapper;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class DictService {

    public static final List<String> TAGS = Arrays.asList("zk", "gk", "cet4", "cet6", "ky", "toefl", "ielts", "gre");

    private final DictMapper dictMapper;

    public DictService(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    public String fetchExample(String term) {
        throw new UnsupportedOperationException("TDD Red: DictService.fetchExample not implemented");
    }

    public DictEntry lookup(String term) {
        throw new UnsupportedOperationException("TDD Red: DictService.lookup not implemented");
    }

    public List<DictEntry> byTag(String tag, int limit) {
        throw new UnsupportedOperationException("TDD Red: DictService.byTag not implemented");
    }
}

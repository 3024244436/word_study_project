package com.vocab.service;

import com.vocab.dto.WordbookDto;
import com.vocab.entity.Wordbook;
import com.vocab.mapper.WordMapper;
import com.vocab.mapper.WordbookMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WordbookService {

    private final WordbookMapper wordbookMapper;
    private final WordMapper wordMapper;
    private final DictService dictService;

    public WordbookService(WordbookMapper wordbookMapper, WordMapper wordMapper, DictService dictService) {
        this.wordbookMapper = wordbookMapper;
        this.wordMapper = wordMapper;
        this.dictService = dictService;
    }

    public List<WordbookDto> findAll(Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.findAll not implemented");
    }

    public WordbookDto create(Wordbook input, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.create not implemented");
    }

    public WordbookDto update(Long id, Wordbook input, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.update not implemented");
    }

    public WordbookDto createPreset(String tag, String name, int limit, String color, Integer dailyTarget, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.createPreset not implemented");
    }

    public void delete(Long id, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.delete not implemented");
    }

    public Wordbook requireOwned(Long id, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordbookService.requireOwned not implemented");
    }
}

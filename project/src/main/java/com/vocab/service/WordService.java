package com.vocab.service;

import com.vocab.entity.Word;
import com.vocab.mapper.WordMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WordService {

    public static final double DEFAULT_EASE = 2.5;

    private final WordMapper wordMapper;
    private final WordbookService wordbookService;
    private final DictService dictService;

    public WordService(WordMapper wordMapper, WordbookService wordbookService, DictService dictService) {
        this.wordMapper = wordMapper;
        this.wordbookService = wordbookService;
        this.dictService = dictService;
    }

    public Map<String, Object> backfillExamples(Long wordbookId, Long afterId, int limit, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.backfillExamples not implemented");
    }

    public List<Word> findByWordbook(Long wordbookId, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.findByWordbook not implemented");
    }

    public Word create(Word input, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.create not implemented");
    }

    public int createBatch(Long wordbookId, List<Word> items, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.createBatch not implemented");
    }

    public Word update(Long id, Word input, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.update not implemented");
    }

    public void delete(Long id, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.delete not implemented");
    }

    public Word requireOwned(Long id, Long userId) {
        throw new UnsupportedOperationException("TDD Red: WordService.requireOwned not implemented");
    }
}

package com.vocab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vocab.dto.WordbookDto;
import com.vocab.entity.Word;
import com.vocab.entity.Wordbook;
import com.vocab.mapper.WordMapper;
import com.vocab.mapper.WordbookMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WordbookService {

    private static final String DEFAULT_COLOR = "#6d86ff";

    private final WordbookMapper wordbookMapper;
    private final WordMapper wordMapper;

    public WordbookService(WordbookMapper wordbookMapper, WordMapper wordMapper) {
        this.wordbookMapper = wordbookMapper;
        this.wordMapper = wordMapper;
    }

    public List<WordbookDto> findAll(Long userId) {
        List<Wordbook> books = wordbookMapper.selectList(new LambdaQueryWrapper<Wordbook>()
                .eq(Wordbook::getUserId, userId)
                .orderByAsc(Wordbook::getId));
        List<WordbookDto> result = new ArrayList<>();
        for (Wordbook book : books) {
            result.add(toDtoWithCounts(book));
        }
        return result;
    }

    public WordbookDto create(Wordbook input, Long userId) {
        String name = input.getName() == null ? "" : input.getName().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wordbook name is required");
        }
        Wordbook book = new Wordbook();
        book.setUserId(userId);
        book.setName(name);
        book.setColor(input.getColor() == null || input.getColor().trim().isEmpty()
                ? DEFAULT_COLOR : input.getColor().trim());
        book.setDailyTarget(clampDailyTarget(input.getDailyTarget()));
        book.setCreatedAt(LocalDateTime.now());
        wordbookMapper.insert(book);
        return new WordbookDto(book, 0, 0, 0, 0);
    }

    public WordbookDto update(Long id, Wordbook input, Long userId) {
        Wordbook existing = requireOwned(id, userId);
        if (input.getName() != null && !input.getName().trim().isEmpty()) {
            existing.setName(input.getName().trim());
        }
        if (input.getColor() != null && !input.getColor().trim().isEmpty()) {
            existing.setColor(input.getColor().trim());
        }
        if (input.getDailyTarget() != null) {
            existing.setDailyTarget(clampDailyTarget(input.getDailyTarget()));
        }
        wordbookMapper.updateById(existing);
        return toDtoWithCounts(existing);
    }

    public void delete(Long id, Long userId) {
        requireOwned(id, userId);
        wordMapper.delete(new LambdaQueryWrapper<Word>().eq(Word::getWordbookId, id));
        wordbookMapper.deleteById(id);
    }

    public Wordbook requireOwned(Long id, Long userId) {
        Wordbook book = wordbookMapper.selectById(id);
        if (book == null || book.getUserId() == null || !book.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wordbook not found: " + id);
        }
        return book;
    }

    private int clampDailyTarget(Integer target) {
        return target == null ? 0 : Math.max(0, Math.min(target, 500));
    }

    private WordbookDto toDtoWithCounts(Wordbook book) {
        Long bookId = book.getId();
        LocalDate today = LocalDate.now();
        long total = wordMapper.selectCount(new LambdaQueryWrapper<Word>().eq(Word::getWordbookId, bookId));
        long due = wordMapper.selectCount(new LambdaQueryWrapper<Word>()
                .eq(Word::getWordbookId, bookId)
                .eq(Word::getMastered, 0)
                .le(Word::getDueDate, today));
        long learned = wordMapper.selectCount(new LambdaQueryWrapper<Word>()
                .eq(Word::getWordbookId, bookId)
                .isNotNull(Word::getLastReviewedAt));
        long mastered = wordMapper.selectCount(new LambdaQueryWrapper<Word>()
                .eq(Word::getWordbookId, bookId)
                .eq(Word::getMastered, 1));
        return new WordbookDto(book, total, due, learned, mastered);
    }
}

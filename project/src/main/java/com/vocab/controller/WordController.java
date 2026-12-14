package com.vocab.controller;

import com.vocab.dto.BatchWordsRequest;
import com.vocab.entity.Word;
import com.vocab.security.SecurityUtil;
import com.vocab.service.WordService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/words")
public class WordController {

    private final WordService service;

    public WordController(WordService service) {
        this.service = service;
    }

    @GetMapping
    public List<Word> list(@RequestParam Long wordbookId) {
        return service.findByWordbook(wordbookId, SecurityUtil.currentUserId());
    }

    @GetMapping("/{id}")
    public Word get(@PathVariable Long id) {
        return service.requireOwned(id, SecurityUtil.currentUserId());
    }

    @PostMapping
    public Word create(@RequestBody Word body) {
        return service.create(body, SecurityUtil.currentUserId());
    }

    @PostMapping("/batch")
    public Map<String, Integer> batch(@RequestBody BatchWordsRequest req) {
        int added = service.createBatch(req.getWordbookId(), req.getWords(), SecurityUtil.currentUserId());
        return Collections.singletonMap("added", added);
    }

    @PostMapping("/backfill-examples")
    public Map<String, Object> backfillExamples(@RequestParam Long wordbookId,
                                                @RequestParam(required = false) Long afterId,
                                                @RequestParam(required = false, defaultValue = "15") int limit) {
        return service.backfillExamples(wordbookId, afterId, limit, SecurityUtil.currentUserId());
    }

    @PutMapping("/{id}")
    public Word update(@PathVariable Long id, @RequestBody Word body) {
        return service.update(id, body, SecurityUtil.currentUserId());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id, SecurityUtil.currentUserId());
    }
}

package com.vocab.controller;

import com.vocab.dto.WordbookDto;
import com.vocab.entity.Wordbook;
import com.vocab.security.SecurityUtil;
import com.vocab.service.WordbookService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wordbooks")
public class WordbookController {

    private final WordbookService service;

    public WordbookController(WordbookService service) {
        this.service = service;
    }

    @GetMapping
    public List<WordbookDto> list() {
        return service.findAll(SecurityUtil.currentUserId());
    }

    @PostMapping
    public WordbookDto create(@RequestBody Wordbook body) {
        return service.create(body, SecurityUtil.currentUserId());
    }

    @PutMapping("/{id}")
    public WordbookDto update(@PathVariable Long id, @RequestBody Wordbook body) {
        return service.update(id, body, SecurityUtil.currentUserId());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id, SecurityUtil.currentUserId());
    }
}

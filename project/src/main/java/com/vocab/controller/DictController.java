package com.vocab.controller;

import com.vocab.entity.DictEntry;
import com.vocab.service.DictService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/dict")
public class DictController {

    private final DictService service;

    public DictController(DictService service) {
        this.service = service;
    }

    @GetMapping("/lookup")
    public DictEntry lookup(@RequestParam String term) {
        return service.lookup(term);
    }

    @GetMapping("/example")
    public Map<String, String> example(@RequestParam String term) {
        return Collections.singletonMap("example", service.fetchExample(term));
    }
}

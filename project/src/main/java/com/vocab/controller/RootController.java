package com.vocab.controller;

import com.vocab.dto.RootDetailDto;
import com.vocab.dto.RootDto;
import com.vocab.entity.Affix;
import com.vocab.service.RootService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roots")
public class RootController {

    private final RootService service;

    public RootController(RootService service) {
        this.service = service;
    }

    @GetMapping
    public List<RootDto> list() {
        return service.findAll();
    }

    @GetMapping("/affixes")
    public List<Affix> affixes() {
        return service.findAffixes();
    }

    @GetMapping("/affix/{id}")
    public Affix affix(@PathVariable Long id) {
        return service.findAffix(id);
    }

    @GetMapping("/{id}")
    public RootDetailDto get(@PathVariable Long id) {
        return service.findOne(id);
    }
}

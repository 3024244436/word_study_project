package com.vocab.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class QuizQuestion {
    private Long id;
    private String term;
    private String phonetic;
    private String meaning;
    private List<String> options;
    private List<String> termOptions;
    private String example;
    private boolean fresh;
}

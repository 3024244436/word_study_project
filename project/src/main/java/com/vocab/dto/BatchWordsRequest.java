package com.vocab.dto;

import com.vocab.entity.Word;
import lombok.Data;

import java.util.List;

@Data
public class BatchWordsRequest {
    private Long wordbookId;
    private List<Word> words;
}

package com.vocab.dto;

import com.vocab.entity.Root;
import com.vocab.entity.RootWord;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RootDetailDto {
    private Long id;
    private String code;
    private String meaning;
    private String origin;
    private List<RootWord> words;

    public RootDetailDto(Root r, List<RootWord> words) {
        this.id = r.getId();
        this.code = r.getCode();
        this.meaning = r.getMeaning();
        this.origin = r.getOrigin();
        this.words = words;
    }
}

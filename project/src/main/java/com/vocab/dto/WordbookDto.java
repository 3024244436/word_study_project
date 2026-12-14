package com.vocab.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vocab.entity.Wordbook;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class WordbookDto {

    private Long id;
    private Long userId;
    private String name;
    private String color;
    private Integer dailyTarget;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private long total;
    private long due;
    private long learned;
    private long mastered;

    public WordbookDto(Wordbook w, long total, long due, long learned, long mastered) {
        this.id = w.getId();
        this.userId = w.getUserId();
        this.name = w.getName();
        this.color = w.getColor();
        this.dailyTarget = w.getDailyTarget();
        this.createdAt = w.getCreatedAt();
        this.total = total;
        this.due = due;
        this.learned = learned;
        this.mastered = mastered;
    }
}

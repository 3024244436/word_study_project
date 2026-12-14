package com.vocab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("word")
public class Word {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long wordbookId;

    private String term;

    private String phonetic;

    private String meaning;

    private String example;

    private String tags;

    private Integer reps;

    @TableField("interval_days")
    private Integer intervalDays;

    private Double ease;

    private Integer wrong;

    @TableField("wrong_count")
    private Integer wrongCount;

    private Integer mastered;

    @TableField("due_date")
    private LocalDate dueDate;

    @TableField("last_reviewed_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastReviewedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

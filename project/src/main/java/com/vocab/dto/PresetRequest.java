package com.vocab.dto;

import lombok.Data;

@Data
public class PresetRequest {
    private String tag;
    private String name;
    private Integer limit;
    private String color;
    private Integer dailyTarget;
}

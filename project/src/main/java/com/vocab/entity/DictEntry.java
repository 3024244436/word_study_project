package com.vocab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dict")
public class DictEntry {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String word;

    private String phonetic;

    private String definition;

    private String translation;

    private String pos;

    private String tag;

    private Integer frq;

    private String exchange;
}

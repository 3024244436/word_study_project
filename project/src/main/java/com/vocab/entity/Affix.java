package com.vocab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("affix")
public class Affix {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String kind;

    private String meaning;

    private String examples;
}

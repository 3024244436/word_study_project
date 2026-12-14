package com.vocab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("root_word")
public class RootWord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("root_id")
    private Long rootId;

    private String term;

    private String phonetic;

    private String breakdown;

    private String meaning;
}

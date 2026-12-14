package com.vocab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("root")
public class Root {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String meaning;

    private String origin;
}

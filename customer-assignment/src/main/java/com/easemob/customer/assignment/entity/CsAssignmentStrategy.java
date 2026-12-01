package com.easemob.customer.assignment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_assignment_strategy")
public class CsAssignmentStrategy {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String scope;
    private Long groupId;
    private String configJson;
    private String updateBy;
    private LocalDateTime updateTime;
}

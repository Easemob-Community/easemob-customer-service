package com.easemob.customer.conversation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_session_member")
public class CsSessionMember {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private String agentId;
    private String role;
    private String invitedBy;
    private LocalDateTime createTime;
}

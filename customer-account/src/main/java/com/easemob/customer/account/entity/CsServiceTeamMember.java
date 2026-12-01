package com.easemob.customer.account.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_service_team_member")
public class CsServiceTeamMember {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long teamId;
    private String agentId;
    private String role;
    private LocalDateTime createTime;
}

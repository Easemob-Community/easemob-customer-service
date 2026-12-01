package com.easemob.customer.account.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_vip_customer")
public class CsVipCustomer {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long teamId;
    private String groupId;
    private Integer status;
    private LocalDateTime createTime;
}

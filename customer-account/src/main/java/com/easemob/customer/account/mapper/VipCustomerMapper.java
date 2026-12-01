package com.easemob.customer.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easemob.customer.account.entity.CsVipCustomer;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface VipCustomerMapper extends BaseMapper<CsVipCustomer> {

    @Select("SELECT * FROM cs_vip_customer WHERE user_id = #{userId} AND status = 1 LIMIT 1")
    CsVipCustomer selectByUserId(@Param("userId") String userId);
}

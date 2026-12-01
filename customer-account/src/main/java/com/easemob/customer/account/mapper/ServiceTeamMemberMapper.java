package com.easemob.customer.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easemob.customer.account.entity.CsServiceTeamMember;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ServiceTeamMemberMapper extends BaseMapper<CsServiceTeamMember> {

    @Select("SELECT * FROM cs_service_team_member WHERE team_id = #{teamId}")
    List<CsServiceTeamMember> selectByTeamId(@Param("teamId") Long teamId);
}

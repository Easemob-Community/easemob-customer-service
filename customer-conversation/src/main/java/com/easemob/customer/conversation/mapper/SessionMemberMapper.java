package com.easemob.customer.conversation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easemob.customer.conversation.entity.CsSessionMember;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SessionMemberMapper extends BaseMapper<CsSessionMember> {

    @Select("SELECT * FROM cs_session_member WHERE session_id = #{sessionId}")
    List<CsSessionMember> selectBySessionId(@Param("sessionId") Long sessionId);
}

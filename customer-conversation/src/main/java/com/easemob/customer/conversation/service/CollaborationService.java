package com.easemob.customer.conversation.service;

import com.easemob.customer.account.entity.CsAccount;
import com.easemob.customer.account.service.AccountService;
import com.easemob.customer.common.enums.AgentRole;
import com.easemob.customer.common.enums.SceneType;
import com.easemob.customer.common.exception.BizException;
import com.easemob.customer.conversation.entity.CsSession;
import com.easemob.customer.conversation.entity.CsSessionMember;
import com.easemob.customer.conversation.mapper.SessionMapper;
import com.easemob.customer.conversation.mapper.SessionMemberMapper;
import com.easemob.customer.easemob.client.EasemobGroupClient;
import com.easemob.customer.easemob.client.EasemobMessageClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 多人协同客服：坐席邀请技术/售后等角色加入同一服务群，上下文共享。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollaborationService {

    private final SessionMapper sessionMapper;
    private final SessionMemberMapper sessionMemberMapper;
    private final AccountService accountService;
    private final EasemobGroupClient groupClient;
    private final EasemobMessageClient messageClient;

    @Transactional
    public void invite(Long sessionId, String inviterAgentId, String inviteeAgentId) {
        CsSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BizException(4003, "会话不存在");
        }
        if (!isParticipant(session, inviterAgentId)) {
            throw new BizException(4003, "非当前会话成员");
        }
        if (session.getAgentAccountId() != null && session.getAgentAccountId().equals(inviteeAgentId)) {
            throw new BizException(4003, "该坐席已在会话中");
        }
        List<CsSessionMember> members = sessionMemberMapper.selectBySessionId(sessionId);
        boolean alreadyJoined = members.stream().anyMatch(m -> m.getAgentId().equals(inviteeAgentId));
        if (alreadyJoined) {
            throw new BizException(4003, "该坐席已在会话中");
        }

        CsAccount invitee = accountService.findAgent(inviteeAgentId)
                .orElseThrow(() -> new BizException(4004, "受邀坐席账号不存在"));
        CsAccount inviter = accountService.findAgent(inviterAgentId).orElse(null);
        String role = invitee.getRole() != null ? invitee.getRole() : AgentRole.SUPPORT.name();

        groupClient.addMember(session.getGroupId(), inviteeAgentId);

        CsSessionMember member = new CsSessionMember();
        member.setSessionId(sessionId);
        member.setAgentId(inviteeAgentId);
        member.setRole(role);
        member.setInvitedBy(inviterAgentId);
        member.setCreateTime(LocalDateTime.now());
        sessionMemberMapper.insert(member);

        session.setScene(SceneType.COLLABORATIVE.name());
        sessionMapper.updateById(session);

        String from = session.getAiAccountId() != null ? session.getAiAccountId() : inviterAgentId;
        String roleLabel = roleLabel(role);
        String inviterName = inviter != null ? inviter.getNickname() : "客服";
        Map<String, Object> ext = Map.of(
                "bizType", "INVITED",
                "agent", Map.of("id", inviteeAgentId, "nickname", invitee.getNickname(), "role", role)
        );
        messageClient.sendGroupText(from, session.getGroupId(),
                inviterName + " 邀请" + roleLabel + " " + invitee.getNickname() + " 加入协作", ext);
        log.info("邀请成员加入协作, sessionId={}, inviter={}, invitee={}, role={}",
                sessionId, inviterAgentId, inviteeAgentId, role);
    }

    public List<CsSessionMember> listMembers(Long sessionId) {
        return sessionMemberMapper.selectBySessionId(sessionId);
    }

    private boolean isParticipant(CsSession session, String agentId) {
        if (agentId.equals(session.getAgentAccountId())) {
            return true;
        }
        return sessionMemberMapper.selectBySessionId(session.getId()).stream()
                .anyMatch(m -> m.getAgentId().equals(agentId));
    }

    private String roleLabel(String role) {
        try {
            return AgentRole.valueOf(role).getLabel();
        } catch (Exception e) {
            return role;
        }
    }
}

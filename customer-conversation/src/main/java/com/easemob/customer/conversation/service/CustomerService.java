package com.easemob.customer.conversation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easemob.customer.account.entity.CsAccount;
import com.easemob.customer.account.entity.CsServiceTeam;
import com.easemob.customer.account.entity.CsServiceTeamMember;
import com.easemob.customer.account.entity.CsVipCustomer;
import com.easemob.customer.account.mapper.AccountMapper;
import com.easemob.customer.account.mapper.ServiceTeamMapper;
import com.easemob.customer.account.mapper.ServiceTeamMemberMapper;
import com.easemob.customer.account.mapper.VipCustomerMapper;
import com.easemob.customer.common.exception.BizException;
import com.easemob.customer.common.util.IdUtil;
import com.easemob.customer.easemob.client.EasemobGroupClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 专属客户服务：固定服务团队管理 + VIP 客户绑定（长期客户关系）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final VipCustomerMapper vipCustomerMapper;
    private final ServiceTeamMapper teamMapper;
    private final ServiceTeamMemberMapper teamMemberMapper;
    private final AccountMapper accountMapper;
    private final EasemobGroupClient groupClient;

    // ===================== 团队管理 =====================

    public List<CsServiceTeam> listTeams() {
        return teamMapper.selectList(new QueryWrapper<CsServiceTeam>()
                .orderByDesc("create_time"));
    }

    public CsServiceTeam createTeam(String name) {
        if (name == null || name.isBlank()) {
            throw new BizException("团队名称不能为空");
        }
        CsServiceTeam team = new CsServiceTeam();
        team.setName(name.trim());
        team.setStatus(1);
        team.setCreateTime(LocalDateTime.now());
        teamMapper.insert(team);
        return team;
    }

    public void updateTeam(Long id, String name, Integer status) {
        CsServiceTeam team = teamMapper.selectById(id);
        if (team == null) {
            throw new BizException("团队不存在");
        }
        if (name != null && !name.isBlank()) {
            team.setName(name.trim());
        }
        if (status != null) {
            team.setStatus(status);
        }
        teamMapper.updateById(team);
    }

    public void deleteTeam(Long id) {
        Long vipCount = vipCustomerMapper.selectCount(
                new QueryWrapper<CsVipCustomer>().eq("team_id", id).eq("status", 1));
        if (vipCount != null && vipCount > 0) {
            throw new BizException("团队下存在专属客户，无法删除");
        }
        teamMemberMapper.delete(new QueryWrapper<CsServiceTeamMember>().eq("team_id", id));
        teamMapper.deleteById(id);
    }

    public Map<String, Object> teamDetail(Long teamId) {
        CsServiceTeam team = teamMapper.selectById(teamId);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("teamId", teamId);
        map.put("teamName", team != null ? team.getName() : "");
        map.put("members", listTeamMembers(teamId));
        return map;
    }

    public List<Map<String, Object>> listTeamMembers(Long teamId) {
        List<CsServiceTeamMember> members = teamMemberMapper.selectByTeamId(teamId);
        return members.stream().map(m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("agentId", m.getAgentId());
            map.put("role", m.getRole());
            CsAccount account = accountMapper.selectByEasemobId(m.getAgentId());
            map.put("nickname", account != null ? account.getNickname() : m.getAgentId());
            return map;
        }).toList();
    }

    public void addTeamMember(Long teamId, String agentId, String role) {
        if (teamMapper.selectById(teamId) == null) {
            throw new BizException("团队不存在");
        }
        if (accountMapper.selectByEasemobId(agentId) == null) {
            throw new BizException("坐席账号不存在: " + agentId);
        }
        Long count = teamMemberMapper.selectCount(
                new QueryWrapper<CsServiceTeamMember>()
                        .eq("team_id", teamId).eq("agent_id", agentId));
        if (count != null && count > 0) {
            throw new BizException("该坐席已在团队中");
        }
        CsServiceTeamMember member = new CsServiceTeamMember();
        member.setTeamId(teamId);
        member.setAgentId(agentId);
        member.setRole(role == null || role.isBlank() ? "SUPPORT" : role);
        member.setCreateTime(LocalDateTime.now());
        teamMemberMapper.insert(member);
    }

    public void removeTeamMember(Long teamId, String agentId) {
        teamMemberMapper.delete(new QueryWrapper<CsServiceTeamMember>()
                .eq("team_id", teamId).eq("agent_id", agentId));
    }

    // ===================== VIP 客户管理 =====================

    public CsVipCustomer findVipByUserId(String userId) {
        return vipCustomerMapper.selectByUserId(userId);
    }

    public List<Map<String, Object>> listVipCustomers() {
        List<CsVipCustomer> vips = vipCustomerMapper.selectList(
                new QueryWrapper<CsVipCustomer>().eq("status", 1).orderByDesc("create_time"));
        return vips.stream().map(v -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", v.getId());
            map.put("userId", v.getUserId());
            map.put("teamId", v.getTeamId());
            CsServiceTeam team = teamMapper.selectById(v.getTeamId());
            map.put("teamName", team != null ? team.getName() : "");
            map.put("groupId", v.getGroupId());
            map.put("status", v.getStatus());
            map.put("createTime", v.getCreateTime());
            return map;
        }).toList();
    }

    @Transactional
    public CsVipCustomer markVip(String userId, Long teamId) {
        if (userId == null || userId.isBlank()) {
            throw new BizException("客户ID不能为空");
        }
        CsServiceTeam team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BizException("服务团队不存在");
        }
        List<CsServiceTeamMember> members = teamMemberMapper.selectByTeamId(teamId);
        List<String> agentIds = members.stream().map(CsServiceTeamMember::getAgentId).toList();
        // 创建/复用固定支持群：客户为群主，团队成员为群成员
        String groupId = groupClient.createGroup(userId, agentIds, "我的支持群-" + IdUtil.fastSimpleUUID());

        CsVipCustomer vip = vipCustomerMapper.selectByUserId(userId);
        if (vip == null) {
            vip = new CsVipCustomer();
            vip.setUserId(userId);
            vip.setTeamId(teamId);
            vip.setGroupId(groupId);
            vip.setStatus(1);
            vip.setCreateTime(LocalDateTime.now());
            vipCustomerMapper.insert(vip);
        } else {
            vip.setTeamId(teamId);
            vip.setGroupId(groupId);
            vip.setStatus(1);
            vipCustomerMapper.updateById(vip);
        }
        log.info("标记专属客户, userId={}, teamId={}, groupId={}", userId, teamId, groupId);
        return vip;
    }

    public void unmarkVip(String userId) {
        CsVipCustomer vip = vipCustomerMapper.selectByUserId(userId);
        if (vip == null) {
            return;
        }
        vipCustomerMapper.deleteById(vip.getId());
        log.info("取消专属客户, userId={}", userId);
    }
}

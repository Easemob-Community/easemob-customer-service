package com.easemob.customer.assignment.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easemob.customer.assignment.entity.CsAssignmentStrategy;
import com.easemob.customer.assignment.mapper.AssignmentStrategyMapper;
import com.easemob.customer.common.util.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StrategyConfigService {

    private final AssignmentStrategyMapper mapper;

    public Map<String, Object> getGlobalConfig() {
        CsAssignmentStrategy row = selectGlobal();
        if (row == null || !StringUtils.hasText(row.getConfigJson())) {
            return new HashMap<>();
        }
        return JsonUtil.fromJson(row.getConfigJson(), new TypeReference<Map<String, Object>>() {
        });
    }

    @Transactional
    public void updateGlobalConfig(Map<String, Object> config) {
        CsAssignmentStrategy row = selectGlobal();
        String json = JsonUtil.toJson(config == null ? new HashMap<>() : config);
        if (row == null) {
            row = new CsAssignmentStrategy();
            row.setScope("GLOBAL");
            row.setConfigJson(json);
            row.setUpdateTime(LocalDateTime.now());
            mapper.insert(row);
        } else {
            row.setConfigJson(json);
            row.setUpdateTime(LocalDateTime.now());
            mapper.updateById(row);
        }
    }

    public boolean isQueueEnabled() {
        Object v = getGlobalConfig().get("queueEnabled");
        if (v == null) {
            return true;
        }
        if (v instanceof Boolean b) {
            return b;
        }
        return Boolean.parseBoolean(v.toString());
    }

    private CsAssignmentStrategy selectGlobal() {
        return mapper.selectOne(new QueryWrapper<CsAssignmentStrategy>()
                .eq("scope", "GLOBAL").last("LIMIT 1"));
    }
}

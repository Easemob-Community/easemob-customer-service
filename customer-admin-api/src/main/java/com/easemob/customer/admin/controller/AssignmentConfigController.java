package com.easemob.customer.admin.controller;

import com.easemob.customer.assignment.service.StrategyConfigService;
import com.easemob.customer.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/assignment")
@RequiredArgsConstructor
public class AssignmentConfigController {

    private final StrategyConfigService strategyConfigService;

    private static final Map<String, Object> DEFAULTS = defaultConfig();

    @GetMapping("/strategy")
    public R<Map<String, Object>> getStrategy() {
        Map<String, Object> config = new LinkedHashMap<>(DEFAULTS);
        config.putAll(strategyConfigService.getGlobalConfig());
        return R.ok(config);
    }

    @PutMapping("/strategy")
    public R<Void> updateStrategy(@RequestBody Map<String, Object> config) {
        strategyConfigService.updateGlobalConfig(config);
        return R.ok();
    }

    private static Map<String, Object> defaultConfig() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("defaultStrategy", "FAMILIAR_FIRST");
        m.put("familiarValidDays", 30);
        m.put("queueLimit", 50);
        m.put("noAgentPolicy", "QUEUE_WITH_AI");
        m.put("maxSessionsPerAgent", 5);
        m.put("queueEnabled", true);
        m.put("groupOverrides", Collections.emptyList());
        return m;
    }
}

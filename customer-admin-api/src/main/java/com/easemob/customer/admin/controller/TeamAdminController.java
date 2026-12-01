package com.easemob.customer.admin.controller;

import com.easemob.customer.account.entity.CsServiceTeam;
import com.easemob.customer.common.result.R;
import com.easemob.customer.conversation.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/team")
@RequiredArgsConstructor
public class TeamAdminController {

    private final CustomerService customerService;

    @GetMapping("/list")
    public R<List<CsServiceTeam>> list() {
        return R.ok(customerService.listTeams());
    }

    @PostMapping
    public R<CsServiceTeam> create(@RequestBody Map<String, Object> body) {
        return R.ok(customerService.createTeam(body.getOrDefault("name", "").toString()));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        customerService.updateTeam(id,
                body.get("name") != null ? body.get("name").toString() : null,
                body.get("status") != null ? Integer.valueOf(body.get("status").toString()) : null);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        customerService.deleteTeam(id);
        return R.ok();
    }

    @GetMapping("/{id}/members")
    public R<List<Map<String, Object>>> members(@PathVariable Long id) {
        return R.ok(customerService.listTeamMembers(id));
    }

    @PostMapping("/{id}/members")
    public R<Void> addMember(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        customerService.addTeamMember(id,
                body.get("agentId").toString(),
                body.get("role") != null ? body.get("role").toString() : null);
        return R.ok();
    }

    @DeleteMapping("/{id}/members/{agentId}")
    public R<Void> removeMember(@PathVariable Long id, @PathVariable String agentId) {
        customerService.removeTeamMember(id, agentId);
        return R.ok();
    }
}

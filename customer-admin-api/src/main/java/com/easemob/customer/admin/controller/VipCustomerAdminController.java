package com.easemob.customer.admin.controller;

import com.easemob.customer.account.entity.CsVipCustomer;
import com.easemob.customer.common.result.R;
import com.easemob.customer.conversation.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/vip")
@RequiredArgsConstructor
public class VipCustomerAdminController {

    private final CustomerService customerService;

    @GetMapping("/list")
    public R<List<Map<String, Object>>> list() {
        return R.ok(customerService.listVipCustomers());
    }

    @PostMapping("/mark")
    public R<CsVipCustomer> mark(@RequestBody Map<String, Object> body) {
        return R.ok(customerService.markVip(
                body.get("userId").toString(),
                Long.valueOf(body.get("teamId").toString())));
    }

    @DeleteMapping("/{userId}")
    public R<Void> unmark(@PathVariable String userId) {
        customerService.unmarkVip(userId);
        return R.ok();
    }
}

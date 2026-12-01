package com.easemob.customer.common.enums;

/**
 * 坐席角色（多人协同/专属客服场景使用）
 */
public enum AgentRole {
    SUPPORT("客服"),
    TECH("技术支持"),
    AFTERSALE("售后"),
    MANAGER("客户经理");

    private final String label;

    AgentRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

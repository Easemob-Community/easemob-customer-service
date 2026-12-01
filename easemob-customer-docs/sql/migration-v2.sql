-- 环信智能客服系统 v2 迁移脚本
-- 在现有 easemob_customer 库上执行（MySQL 8）
-- 新增三大客服场景：多人协同、专属客户服务

USE easemob_customer;
SET NAMES utf8mb4;

-- 1. cs_account 增加坐席角色字段
ALTER TABLE cs_account
    ADD COLUMN role VARCHAR(16) DEFAULT 'SUPPORT' COMMENT '坐席角色 SUPPORT/TECH/AFTERSALE/MANAGER' AFTER avatar;

-- 2. cs_session 增加场景字段
ALTER TABLE cs_session
    ADD COLUMN scene VARCHAR(16) NOT NULL DEFAULT 'ONE_TO_ONE' COMMENT 'ONE_TO_ONE/COLLABORATIVE/DEDICATED' AFTER current_handler_type;

-- 3. cs_session.ai_account_id 改为可空（专属客服场景无 AI 账号）
ALTER TABLE cs_session
    MODIFY COLUMN ai_account_id VARCHAR(64) DEFAULT NULL COMMENT '专属客服场景可为空';

-- 4. cs_session.group_id 唯一键改普通索引（专属客户复用固定支持群）
ALTER TABLE cs_session
    DROP INDEX uk_group,
    ADD KEY idx_group (group_id);

-- 5. 会话协作成员（多人协同客服）
CREATE TABLE IF NOT EXISTS cs_session_member (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id  BIGINT      NOT NULL,
    agent_id    VARCHAR(64) NOT NULL COMMENT '受邀坐席环信ID',
    role        VARCHAR(16) DEFAULT 'SUPPORT' COMMENT 'SUPPORT/TECH/AFTERSALE',
    invited_by  VARCHAR(64) COMMENT '邀请人环信ID',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_session_agent (session_id, agent_id),
    KEY idx_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话协作成员';

-- 6. 固定服务团队（专属客户服务）
CREATE TABLE IF NOT EXISTS cs_service_team (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(64) NOT NULL,
    status      TINYINT    NOT NULL DEFAULT 1,
    create_time DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固定服务团队';

-- 7. 固定服务团队成员
CREATE TABLE IF NOT EXISTS cs_service_team_member (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    team_id     BIGINT      NOT NULL,
    agent_id    VARCHAR(64) NOT NULL COMMENT '坐席环信ID',
    role        VARCHAR(16) NOT NULL DEFAULT 'SUPPORT' COMMENT '服务团队角色：客户经理/技术支持/客服',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_team_agent (team_id, agent_id),
    KEY idx_team (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固定服务团队成员';

-- 8. 专属客户绑定（VIP 客户 -> 固定服务团队 -> 固定支持群）
CREATE TABLE IF NOT EXISTS cs_vip_customer (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     VARCHAR(64) NOT NULL COMMENT '客户环信ID',
    team_id     BIGINT      NOT NULL,
    group_id    VARCHAR(64) NOT NULL COMMENT '固定支持群环信群组ID',
    status      TINYINT    NOT NULL DEFAULT 1,
    create_time DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user (user_id),
    KEY idx_team (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专属客户绑定';

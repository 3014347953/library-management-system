-- =====================================================================
-- 图书馆借阅管理系统 - 建表脚本 (schema.sql)
-- 数据库：MySQL 8.x
-- 一键建库： mysql -uroot -proot < sql/schema.sql
-- 表总数：8 张（RBAC 5 张 + 业务 3 张）
-- =====================================================================

CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS book_category;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_permission;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. 系统用户表
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL COMMENT '用户名',
    password      VARCHAR(100) NOT NULL COMMENT 'BCrypt 加盐哈希后的密码',
    nickname      VARCHAR(50)  DEFAULT NULL,
    email         VARCHAR(100) DEFAULT NULL,
    phone         VARCHAR(20)  DEFAULT NULL,
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用 0 禁用',
    token_version INT          NOT NULL DEFAULT 0 COMMENT 'Token 版本号，退出登录/改密时 +1 使旧 Token 失效',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删 1 已删',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户';

-- ---------------------------------------------------------------------
-- 2. 系统角色表
-- ---------------------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    role_code   VARCHAR(50)  NOT NULL COMMENT '角色编码：SUPER_ADMIN / LIBRARIAN / READER',
    role_name   VARCHAR(50)  NOT NULL,
    description VARCHAR(200) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统角色';

-- ---------------------------------------------------------------------
-- 3. 系统权限表（接口/操作级别，如 book:create）
-- ---------------------------------------------------------------------
CREATE TABLE sys_permission (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码，如 book:create',
    permission_name VARCHAR(50)  NOT NULL,
    resource_type   VARCHAR(20)  NOT NULL DEFAULT 'api' COMMENT '资源类型：menu/button/api',
    description     VARCHAR(200) DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_code (permission_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统权限';

-- ---------------------------------------------------------------------
-- 4. 用户-角色关联表（多对多）
-- ---------------------------------------------------------------------
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    KEY idx_role_id (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户-角色关联';

-- ---------------------------------------------------------------------
-- 5. 角色-权限关联表（多对多）
-- ---------------------------------------------------------------------
CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    KEY idx_permission_id (permission_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='角色-权限关联';

-- ---------------------------------------------------------------------
-- 6. 图书分类表（业务实体）
-- ---------------------------------------------------------------------
CREATE TABLE book_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(200) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='图书分类';

-- ---------------------------------------------------------------------
-- 7. 图书表（业务实体）：一个分类下有多本图书（一对多）
-- ---------------------------------------------------------------------
CREATE TABLE book (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    isbn            VARCHAR(30)   NOT NULL,
    title           VARCHAR(200)  NOT NULL,
    author          VARCHAR(100)  NOT NULL,
    publisher       VARCHAR(100)  DEFAULT NULL,
    category_id     BIGINT        NOT NULL COMMENT '所属分类',
    total_stock     INT           NOT NULL DEFAULT 0 COMMENT '馆藏总数',
    available_stock INT           NOT NULL DEFAULT 0 COMMENT '可借库存',
    price           DECIMAL(10,2) DEFAULT NULL,
    description     TEXT,
    cover_url       VARCHAR(500)  DEFAULT NULL,
    status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1 在架 0 下架',
    deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_title (title)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='图书';

-- ---------------------------------------------------------------------
-- 8. 借阅记录表（业务实体）：一个用户/一本图书可对应多条记录（一对多）
-- ---------------------------------------------------------------------
CREATE TABLE borrow_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL COMMENT '借阅人',
    book_id     BIGINT       NOT NULL COMMENT '图书',
    borrow_date DATE         NOT NULL COMMENT '借阅/申请日期',
    due_date    DATE         NOT NULL COMMENT '应还日期',
    return_date DATE         DEFAULT NULL COMMENT '实际归还日期',
    status      VARCHAR(20)  NOT NULL COMMENT 'PENDING/BORROWED/RETURNED/REJECTED/OVERDUE/CANCELED',
    remark      VARCHAR(500) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_book_id (book_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='借阅记录';

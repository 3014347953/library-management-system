-- =====================================================================
-- 图书馆借阅管理系统 - 种子数据脚本 (data.sql)
-- 执行： mysql -uroot -proot library_db < sql/data.sql
-- 包含：3 个角色、29 个接口级权限、角色-权限映射、3 个演示账号、
--       图书分类、图书、一条演示借阅记录。
-- 演示账号密码均为 BCrypt 哈希存储。
-- =====================================================================

USE library_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE sys_user_role;
TRUNCATE TABLE sys_role_permission;
TRUNCATE TABLE borrow_record;
TRUNCATE TABLE book;
TRUNCATE TABLE book_category;
TRUNCATE TABLE sys_user;
TRUNCATE TABLE sys_role;
TRUNCATE TABLE sys_permission;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 角色（3 个：超级管理员 + 2 个业务角色）
-- ---------------------------------------------------------------------
INSERT INTO sys_role (id, role_code, role_name, description) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有全部权限，负责用户与角色管理'),
(2, 'LIBRARIAN',   '图书管理员', '管理图书与分类，处理借阅审批与归还'),
(3, 'READER',      '读者',       '浏览图书、提交借阅、管理自己的借阅记录');

-- ---------------------------------------------------------------------
-- 权限（接口/操作级别，29 项）
-- ---------------------------------------------------------------------
INSERT INTO sys_permission (id, permission_code, permission_name, resource_type, description) VALUES
-- 用户管理
(1,  'user:list',          '用户列表',     'api', '分页查询用户'),
(2,  'user:create',        '新增用户',     'api', '创建用户'),
(3,  'user:update',        '更新用户',     'api', '修改用户信息'),
(4,  'user:delete',        '删除用户',     'api', '删除用户'),
(5,  'user:status',        '启用/禁用用户', 'api', '切换用户状态'),
(6,  'user:assignRole',    '分配角色',     'api', '为用户分配角色'),
-- 角色管理
(7,  'role:list',          '角色列表',     'api', '查询角色'),
(8,  'role:create',        '新增角色',     'api', '创建角色'),
(9,  'role:update',        '更新角色',     'api', '修改角色'),
(10, 'role:delete',        '删除角色',     'api', '删除角色'),
(11, 'role:assignPermission', '分配权限',  'api', '为角色分配权限'),
-- 权限
(12, 'permission:list',    '权限列表',     'api', '查询全部权限'),
-- 分类管理
(13, 'category:list',      '分类列表',     'api', '查询图书分类'),
(14, 'category:create',    '新增分类',     'api', '创建分类'),
(15, 'category:update',    '更新分类',     'api', '修改分类'),
(16, 'category:delete',    '删除分类',     'api', '删除分类'),
-- 图书管理
(17, 'book:list',          '图书列表',     'api', '分页查询图书'),
(18, 'book:view',          '图书详情',     'api', '查看图书详情'),
(19, 'book:create',        '新增图书',     'api', '创建图书'),
(20, 'book:update',        '更新图书',     'api', '修改图书'),
(21, 'book:delete',        '删除图书',     'api', '删除图书'),
-- 借阅管理
(22, 'borrow:create',      '提交借阅',     'api', '读者提交借阅申请'),
(23, 'borrow:list',        '借阅列表',     'api', '查询借阅记录'),
(24, 'borrow:listAll',     '查看全部借阅', 'api', '查看所有用户借阅记录'),
(25, 'borrow:view',        '借阅详情',     'api', '查看借阅详情'),
(26, 'borrow:approve',     '批准借出',     'api', '管理员批准借出'),
(27, 'borrow:reject',      '驳回借阅',     'api', '管理员驳回申请'),
(28, 'borrow:return',      '确认归还',     'api', '管理员确认归还'),
(29, 'borrow:cancel',      '取消借阅',     'api', '读者取消自己的申请');

-- ---------------------------------------------------------------------
-- 角色-权限映射
-- ---------------------------------------------------------------------
-- 超级管理员：全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 图书管理员：分类/图书全部 + 借阅管理（不含提交/取消） + 权限列表
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2, 12), (2, 13), (2, 14), (2, 15), (2, 16),
(2, 17), (2, 18), (2, 19), (2, 20), (2, 21),
(2, 23), (2, 24), (2, 25), (2, 26), (2, 27), (2, 28);

-- 读者：浏览 + 自己的借阅
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3, 13), (3, 17), (3, 18),
(3, 22), (3, 23), (3, 25), (3, 29);

-- ---------------------------------------------------------------------
-- 演示账号（密码均为 BCrypt 哈希）
--   admin    / Admin@123   超级管理员
--   librarian/ Lib@12345   图书管理员
--   reader   / Reader@123  读者
-- ---------------------------------------------------------------------
INSERT INTO sys_user (id, username, password, nickname, email, phone, status, token_version, deleted) VALUES
(1, 'admin',     '$2b$10$HMqp2AMQjNvGpCWct35XfO6VtCqasnfNDL.29zEMSx1spL3DBq.FG', '系统管理员', 'admin@library.com',   '13800000001', 1, 0, 0),
(2, 'librarian', '$2b$10$SwITpoXagBc9V91mlRpDeuBVe.3/daH56pEgDqrR.GHy7yIRa04jW', '李管理员',   'lib@library.com',     '13800000002', 1, 0, 0),
(3, 'reader',    '$2b$10$/NtCzUhqXLuAtf7Vf5ks8uTKPgT6sEZphF3/51c2u9O710pNxrznu', '王读者',     'reader@library.com',  '13800000003', 1, 0, 0);

-- 用户-角色映射
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3);

-- ---------------------------------------------------------------------
-- 图书分类
-- ---------------------------------------------------------------------
INSERT INTO book_category (id, name, description) VALUES
(1, '计算机', '计算机科学与技术相关图书'),
(2, '文学',   '中外文学作品'),
(3, '数学',   '数学与应用数学相关图书');

-- ---------------------------------------------------------------------
-- 图书（book 1 的可借库存设为 4，因下方有一条在借记录）
-- ---------------------------------------------------------------------
INSERT INTO book (id, isbn, title, author, publisher, category_id, total_stock, available_stock, price, status, deleted) VALUES
(1, '9787111213826', '深入理解计算机系统',  'Randal E. Bryant', '机械工业出版社', 1, 5, 4, 139.00, 1, 0),
(2, '9787111213833', 'Java 编程思想',       'Bruce Eckel',      '机械工业出版社', 1, 3, 3, 108.00, 1, 0),
(3, '9787115428028', '算法导论',            'Thomas H. Cormen', '人民邮电出版社', 1, 2, 2, 128.00, 1, 0),
(4, '9787506365437', '活着',                '余华',             '作家出版社',     2, 4, 4, 28.00,  1, 0),
(5, '9787040396638', '数学分析',            '华东师范大学',     '高等教育出版社', 3, 2, 2, 45.00,  1, 0);

-- ---------------------------------------------------------------------
-- 演示借阅记录：读者(reader) 借阅了《深入理解计算机系统》，状态为已借出
-- ---------------------------------------------------------------------
INSERT INTO borrow_record (user_id, book_id, borrow_date, due_date, status, remark) VALUES
(3, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'BORROWED', '演示数据：读者在借记录');

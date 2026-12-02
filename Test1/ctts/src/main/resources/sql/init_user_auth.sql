-- ============================================================
-- 实验七：认证模块 sys_user 建表与初始化数据
-- 密码使用 BCrypt 加密存储，下面密文对应的明文均为 123456
-- ============================================================

DROP TABLE IF EXISTS `sys_user`;

CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 密文）',
  `name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT/TEACHER/ADMIN',
  `status` INT NOT NULL DEFAULT 1 COMMENT '账号状态：0 禁用，1 正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标识：0 未删除，1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 预置三个角色账号，明文密码均为 123456
INSERT INTO `sys_user`(`username`,`password`,`name`,`role`,`status`) VALUES
('admin','$2a$10$.Hg.SVvwfyPSlxUqLSjkJuNDkzfsCRtoYq/P8JSXFMjNoxJZLnb/m','系统管理员','ADMIN',1),
('teacher','$2a$10$.Hg.SVvwfyPSlxUqLSjkJuNDkzfsCRtoYq/P8JSXFMjNoxJZLnb/m','指导教师','TEACHER',1),
('student','$2a$10$.Hg.SVvwfyPSlxUqLSjkJuNDkzfsCRtoYq/P8JSXFMjNoxJZLnb/m','学生用户','STUDENT',1);

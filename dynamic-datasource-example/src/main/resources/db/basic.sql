-- 动态数据源示例初始化脚本（幂等，可重复执行）
-- 主库：dynamic_master（user 表，写操作），从库：dynamic_slave（file 表，读操作）
-- 表结构与实体类 User / File 的 @TableField 映射严格对齐
-- 执行方式：docker exec -i java-example-mysql mysql -uroot -pmysql123 < basic.sql

CREATE DATABASE IF NOT EXISTS dynamic_master DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS dynamic_slave DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 主库 dynamic_master：user 表（对应 User 实体，批量插入目标）
CREATE TABLE IF NOT EXISTS dynamic_master.user (
    uid BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增id',
    userName VARCHAR(50) NOT NULL COMMENT '用户名',
    userNick VARCHAR(50) DEFAULT NULL COMMENT '用户昵称',
    userAge INT DEFAULT NULL COMMENT '用户年龄',
    userEmail VARCHAR(100) DEFAULT NULL COMMENT '用户邮箱',
    userGender TINYINT DEFAULT NULL COMMENT '用户性别',
    userId VARCHAR(50) DEFAULT NULL COMMENT '用户身份证号',
    createTime DATETIME DEFAULT NULL COMMENT '创建时间',
    updateTime DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户信息表（主库）';

-- 从库 dynamic_slave：file 表（对应 File 实体，@DS("slave") 读写目标）
CREATE TABLE IF NOT EXISTS dynamic_slave.file (
    uid BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增id',
    fileName VARCHAR(100) NOT NULL COMMENT '文件名称',
    fileDescribe VARCHAR(255) DEFAULT NULL COMMENT '文件描述',
    fileSize BIGINT DEFAULT 0 COMMENT '文件大小（字节）',
    fileUploadTime VARCHAR(30) DEFAULT NULL COMMENT '文件上传时间',
    fileType VARCHAR(20) DEFAULT NULL COMMENT '文件类型（后缀）',
    isArchive TINYINT DEFAULT 0 COMMENT '是否被归档',
    isDelete TINYINT DEFAULT 0 COMMENT '是否被删除',
    PRIMARY KEY (uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件表（从库）';

-- 从库插入示例数据（方便启动后直接查询验证）
INSERT INTO dynamic_slave.file (fileName, fileDescribe, fileSize, fileUploadTime, fileType, isArchive, isDelete) VALUES
    ('demo.txt', '示例文本文件', 1024, '2026-12-18 12:00:00', 'txt', 0, 0),
    ('readme.md', '示例说明文档', 2048, '2026-12-18 12:00:00', 'md', 0, 0),
    ('config.yaml', '示例配置文件', 512, '2026-12-18 12:00:00', 'yaml', 0, 0);
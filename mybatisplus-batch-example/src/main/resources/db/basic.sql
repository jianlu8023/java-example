DROP TABLE IF EXISTS user_info;

create table user_info(
    uid       int auto_increment primary key comment '主键id 自增',
    user_name varchar(100) not null comment '用户名',
    user_age  int          not null comment '用户年龄',
    user_sfz  int          not null comment '用户身份证（示例数据，6-7 位数字）'
) comment '用户信息表' collate = utf8mb4_general_ci;
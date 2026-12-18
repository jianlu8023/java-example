package com.github.jianlu8023.dynamicdatasourceexample.web.db1.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.jianlu8023.dynamicdatasourceexample.web.db1.entity.User;
import com.github.jianlu8023.dynamicdatasourceexample.web.db1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 主库（master / basic）接口示例。
 * 演示 dynamic-datasource 默认数据源（primary: master）下的批量写入与分页查询。
 */
@RestController
@RequestMapping("/db1")
public class UserController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 批量插入用户（InsertBatchSomeColumn 注入方法，单条 SQL 多 VALUES）
     * POST /db1/users?count=10
     */
    @PostMapping("/users")
    public Map<String, Object> insertBatch(@RequestParam(defaultValue = "10") int count) {
        List<User> users = createTestData(count);
        Integer inserted = userService.insertBatch(users);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("datasource", "master(dynamic_master)");
        result.put("inserted", inserted);
        return result;
    }

    /**
     * 分页查询用户（MyBatis-Plus 分页插件）
     * GET /db1/users/page?page=1&size=5
     */
    @GetMapping("/users/page")
    public Map<String, Object> page(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "5") long size) {
        Page<User> result = userService.page(
                new Page<>(page, size),
                new LambdaQueryWrapper<User>().orderByDesc(User::getUid));
        Map<String, Object> ret = new LinkedHashMap<>();
        ret.put("datasource", "master(dynamic_master)");
        ret.put("total", result.getTotal());
        ret.put("pages", result.getPages());
        ret.put("records", result.getRecords());
        return ret;
    }

    private List<User> createTestData(int count) {
        String now = LocalDateTime.now().format(TIME_FORMAT);
        List<User> result = new ArrayList<>(count);
        Random random = new Random();
        for (int i = 0; i < count; i++) {
            User user = new User();
            user.setUserName("user-" + UUID.randomUUID().toString().substring(0, 8));
            user.setUserNick("昵称-" + i);
            user.setUserAge(1 + random.nextInt(99));
            user.setUserEmail("user" + i + "@example.com");
            user.setUserGender(random.nextInt(2));
            // 示例数据：6-7 位数字模拟身份证号（真实身份证为 18 位）
            user.setUserId(String.valueOf(100000 + random.nextInt(9000000)));
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            result.add(user);
        }
        return result;
    }
}